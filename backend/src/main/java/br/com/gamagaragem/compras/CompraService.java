package br.com.gamagaragem.compras;

import br.com.gamagaragem.acesso.AcessoOficina;
import java.math.*;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static br.com.gamagaragem.compras.ValidacaoCompra.*;

@Service
public class CompraService {
    private final JdbcTemplate sql;
    private final EstoqueService estoque;
    private final AcessoOficina acesso;
    public CompraService(JdbcTemplate sql, EstoqueService estoque, AcessoOficina acesso) {
        this.sql=sql; this.estoque=estoque; this.acesso=acesso;
    }

    public record Item(int pecaId,BigDecimal quantidade,BigDecimal custo) {}
    public record Formulario(int fornecedorId,LocalDate data,List<Item> itens,Integer revisao) {}
    public record ConfirmacaoXml(UUID previa,int fornecedorId,List<Integer> pecas) {}
    public record Previa(UUID id,NfeLocal.Nota nota,Integer fornecedorId) {}
    public record Detalhe(Map<String,Object> compra,List<Map<String,Object>> itens) {}
    public record Relatorio(List<Map<String,Object>> itens,BigDecimal total) {}

    private static final String RESUMO="""
        SELECT c.id,c.fornecedor_id AS "fornecedorId", f.nome AS fornecedor, c.data_compra AS data,c.situacao,c.origem,
            c.numero_nota AS "numeroNota", c.serie, c.chave_acesso_nfe AS chave,c.revisao, r.data_recebimento AS recebimento,
            u.nome AS responsavel, coalesce((SELECT sum(round(quantidade*custo_unitario,2)) FROM item_compra WHERE compra_id=c.id),0) AS total
        FROM compra c JOIN fornecedor f ON f.id=c.fornecedor_id LEFT JOIN LATERAL (SELECT * FROM recebimento WHERE compra_id=c.id ORDER BY id DESC LIMIT 1) r ON true
        LEFT JOIN usuario u ON u.id=r.usuario_id
        """;

    public List<Map<String,Object>> listar() {
        acesso.exigirAtendimento();
        return sql.queryForList(RESUMO+" ORDER BY c.id DESC");
    }

    public Detalhe detalhe(int id) {
        acesso.exigirAtendimento();
        var registro=sql.queryForList(RESUMO+" WHERE c.id=?",id);
        if (registro.isEmpty()) throw ausente("Compra não encontrada.");
        var itens=sql.queryForList("""
            SELECT i.id,i.peca_id AS "pecaId",p.codigo,i.descricao_historica AS descricao,i.unidade,
                i.quantidade, coalesce((select sum(m.quantidade) from movimento_estoque m where m.item_compra_id=i.id),0) as recebida, i.custo_unitario AS custo, i.codigo_xml AS "codigoXml", i.descricao_xml AS "descricaoXml",
                coalesce((SELECT sum(CASE m.direcao WHEN 'ENTRADA' THEN m.quantidade ELSE -m.quantidade END)
                  FROM movimento_estoque m WHERE m.peca_id=p.id),0) AS saldo
            FROM item_compra i JOIN peca p ON p.id=i.peca_id WHERE i.compra_id=? ORDER BY i.id
            """,id);
        return new Detalhe(registro.getFirst(),itens);
    }

    @Transactional
    public int criar(Formulario dados) {
        acesso.exigirAtendimento();
        validarFormulario(dados);
        int id=sql.queryForObject("""
            INSERT INTO compra(oficina_id,fornecedor_id,usuario_id,data_compra,situacao,origem)
            VALUES(1,?,?,?,'ABERTA','MANUAL') RETURNING id
            """,Integer.class,dados.fornecedorId(),acesso.id(),dados.data());
        gravarItens(id,dados.itens(),null);
        return id;
    }

    @Transactional
    public void corrigir(int id, Formulario dados) {
        acesso.exigirAtendimento();
        var compra=aberta(id,dados.revisao());
        if (!"ABERTA".equals(compra.get("situacao"))) throw conflito("Compra com recebimento parcial não permite alteração.");
        validarFormulario(dados);
        if ("XML".equals(compra.get("origem"))) {
            var anteriores=sql.queryForList("SELECT id,quantidade,custo_unitario,unidade FROM item_compra WHERE compra_id=? ORDER BY id",id);
            if (dados.fornecedorId()!=((Number)compra.get("fornecedor_id")).intValue() ||
                    !dados.data().equals(((java.sql.Date)compra.get("data_compra")).toLocalDate()) || anteriores.size()!=dados.itens().size())
                throw invalido("Em uma compra XML, corrija apenas a associação das peças.");
            for (int i=0;i<anteriores.size();i++) {
                var antigo=anteriores.get(i); Item item=dados.itens().get(i);
                if (item.quantidade().compareTo((BigDecimal)antigo.get("quantidade"))!=0 || item.custo().compareTo((BigDecimal)antigo.get("custo_unitario"))!=0)
                    throw invalido("Em uma compra XML, preserve as quantidades e os custos da nota.");
                var p=peca(item.pecaId(),(String)antigo.get("unidade"));
                sql.update("UPDATE item_compra SET peca_id=?,descricao_historica=? WHERE id=?",item.pecaId(),p.get("descricao"),antigo.get("id"));
            }
        } else {
            sql.update("UPDATE compra SET fornecedor_id=?, data_compra=? WHERE id=?",dados.fornecedorId(),dados.data(),id);
            sql.update("DELETE FROM item_compra WHERE compra_id=?",id);
            gravarItens(id,dados.itens(),null);
        }
        sql.update("UPDATE compra SET revisao=revisao+1 WHERE id=?",id);
    }

