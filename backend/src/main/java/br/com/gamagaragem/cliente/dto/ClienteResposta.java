package br.com.gamagaragem.cliente.dto;

import br.com.gamagaragem.cliente.entity.Cliente;

public record ClienteResposta(Integer id, String nome, String cpf, String telefone) {
    public static ClienteResposta de(Cliente cliente) {
        return new ClienteResposta(cliente.getId(), cliente.getNome(), cliente.getCpf(), cliente.getTelefone());
    }
}
