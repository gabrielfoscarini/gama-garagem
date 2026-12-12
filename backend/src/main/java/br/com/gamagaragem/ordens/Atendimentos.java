package br.com.gamagaragem.ordens;

import br.com.gamagaragem.acesso.AcessoOficina;
import br.com.gamagaragem.compras.EstoqueService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import static br.com.gamagaragem.ordens.OrdemDados.*;

@RestController
@RequestMapping("/api/v1")
@Transactional
public class Atendimentos {
    final OrdemDados dados;
    final JdbcTemplate sql;
    final AcessoOficina acesso;
    final ConsultaOrdens consulta;
    final EstoqueService estoque;
    public Atendimentos(JdbcTemplate sql,OrdemDados dados,AcessoOficina acesso,ConsultaOrdens consulta,EstoqueService estoque){
        this.dados=dados; this.sql=sql; this.acesso=acesso; this.consulta=consulta; this.estoque=estoque;
    }
    @GetMapping("/os") public Object listar(@RequestParam(required=false) Integer veiculoId){return consulta.listar(veiculoId);}
    @GetMapping("/os/{id}") public Object detalhe(@PathVariable int id){return consulta.consultar(id);}
    @GetMapping("/os/{id}/eventos") public Object eventos(@PathVariable int id){return consulta.eventos(id);}
    @GetMapping("/relatorios/os") public Object relatorio(@RequestParam LocalDate inicio,@RequestParam LocalDate fim){return consulta.relatorio(inicio,fim);}
    @GetMapping("/recepcao/painel") public Object painel(){return consulta.painel();}
    @PostMapping("/os") @ResponseStatus(HttpStatus.CREATED)
    public Object abrir(@Valid @RequestBody PedidosOs.Abertura p){
        acesso.exigirAtendimento();
        if(sql.queryForList("select id from veiculo where id=? and ativo for update",Integer.class,p.veiculoId()).isEmpty()) throw ausente("Veículo");
        int id=sql.queryForObject("""
            insert into ordem_servico(veiculo_id,cliente_atendimento_id,situacao,quilometragem,queixa)
            select veiculo_id,cliente_id,'ABERTA',?,? from titularidade_veiculo where veiculo_id=? and fim is null returning id
            """,Integer.class,p.quilometragem(),p.queixa(),p.veiculoId());
        dados.evento(id,acesso.id(),null,"ABERTURA",null,"ABERTA","Atendimento aberto",null,null);
        return Map.of("id",id);
    }
    @PutMapping("/os/{id}/diagnostico") public void diagnostico(@PathVariable int id,@Valid @RequestBody PedidosOs.Diagnostico p){
        acesso.exigirOperacional(); String estado=dados.bloquear(id);
        if(!estado.equals("ABERTA")) throw conflito("O diagnóstico inicial já foi encerrado.");
        sql.update("update ordem_servico set diagnostico=? where id=?",p.diagnostico(),id);
    }
    @PostMapping("/os/{id}/propostas") @ResponseStatus(HttpStatus.CREATED)
    public Object proposta(@PathVariable int id,@Valid @RequestBody PedidosOs.Proposta p){
        acesso.exigirAtendimento(); String estado=dados.bloquear(id);
        if(!Set.of("ABERTA","APROVADA","EM_EXECUCAO").contains(estado)) throw conflito("A OS não admite nova proposta.");
        if(p.enviar() && p.linhas().isEmpty()) throw invalido("Inclua uma peça ou um serviço.");
        if(existe("select exists(select from versao_orcamento where os_id=? and situacao='ENVIADA')",id))
            throw conflito("Já existe uma proposta aguardando decisão.");
        BigDecimal anterior=dados.totalAprovado(id);
        var rascunho=sql.queryForList("select id from versao_orcamento where os_id=? and situacao='RASCUNHO'",Integer.class,id);
        if(p.linhasAnteriores()!=null){
            var atuais=sql.queryForList("""
                select l.tipo||':'||l.id from linha_orcamento l join versao_orcamento v on v.id=l.versao_id
                where v.os_id=? and v.situacao='RASCUNHO'
                """,String.class,id);
            if(!new java.util.HashSet<>(atuais).equals(new java.util.HashSet<>(p.linhasAnteriores())))
                throw conflito("O orçamento mudou. Confira os itens atualizados e repita a alteração.");
        }
        if(p.linhas().isEmpty() && rascunho.isEmpty()) throw invalido("Inclua uma peça ou um serviço.");
        int versao;
        if(rascunho.isEmpty()){
            versao=sql.queryForObject("""
                insert into versao_orcamento(os_id,usuario_id,numero,tipo,situacao,total_anterior,total_proposto)
                select ?,?,coalesce(max(numero),0)+1,?,'RASCUNHO',?,? from versao_orcamento where os_id=? returning id
                """,Integer.class,id,acesso.id(),estado.equals("ABERTA")?"INICIAL":"REVISAO",anterior,anterior,id);
        } else {
            versao=rascunho.getFirst(); sql.update("delete from os_peca where versao_id=?",versao);
            sql.update("delete from os_servico where versao_id=?",versao);
        }
        if(p.linhas().isEmpty()){
            sql.update("delete from versao_orcamento where id=?",versao);
            return Map.of("id",versao);
        }
        for(var linha:p.linhas()){
            boolean peca=linha.tipo()==PedidosOs.Tipo.PECA;
            if(linha.substituiId()!=null && !existe("""
                select exists(select from linha_orcamento where id=? and os_id=? and tipo=? and vigente and executado_em is null)
                """,linha.substituiId(),id,linha.tipo().name())) throw conflito("A linha original precisa estar vigente e sem execução.");
            if(!peca && linha.quantidade().compareTo(BigDecimal.ONE)!=0) throw invalido("Informe um serviço por linha.");
            int n=peca ? sql.update("""
                insert into os_peca(versao_id,peca_id,substitui_id,descricao_historica,quantidade,preco_unitario)
                select ?,id,?,descricao,?,? from peca where id=?
                """,versao,linha.substituiId(),linha.quantidade(),linha.precoUnitario(),linha.catalogoId())
                : sql.update("""
                insert into os_servico(versao_id,servico_id,substitui_id,descricao_historica,valor)
                select ?,id,?,descricao,? from servico where id=?
                """,versao,linha.substituiId(),linha.precoUnitario(),linha.catalogoId());
            if(n==0) throw ausente("Item de catálogo");
        }
        sql.update("""
            update versao_orcamento set (total_proposto,itens_apresentados)=(select sum(l.subtotal),
            jsonb_agg(jsonb_build_object('tipo',l.tipo,'descricao',l.descricao,'quantidade',l.quantidade,
            'precoUnitario',l.preco_unitario,'subtotal',l.subtotal) order by l.versao_id,l.tipo,l.id)
            from linha_orcamento l where l.os_id=? and (l.versao_id=? or (l.vigente and not exists
            (select from linha_orcamento n where n.versao_id=? and n.tipo=l.tipo and n.substitui_id=l.id))))
            where id=?
            """,id,versao,versao,versao);
        if(p.enviar()){
            sql.update("update versao_orcamento set situacao='ENVIADA',envio=now() where id=?",versao);
            String novo=estado.equals("ABERTA")?"AGUARDANDO_APROVACAO":estado;
            dados.mudarSituacao(id,novo);
            dados.evento(id,acesso.id(),versao,"ENVIO",estado,novo,"Proposta enviada para decisão",null,null);
        }
        return Map.of("id",versao);
    }
    private boolean existe(String consulta,Object... args){return Boolean.TRUE.equals(sql.queryForObject(consulta,Boolean.class,args));}

