package br.com.gamagaragem.cadastros;

import br.com.gamagaragem.acesso.AcessoOficina;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.OffsetDateTime;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/veiculos")
public class VeiculosController {
    private final JdbcTemplate sql;
    private final AcessoOficina acesso;
    public VeiculosController(JdbcTemplate sql, AcessoOficina acesso) { this.sql = sql; this.acesso = acesso; }

    public record Novo(@NotBlank String placa, @NotBlank String tipo, @NotBlank String modelo, @NotNull Integer clienteId) {}
    public record Alteracao(@NotBlank String placa, @NotBlank String tipo, @NotBlank String modelo) {}
    public record Titular(@NotNull Integer clienteId) {}

    @GetMapping public List<Map<String,Object>> listar(@RequestParam(required=false) Integer clienteId) {
        acesso.exigirEquipe();
        if(clienteId!=null) acesso.exigirAtendimento();
        if (acesso.perfil().equals("MECANICO"))
            return sql.queryForList("select id,modelo,tipo from veiculo where ativo order by modelo,id");
        return sql.queryForList("""
            select v.id,v.tipo,v.modelo,v.placa,t.cliente_id as "clienteId",c.nome as "nomeCliente"
              from veiculo v join titularidade_veiculo t on t.veiculo_id=v.id and t.fim is null
              join cliente c on c.id=t.cliente_id where v.ativo and (?::int is null or t.cliente_id=?) order by v.modelo,v.placa
            """,clienteId,clienteId);
    }

    @PostMapping @Transactional @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Integer> criar(@Valid @RequestBody Novo d) {
        acesso.exigirAtendimento();
        verificarCliente(d.clienteId);
        verificarPlaca(d.placa, 0);
        int id = sql.queryForObject("insert into veiculo(placa,tipo,modelo) values (?,?,?) returning id",
            Integer.class, placa(d.placa), d.tipo.strip(), d.modelo.strip());
        sql.update("insert into titularidade_veiculo(veiculo_id,cliente_id,usuario_id) values (?,?,?)",id,d.clienteId,acesso.id());
        return Map.of("id", id);
    }

    @PutMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void editar(@PathVariable int id, @Valid @RequestBody Alteracao d) {
        acesso.exigirAtendimento();
        verificarPlaca(d.placa, id);
        CatalogosController.encontrado(sql.update("update veiculo set placa=?,tipo=?,modelo=? where id=? and ativo",
            placa(d.placa),d.tipo.strip(),d.modelo.strip(),id));
    }

    @PostMapping("/{id}/titularidades") @Transactional @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Integer> transferir(@PathVariable int id, @Valid @RequestBody Titular d) {
        acesso.exigirAtendimento();
        var veiculo = sql.queryForList("select id from veiculo where id=? and ativo for update", Integer.class,id);
        CatalogosController.encontrado(veiculo.size());
        verificarCliente(d.clienteId);
        int atual = sql.queryForObject("select cliente_id from titularidade_veiculo where veiculo_id=? and fim is null", Integer.class,id);
        if (atual == d.clienteId) throw new ResponseStatusException(HttpStatus.CONFLICT, "Este cliente já é o titular atual.");
        var instante = sql.queryForObject("select clock_timestamp()", OffsetDateTime.class);
        sql.update("update titularidade_veiculo set fim=? where veiculo_id=? and fim is null", instante, id);
        int periodo = sql.queryForObject("""
            insert into titularidade_veiculo(veiculo_id,cliente_id,usuario_id,inicio) values (?,?,?,?) returning id
            """, Integer.class, id,d.clienteId,acesso.id(),instante);
        return Map.of("id",periodo);
    }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable int id) {
        acesso.exigirAtendimento();
        CatalogosController.encontrado(sql.update("update veiculo set ativo=false where id=? and ativo", id));
    }

    @GetMapping("/{id}/historico")
    public Map<String,Object> historico(@PathVariable int id) {
        acesso.exigirAtendimento();
        CatalogosController.encontrado(sql.queryForList("select id from veiculo where id=?",Integer.class,id).size());
        var titulares = sql.queryForList("""
            select t.id,c.id as "clienteId",c.nome as "nomeCliente",t.inicio,t.fim,u.nome as responsavel
            from titularidade_veiculo t join cliente c on c.id=t.cliente_id join usuario u on u.id=t.usuario_id
            where t.veiculo_id=? order by t.inicio desc
            """,id);
        var ordens = sql.queryForList("""
            select o.id,o.numero,o.abertura,o.situacao,c.nome as "nomeCliente",c.id as "clienteId"
            from ordem_servico o join cliente c on c.id=o.cliente_atendimento_id
            where o.veiculo_id=? order by o.abertura desc
            """,id);
        return Map.of("titulares", titulares,"ordens",ordens);
    }
    private void verificarCliente(int id) {
        if (!Boolean.TRUE.equals(sql.queryForObject("select exists(select from cliente where id=?)",Boolean.class,id)))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente não encontrado.");
    }
    private void verificarPlaca(String texto, int ignorar) {
        if (Boolean.TRUE.equals(sql.queryForObject("select exists(select from veiculo where ativo and placa=? and id<>?)",
                Boolean.class, placa(texto), ignorar)))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um veículo ativo com esta placa.");
    }

    private String placa(String texto) {
        String normalizada = texto.toUpperCase(Locale.ROOT).replaceAll("[\\s-]", "");
        if (normalizada.isBlank()) throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "Informe a placa.");
        return normalizada;
    }
}
