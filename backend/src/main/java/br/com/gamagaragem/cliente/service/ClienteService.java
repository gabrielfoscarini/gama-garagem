package br.com.gamagaragem.cliente.service;

import br.com.gamagaragem.cliente.dto.*;
import br.com.gamagaragem.cliente.entity.Cliente;
import br.com.gamagaragem.cliente.repository.ClienteRepository;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class ClienteService {
    private final ClienteRepository clientes;
    private final JdbcTemplate sql;

    public ClienteService(ClienteRepository clientes, JdbcTemplate sql) {
        this.clientes = clientes;
        this.sql = sql;
    }

    @Transactional
    public ClienteResposta cadastrar(NovoCliente dados) {
        validar(dados);
        return ClienteResposta.de(clientes.save(new Cliente(dados.nome(), dados.cpf(), dados.telefone())));
    }

    private void validar(NovoCliente dados) {
        if (dados.nome() == null && dados.cpf() == null && dados.telefone() == null) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "O cadastro está vazio. Preencha algum dado do cliente.");
        }
    }

    @Transactional
    public ClienteResposta atualizar(int id, NovoCliente dados) {
        validar(dados);
        Cliente cliente = clientes.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente não encontrado."));
        cliente.atualizar(dados.nome(), dados.cpf(), dados.telefone());
        return ClienteResposta.de(cliente);
    }

    public ClienteResposta consultar(int id) {
        return clientes.findById(id).map(ClienteResposta::de)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente não encontrado."));
    }

    public Page<ClienteResposta> listar(String nome, int pagina) {
        if (pagina < 0 || nome.indexOf(0) >= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Parâmetros de consulta inválidos.");
        }
        Pageable ordem = PageRequest.of(pagina, 20, Sort.by(Sort.Direction.DESC, "id"));
        Page<Cliente> registros = nome.isBlank() ? clientes.findAll(ordem)
            : clientes.findByNomeContainingIgnoreCase(nome.strip(), ordem);
        return registros.map(ClienteResposta::de);
    }

    /**
     * Frota ativa, atendimentos em curso e última visita dos clientes informados,
     * em uma consulta só — a listagem não pode disparar uma consulta por linha.
     */
    public Map<Integer, ContagemCliente> contagens(List<Integer> ids) {
        if (ids.isEmpty()) return Map.of();
        String marcadores = ids.stream().map(id -> "?").collect(Collectors.joining(","));
        var linhas = sql.queryForList("""
            select c.id as id,
                (select count(*) from titularidade_veiculo t join veiculo v on v.id = t.veiculo_id
                   where t.cliente_id = c.id and t.fim is null and v.ativo) as veiculos,
                (select count(*) from ordem_servico o where o.cliente_atendimento_id = c.id
                   and o.situacao not in ('ENTREGUE','RECUSADA')) as abertas,
                (select to_char(max(o.abertura) at time zone 'America/Sao_Paulo', 'YYYY-MM-DD')
                   from ordem_servico o where o.cliente_atendimento_id = c.id) as ultima
            from cliente c where c.id in (%s)
            """.formatted(marcadores), ids.toArray());
        return linhas.stream().collect(Collectors.toMap(
            linha -> ((Number) linha.get("id")).intValue(),
            linha -> new ContagemCliente(((Number) linha.get("veiculos")).intValue(),
                ((Number) linha.get("abertas")).intValue(), (String) linha.get("ultima"))));
    }
}
