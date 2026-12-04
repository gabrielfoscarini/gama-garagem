package br.com.gamagaragem.compras;

import java.math.BigDecimal;
import java.util.*;
import br.com.gamagaragem.acesso.AcessoOficina;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import static br.com.gamagaragem.compras.ValidacaoCompra.*;

@Service
public class EstoqueService {
    private final JdbcTemplate sql;
    private final AcessoOficina acesso;
    public EstoqueService(JdbcTemplate sql, AcessoOficina acesso) { this.sql = sql; this.acesso = acesso; }

    public record Ajuste(int pecaId, String origem, String direcao, BigDecimal quantidade, BigDecimal saldoAnterior,
                        String motivo, boolean confirmarNegativo, UUID chaveOperacao) {}

    public BigDecimal saldo(int pecaId) {
        return sql.queryForObject("""
            SELECT coalesce(sum(CASE WHEN direcao='ENTRADA' THEN quantidade ELSE -quantidade END),0)
            FROM movimento_estoque WHERE peca_id=?
            """, BigDecimal.class, pecaId);
    }

    void bloquearPeca(int id) {
        if (sql.queryForList("SELECT id FROM peca WHERE id=? FOR UPDATE", Integer.class, id).isEmpty())
            throw ausente("Peça não encontrada.");
    }

    public List<Map<String,Object>> saldos() {
        acesso.exigirEquipe();
        return sql.queryForList("""
            SELECT p.id, p.codigo, p.descricao, p.unidade,
               coalesce(sum(CASE m.direcao WHEN 'ENTRADA' THEN m.quantidade ELSE -m.quantidade END),0) AS saldo
            FROM peca p LEFT JOIN movimento_estoque m ON m.peca_id=p.id
            GROUP BY p.id ORDER BY p.descricao,p.codigo
            """);
    }

    public List<Map<String,Object>> historico(int id) {
        acesso.exigirEquipe();
        if (sql.queryForList("select id from peca where id=?",Integer.class,id).isEmpty()) throw ausente("Peça não encontrada.");
        return sql.queryForList("""
            SELECT m.id, m.origem, m.direcao, m.quantidade, m.saldo_anterior AS "saldoAnterior",
              m.saldo_posterior AS "saldoPosterior", m.motivo, m.data, u.nome AS responsavel,
              c.nome AS confirmador, i.compra_id AS "compraId", v.os_id AS "osId", o.numero AS "numeroOs"
            FROM movimento_estoque m JOIN usuario u ON u.id=m.usuario_id
            LEFT JOIN usuario c ON c.id=m.confirmador_id LEFT JOIN item_compra i ON i.id=m.item_compra_id
            LEFT JOIN os_peca op ON op.id=m.os_peca_id LEFT JOIN versao_orcamento v ON v.id=op.versao_id
            LEFT JOIN ordem_servico o ON o.id=v.os_id
            WHERE m.peca_id=? ORDER BY m.id DESC
            """,id);
    }

    @Transactional
    public void ajustar(Ajuste dados) {
        acesso.exigirAdministrador();
        quantidade(dados.quantidade());
        if (dados.chaveOperacao()==null || !List.of("AJUSTE","SALDO_INICIAL").contains(Objects.toString(dados.origem(),""))
                || !List.of("ENTRADA","SAIDA").contains(Objects.toString(dados.direcao(),""))) throw invalido("Confira origem, direção e identificação do ajuste.");
        boolean inicial = dados.origem().equals("SALDO_INICIAL");
        String motivo = inicial ? "Saldo inicial" : Objects.toString(dados.motivo(),"").strip();
        if (motivo.isEmpty() || (inicial && !dados.direcao().equals("ENTRADA"))) throw invalido("Confira o motivo e o sentido da movimentação.");
        bloquearPeca(dados.pecaId());
        var repetido = sql.queryForList("""
            SELECT peca_id=? AND usuario_id=? AND origem=? AND direcao=? AND quantidade=? AND motivo=? AS igual
            FROM movimento_estoque WHERE chave_operacao=?
            """, Boolean.class,dados.pecaId(),acesso.id(),dados.origem(),dados.direcao(),dados.quantidade(),motivo,dados.chaveOperacao());
        if (!repetido.isEmpty()) {
            if (!repetido.getFirst()) throw conflito("A identificação já pertence a outro ajuste.");
            return;
        }
        if (inicial && Boolean.TRUE.equals(sql.queryForObject("SELECT EXISTS(SELECT FROM movimento_estoque WHERE peca_id=?)",Boolean.class,dados.pecaId()))) {
            throw conflito("A peça já possui movimentações. Use um ajuste justificado.");
        }
        BigDecimal anterior = saldo(dados.pecaId());
        validarPrevia(anterior,dados.saldoAnterior());
        gravar(dados.pecaId(),acesso.id(),dados.origem(),dados.direcao(),dados.quantidade(),anterior,dados.confirmarNegativo(),motivo,dados.chaveOperacao(),null,null,null);
    }

    @Transactional(propagation=Propagation.MANDATORY)
    public void utilizarNaOs(int pecaId, int osPecaId, BigDecimal qtd, BigDecimal saldoAnterior, boolean confirmarNegativo, int usuarioId) {
        quantidade(qtd);
        bloquearPeca(pecaId);
        var existente = sql.queryForList("SELECT peca_id=? AND quantidade=? FROM movimento_estoque WHERE os_peca_id=?",Boolean.class,pecaId,qtd,osPecaId);
        if (!existente.isEmpty()) {
            if (!existente.getFirst()) throw conflito("A utilização já foi registrada com outros dados.");
            return;
        }
        BigDecimal anterior=saldo(pecaId);
        validarPrevia(anterior,saldoAnterior);
        gravar(pecaId,usuarioId,"OS","SAIDA",qtd,anterior,confirmarNegativo,null,null,null,osPecaId,null);
    }

    void receberItem(int pecaId, int itemId, BigDecimal qtd, int usuarioId, int recebimento) {
        gravar(pecaId,usuarioId,"COMPRA","ENTRADA",qtd,saldo(pecaId),false,null,null,itemId,null,recebimento);
    }

    private void validarPrevia(BigDecimal atual, BigDecimal informado) {
        if (informado == null || atual.compareTo(informado)!=0) throw conflito("O saldo mudou. Atualize a prévia e confirme novamente.");
    }

    private void gravar(int pecaId, int usuarioId, String origem, String direcao, BigDecimal qtd, BigDecimal anterior,
                        boolean confirmado, String motivo, UUID chave, Integer item, Integer linhaOs,Integer recebimento) {
        boolean saida=direcao.equals("SAIDA");
        BigDecimal posterior=saida ? anterior.subtract(qtd) : anterior.add(qtd);
        boolean negativo=saida && posterior.signum()<0;
        if (negativo && !confirmado) throw conflito("É necessária confirmação explícita para registrar saldo negativo.");
        sql.update("""
            INSERT INTO movimento_estoque(peca_id,usuario_id,origem,direcao,quantidade,saldo_anterior,saldo_posterior,
                confirmador_id,confirmado_negativo_em,motivo,chave_operacao,item_compra_id,os_peca_id,recebimento_id)
            VALUES (?,?,?,?,?,?,?,?,CASE WHEN ? THEN now() END,?,?,?,?,?)
            """,pecaId,usuarioId,origem,direcao,qtd,anterior,posterior,negativo ? usuarioId : null,negativo,motivo,chave,item,linhaOs,recebimento);
    }
}