    private void validarFormulario(Formulario dados) {
        if (dados.data()==null || dados.itens()==null || dados.itens().isEmpty()) throw invalido("Informe a data da compra e ao menos um item.");
        verificarFornecedor(dados.fornecedorId(),null);
        BigDecimal total=BigDecimal.ZERO;
        for (Item i:dados.itens()) {
            if (i==null) throw invalido("Confira os itens da compra.");
            quantidade(i.quantidade()); custo(i.custo());
            total=total.add(i.quantidade().multiply(i.custo()).setScale(2,RoundingMode.HALF_UP));
        }
        if (total.compareTo(new BigDecimal("10000000000"))>=0) throw invalido("Total incompatível com a precisão dos valores em reais.");
    }

    private Map<String,Object> aberta(int id,Integer revisao) {
        var dados=sql.queryForList("SELECT * FROM compra WHERE id=? FOR UPDATE",id);
        if (dados.isEmpty()) throw ausente("Compra não encontrada.");
        var compra=dados.getFirst();
        if ("RECEBIDA".equals(compra.get("situacao"))) throw conflito("Esta compra já foi recebida.");
        if (!Objects.equals(revisao,compra.get("revisao"))) throw conflito("A compra foi alterada. Abra novamente para conferir os itens.");
        return compra;
    }

    private void verificarFornecedor(int id,String documento) {
        var fornecedores=sql.queryForList("SELECT documento FROM fornecedor WHERE id=? FOR SHARE",String.class,id);
        if (fornecedores.isEmpty()) throw invalido("Selecione um fornecedor cadastrado.");
        if (documento!=null && !documento.equals(digitos(fornecedores.getFirst()))) throw invalido("O documento do fornecedor deve corresponder ao emitente da NF-e.");
    }

    private Map<String,Object> peca(int id,String unidadeXml) {
        var pecas=sql.queryForList("SELECT descricao,unidade FROM peca WHERE id=? FOR SHARE",id);
        if (pecas.isEmpty()) throw invalido("Associe cada item a uma peça cadastrada.");
        var p=pecas.getFirst();
        if (unidadeXml!=null && !unidadeXml.strip().equalsIgnoreCase((String)p.get("unidade"))) throw invalido("A unidade da nota deve corresponder à unidade da peça associada.");
        return p;
    }

    private void gravarItens(int id,List<Item> itens,List<NfeLocal.Linha> linhas) {
        for (int n=0;n<itens.size();n++) {
            Item i=itens.get(n); var xml=linhas==null ? null : linhas.get(n);
            var p=peca(i.pecaId(),xml==null ? null : xml.unidade());
            sql.update("""
                INSERT INTO item_compra(compra_id,peca_id,descricao_historica,unidade,codigo_xml,descricao_xml,quantidade,custo_unitario)
                VALUES(?,?,?,?,?,?,?,?)
                """,id,i.pecaId(),p.get("descricao"),p.get("unidade"),xml==null ? null : xml.codigo(),xml==null ? null : xml.descricao(),i.quantidade(),i.custo());
        }
    }

    @Transactional
    public void receber(int id,Integer revisao,Map<Integer,BigDecimal> quantidades) {
        acesso.exigirAtendimento();
        aberta(id,revisao);
        int usuario=acesso.id();
        var itens=sql.queryForList("""
            SELECT i.id,i.peca_id,i.quantidade-coalesce(sum(m.quantidade),0) AS pendente FROM item_compra i
            LEFT JOIN movimento_estoque m ON m.item_compra_id=i.id WHERE i.compra_id=? GROUP BY i.id ORDER BY i.peca_id,i.id
            """,id);
        if (quantidades!=null && (quantidades.isEmpty() || !itens.stream().map(i->i.get("id")).toList().containsAll(quantidades.keySet())))
            throw invalido("Selecione itens desta compra para receber.");
        if (itens.isEmpty()) throw conflito("Esta compra não possui itens para receber.");
        int recebimento=sql.queryForObject("INSERT INTO recebimento(compra_id,usuario_id) VALUES(?,?) RETURNING id",Integer.class,id,usuario);
        boolean integral=true;
        // Uma ordem comum de bloqueio evita impasses entre recebimentos com as mesmas peças.
        for (var item:itens) {
            int pecaId=(int)item.get("peca_id");
            int itemId=(int)item.get("id");
            BigDecimal pendente=(BigDecimal)item.get("pendente");
            BigDecimal qtd=quantidades==null ? pendente : quantidades.getOrDefault(itemId,BigDecimal.ZERO);
            if(quantidades!=null && quantidades.containsKey(itemId)) quantidade(qtd);
            if(qtd.compareTo(pendente)>0) throw conflito("A quantidade excede o restante do item.");
            if(qtd.compareTo(pendente)<0) integral=false;
            if(qtd.signum()==0) continue;
            estoque.bloquearPeca(pecaId);
            estoque.receberItem(pecaId,itemId,qtd,usuario,recebimento);
        }
        sql.update("UPDATE compra SET situacao=?, revisao=revisao+1 WHERE id=?",integral?"RECEBIDA":"PARCIAL",id);
    }