    @PostMapping("/os/{id}/pecas/{linha}/utilizacao")
    public void usar(@PathVariable int id,@PathVariable int linha,@Valid @RequestBody PedidosOs.Uso p){
        executar(id,linha,true,p);
    }
    @PostMapping("/os/{id}/servicos/{linha}/execucao")
    public void executarServico(@PathVariable int id,@PathVariable int linha){executar(id,linha,false,null);}
    private void executar(int id,int linha,boolean peca,PedidosOs.Uso p){
        acesso.exigirOperacional(); String estado=dados.bloquear(id);
        var item=sql.queryForList("select * from linha_orcamento where os_id=? and id=? and tipo=?",id,linha,peca?"PECA":"SERVICO")
            .stream().findFirst().orElseThrow(()->ausente("Linha"));
        if(item.get("executado_em")!=null) return;
        if(!Set.of("APROVADA","EM_EXECUCAO").contains(estado)||!Boolean.TRUE.equals(item.get("vigente"))||Boolean.TRUE.equals(item.get("bloqueada")))
            throw conflito("Aguarde a aprovação desta linha.");
        if(peca){
            estoque.utilizarNaOs((int)item.get("catalogo_id"),linha,(BigDecimal)item.get("quantidade"),p.saldoAnterior(),p.confirmarNegativo(),acesso.id());
            sql.update("update os_peca set utilizada_em=now() where id=?",linha);
        } else sql.update("update os_servico set executado_em=now() where id=?",linha);
        dados.mudarSituacao(id,"EM_EXECUCAO");
        dados.evento(id,acesso.id(),(int)item.get("versao_id"),"EXECUCAO",estado,"EM_EXECUCAO",peca?"Uso de peça confirmado":"Serviço executado",peca?linha:null,peca?null:linha);
    }
    @PostMapping("/os/{id}/conclusao") public void concluir(@PathVariable int id){
        acesso.exigirOperacional(); String estado=dados.bloquear(id);
        if(!estado.equals("EM_EXECUCAO") || existe("select exists(select from linha_orcamento where os_id=? and vigente and executado_em is null)",id)
           || existe("select exists(select from versao_orcamento where os_id=? and situacao='ENVIADA')",id))
            throw conflito("Resolva as propostas enviadas e execute todas as linhas aprovadas antes de concluir.");
        sql.update("update ordem_servico set situacao='CONCLUIDA',conclusao=now() where id=?",id);
        dados.evento(id,acesso.id(),null,"CONCLUSAO",estado,"CONCLUIDA","Conclusão técnica registrada",null,null);
    }
    @PostMapping("/os/{id}/entrega") public void entregar(@PathVariable int id){
        acesso.exigirAtendimento(); String estado=dados.bloquear(id);
        if(!estado.equals("CONCLUIDA")) throw conflito("A entrega exige conclusão técnica.");
        sql.update("update ordem_servico set situacao='ENTREGUE',entrega=now() where id=?",id);
        dados.evento(id,acesso.id(),null,"ENTREGA",estado,"ENTREGUE","Veículo entregue",null,null);
    }
}
