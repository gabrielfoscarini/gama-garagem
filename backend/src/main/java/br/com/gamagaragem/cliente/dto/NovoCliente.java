package br.com.gamagaragem.cliente.dto;

import jakarta.validation.constraints.Pattern;

public record NovoCliente(
    @Pattern(regexp = "[^\\x00]*", message = "O nome contém um caractere incompatível.") String nome,
    @Pattern(regexp = "[^\\x00]*", message = "O CPF contém um caractere incompatível.") String cpf,
    @Pattern(regexp = "[^\\x00]*", message = "O telefone contém um caractere incompatível.") String telefone
) {
    public NovoCliente {
        nome = limpar(nome);
        cpf = limpar(cpf);
        telefone = limpar(telefone);
    }

    private static String limpar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.strip();
    }
}
