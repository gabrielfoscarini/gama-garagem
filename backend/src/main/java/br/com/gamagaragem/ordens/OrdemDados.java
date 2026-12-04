package br.com.gamagaragem.ordens;

import java.math.BigDecimal;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

@Repository
public class OrdemDados {
    final JdbcTemplate sql;

    public OrdemDados(JdbcTemplate sql) { this.sql = sql; }

    static ResponseStatusException conflito(String motivo) {
        return new ResponseStatusException(HttpStatus.CONFLICT, motivo);
    }

    static ResponseStatusException invalido(String motivo) {
        return new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, motivo);
    }

    static ResponseStatusException ausente(String nome) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, nome + " não encontrado.");
    }

    String bloquear(int os) {
        return sql.queryForList("select situacao from ordem_servico where id=? for update", String.class, os)
                .stream().findFirst().orElseThrow(() -> ausente("Atendimento"));
    }

    BigDecimal totalAprovado(int os) {
        return sql.queryForObject("select coalesce(sum(subtotal),0) from linha_orcamento where os_id=? and vigente",
                BigDecimal.class, os);
    }

    void evento(int os, Integer usuario, Integer versao, String tipo, String anterior, String novo,
                String descricao, Integer peca, Integer servico) {
        sql.update("""
                insert into evento_os(os_id,usuario_id,versao_id,tipo,estado_anterior,estado_novo,descricao,os_peca_id,os_servico_id)
                values (?,?,?,?,?,?,?,?,?)
                """, os, usuario, versao, tipo, anterior, novo, descricao, peca, servico);
    }

    void mudarSituacao(int os, String situacao) {
        sql.update("update ordem_servico set situacao=? where id=?", situacao, os);
    }

    List<Map<String,Object>> eventos(int os, boolean atendimento) {
        return sql.queryForList("""
                select e.tipo, e.descricao, e.data, e.estado_anterior as "estadoAnterior", e.estado_novo as "estadoNovo",
                       e.versao_id as "versaoId", e.os_peca_id as "osPecaId", e.os_servico_id as "osServicoId",
                       case when u.id is not null then u.nome when d.id is not null and ? then d.respondente
                            when d.id is not null then 'Resposta pelo link' end as autor
                from evento_os e left join usuario u on u.id=e.usuario_id
                left join decisao_orcamento d on d.versao_id=e.versao_id and d.origem='LINK'
                where e.os_id=? order by e.data,e.id
                """, atendimento, os);
    }
}
