package br.com.gamagaragem.cliente.service;

import br.com.gamagaragem.cliente.dto.*;
import br.com.gamagaragem.cliente.entity.Cliente;
import br.com.gamagaragem.cliente.repository.ClienteRepository;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class ClienteService {
    private final ClienteRepository clientes;

    public ClienteService(ClienteRepository clientes) {
        this.clientes = clientes;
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
}
