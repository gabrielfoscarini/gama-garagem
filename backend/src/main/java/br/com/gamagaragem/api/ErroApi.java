package br.com.gamagaragem.api;

import java.util.Map;
import org.springframework.dao.*;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class ErroApi {
    private ResponseEntity<Map<String, String>> resposta(HttpStatusCode status, String mensagem) {
        return ResponseEntity.status(status).body(Map.of("mensagem", mensagem));
    }

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<?> conhecido(ResponseStatusException erro) {
        return resposta(erro.getStatusCode(), erro.getReason());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<?> validacao(MethodArgumentNotValidException erro) {
        return resposta(HttpStatus.UNPROCESSABLE_CONTENT, erro.getBindingResult().getAllErrors().getFirst().getDefaultMessage());
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    ResponseEntity<?> formato() {
        return resposta(HttpStatus.BAD_REQUEST, "Confira os campos e o formato dos dados enviados.");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<?> conflito() {
        return resposta(HttpStatus.CONFLICT, "O registro conflita com uma restrição do banco.");
    }

    @ExceptionHandler({DataAccessException.class, CannotCreateTransactionException.class})
    ResponseEntity<?> banco() {
        return resposta(HttpStatus.SERVICE_UNAVAILABLE, "Não foi possível acessar o banco de dados. Tente novamente.");
    }
}
