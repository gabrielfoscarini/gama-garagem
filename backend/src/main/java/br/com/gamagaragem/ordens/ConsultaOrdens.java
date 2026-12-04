package br.com.gamagaragem.ordens;

import br.com.gamagaragem.acesso.AcessoOficina;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static br.com.gamagaragem.ordens.OrdemDados.*;

@Service
@Transactional(readOnly=true)
public class ConsultaOrdens {
    private final JdbcTemplate sql;
    private final AcessoOficina acesso;
    private final OrdemDados dados;

    public ConsultaOrdens(JdbcTemplate sql, AcessoOficina acesso, OrdemDados dados) {
        this.sql = sql; this.acesso = acesso; this.dados = dados;
    }

    private static final String RESUMO = """
            select o.id, o.numero, o.situacao, o.veiculo_id as "veiculoId", v.modelo,
                   case when ? then v.placa end as placa, case when ? then c.nome end as cliente,
                   o.abertura, o.conclusao, o.entrega
            from ordem_servico o join veiculo v on v.id=o.veiculo_id join cliente c on c.id=o.cliente_atendimento_id
            """;

    public List<Map<String,Object>> listar(Integer veiculoId) {
        acesso.exigirEquipe();
        boolean identificar = !acesso.perfil().equals("MECANICO");
        return sql.queryForList(RESUMO + "where (?::int is null or o.veiculo_id=?) order by o.abertura desc,o.id desc",
                identificar, identificar, veiculoId, veiculoId);
    }

    public Map<String,Object> consultar(int os) {
        acesso.exigirEquipe();
        boolean identificar = !acesso.perfil().equals("MECANICO");
        var detalhe = sql.queryForList(RESUMO + "where o.id=?", identificar, identificar, os).stream()
                .findFirst().orElseThrow(() -> ausente("Atendimento"));
        detalhe.putAll(sql.queryForMap("select quilometragem,queixa,diagnostico from ordem_servico where id=?", os));
        var linhas = sql.queryForList("""
                select l.id,l.tipo,l.catalogo_id as "catalogoId",l.descricao,l.quantidade,l.preco_unitario as "precoUnitario",
                       l.subtotal,l.substitui_id as "substituiId",l.vigente,l.bloqueada,l.executado_em as "executadoEm",
                       l.versao_id as "versaoId",case when l.tipo='PECA' then coalesce((select
                       sum(case when m.direcao='ENTRADA' then m.quantidade else -m.quantidade end)
                       from movimento_estoque m where m.peca_id=l.catalogo_id),0) end as saldo
                from linha_orcamento l where l.os_id=? order by l.versao_id,l.tipo,l.id
                """, os);
        var propostas = sql.queryForList("""
                select id,numero,tipo,situacao,total_anterior as "totalAnterior",total_proposto as "totalProposto",criacao,envio
                from versao_orcamento where os_id=? order by numero desc
                """, os);
        var decisoes = sql.queryForList("""
                select d.versao_id as "versaoId", d.resposta,d.meio,case when ? then d.respondente end as respondente,
                       case when ? then d.cpf_informado end as cpf,case when ? then d.email_informado end as email,
                       d.valor_apresentado as "valorApresentado",d.respondida_em as "respondidaEm",d.registrada_em as "registradaEm",
                       d.origem,u.nome as autor
                from decisao_orcamento d join versao_orcamento v on v.id=d.versao_id left join usuario u on u.id=d.usuario_id
                where v.os_id=?
                """, identificar, identificar, identificar, os);
        for (var proposta : propostas) {
            Object id = proposta.get("id");
            proposta.put("linhas", linhas.stream().filter(l -> id.equals(l.get("versaoId"))).toList());
            proposta.put("decisao", decisoes.stream().filter(d -> id.equals(d.get("versaoId"))).findFirst().orElse(null));
        }
        detalhe.put("linhas", linhas);
        detalhe.put("propostas", propostas);
        detalhe.put("eventos", dados.eventos(os, identificar));
        detalhe.put("totalAprovado", dados.totalAprovado(os));
        return detalhe;
    }

    public List<Map<String,Object>> eventos(int os) {
        acesso.exigirEquipe();
        if (!Boolean.TRUE.equals(sql.queryForObject("select exists(select 1 from ordem_servico where id=?)",Boolean.class,os)))
            throw ausente("Atendimento");
        return dados.eventos(os, !acesso.perfil().equals("MECANICO"));
    }

    public Map<String,Object> relatorio(LocalDate inicio, LocalDate fim) {
        acesso.exigirAtendimento();
        if (inicio.isAfter(fim)) throw invalido("A data inicial deve ser anterior ou igual à data final.");
        var registros = sql.queryForList("""
                select o.numero,c.nome as cliente,v.modelo,o.conclusao,
                    coalesce(sum(l.subtotal) filter(where l.tipo='PECA'),0) as pecas,
                    coalesce(sum(l.subtotal) filter(where l.tipo='SERVICO'),0) as servicos,coalesce(sum(l.subtotal),0) as total
                from ordem_servico o join veiculo v on v.id=o.veiculo_id join cliente c on c.id=o.cliente_atendimento_id
                left join linha_orcamento l on l.os_id=o.id and l.vigente and l.executado_em is not null
                where o.situacao in ('CONCLUIDA','ENTREGUE') and (o.conclusao at time zone 'America/Sao_Paulo')::date between ? and ?
                group by o.id,c.id,v.id order by o.conclusao,o.id
                """, inicio, fim);
        BigDecimal total = registros.stream().map(r -> (BigDecimal)r.get("total")).reduce(BigDecimal.ZERO, BigDecimal::add);
        return Map.of("registros", registros, "total", total);
    }

    public List<Map<String,Object>> painel() {
        if (!"EXIBICAO".equals(acesso.perfil()))
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN, "Acesso de exibição necessário.");
        return sql.queryForList("""
                select o.numero,v.modelo,case o.situacao when 'ABERTA' then 'Em diagnóstico'
                    when 'AGUARDANDO_APROVACAO' then 'Aguardando aprovação' when 'APROVADA' then 'Serviço aprovado'
                    when 'EM_EXECUCAO' then 'Serviço em execução' when 'CONCLUIDA' then 'Pronto para retirada' end as etapa
                from ordem_servico o join veiculo v on v.id=o.veiculo_id
                where o.situacao not in ('RECUSADA','ENTREGUE') order by o.abertura,o.id
                """);
    }
}
