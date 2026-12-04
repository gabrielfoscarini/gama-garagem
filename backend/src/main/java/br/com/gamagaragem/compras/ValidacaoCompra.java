package br.com.gamagaragem.compras;

import java.math.BigDecimal;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

final class ValidacaoCompra {
    private ValidacaoCompra() {}

    static ResponseStatusException invalido(String msg) { return new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, msg); }
    static ResponseStatusException conflito(String msg) { return new ResponseStatusException(HttpStatus.CONFLICT, msg); }
    static ResponseStatusException ausente(String msg) { return new ResponseStatusException(HttpStatus.NOT_FOUND, msg); }

    static void quantidade(BigDecimal valor) {
        if (valor == null || valor.signum() <= 0 || valor.stripTrailingZeros().scale() > 3 || valor.compareTo(new BigDecimal("10000000")) >= 0) {
            throw invalido("Informe quantidade positiva compatível com até três casas decimais.");
        }
    }

    static void custo(BigDecimal valor) {
        if (valor == null || valor.signum() < 0 || valor.stripTrailingZeros().scale() > 10 || valor.compareTo(new BigDecimal("10000000000")) >= 0) {
            throw invalido("Custo unitário inválido ou com precisão incompatível.");
        }
    }
}