    private static String digitos(String s) { return Objects.toString(s,"").replaceAll("[^0-9]",""); }

    private void conferirNota(NfeLocal.Nota nota) {
        var config=sql.queryForList("SELECT cnpj FROM configuracao_oficina WHERE id=1 FOR SHARE",String.class);
        if (config.isEmpty() || digitos(config.getFirst()).isEmpty()) throw invalido("Configure o CNPJ da oficina antes de importar.");
        if (!nota.cnpjDestinatario().matches("[0-9]{14}") || !nota.cnpjDestinatario().equals(digitos(config.getFirst())))
            throw invalido("O CNPJ do destinatário difere do CNPJ da oficina. Confira o arquivo.");
        var existentes=sql.queryForList("SELECT id FROM compra WHERE chave_acesso_nfe=?",Integer.class,nota.chave());
        if (!existentes.isEmpty()) throw conflito("Esta NF-e já consta na compra #"+existentes.getFirst()+".");
    }

    public Previa prever(byte[] bytes) {
        acesso.exigirAtendimento();
        NfeLocal.Nota nota=NfeLocal.ler(bytes);
        conferirNota(nota);
        var fornecedores=sql.queryForList("SELECT id FROM fornecedor WHERE regexp_replace(documento,'[^0-9]','','g')=? ORDER BY id",Integer.class,nota.documento());
        return new Previa(UUID.randomUUID(),nota,fornecedores.size()==1 ? fornecedores.getFirst() : null);
    }

    @Transactional
    public int confirmarXml(Previa previa,ConfirmacaoXml dados) {
        acesso.exigirAtendimento();
        if (previa==null || !previa.id().equals(dados.previa())) throw conflito("Prévia expirada. Selecione o arquivo novamente.");
        var nota=previa.nota();
        conferirNota(nota);
        verificarFornecedor(dados.fornecedorId(),nota.documento());
        if(dados.pecas()==null || dados.pecas().size()!=nota.itens().size()) throw invalido("Associe todas as linhas do XML.");
        List<Item> itens=new ArrayList<>();
        for(int n=0;n<nota.itens().size();n++) {
            var linha=nota.itens().get(n); Integer p=dados.pecas().get(n);
            if (p==null) throw invalido("Associe o item "+linha.codigo()+" a uma peça.");
            itens.add(new Item(p,linha.quantidade(),linha.custo()));
        }
        validarFormulario(new Formulario(dados.fornecedorId(),nota.data(),itens,null));
        var ids=sql.queryForList("""
            INSERT INTO compra(oficina_id,fornecedor_id,usuario_id,data_compra,situacao,origem,chave_acesso_nfe,numero_nota,serie)
            VALUES(1,?,?,?,'ABERTA','XML',?,?,?) ON CONFLICT(chave_acesso_nfe) DO NOTHING RETURNING id
            """,Integer.class,dados.fornecedorId(),acesso.id(),nota.data(),nota.chave(),nota.numero(),nota.serie());
        if(ids.isEmpty()) { conferirNota(nota); throw conflito("A NF-e já possui uma compra."); }
        gravarItens(ids.getFirst(),itens,nota.itens());
        return ids.getFirst();
    }

    public Relatorio relatorio(LocalDate inicio,LocalDate fim) {
        acesso.exigirAtendimento();
        if(inicio==null || fim==null || inicio.isAfter(fim)) throw invalido("Informe um período válido, com as duas datas em ordem.");
        var linhas=sql.queryForList("""
            SELECT c.id AS "compraId", f.nome AS fornecedor, r.data_recebimento AS recebimento, i.descricao_historica AS descricao,
                i.unidade,m.quantidade,i.custo_unitario AS custo,round(m.quantidade*i.custo_unitario,2) AS subtotal
            FROM recebimento r JOIN compra c ON c.id=r.compra_id JOIN fornecedor f ON f.id=c.fornecedor_id
            JOIN movimento_estoque m ON m.recebimento_id=r.id JOIN item_compra i ON i.id=m.item_compra_id WHERE (r.data_recebimento AT TIME ZONE 'America/Sao_Paulo')::date BETWEEN ? AND ?
            ORDER BY r.data_recebimento,c.id,i.id
            """,inicio,fim);
        return new Relatorio(linhas,linhas.stream().map(i -> (BigDecimal)i.get("subtotal")).reduce(BigDecimal.ZERO,BigDecimal::add));
    }
}
