package br.com.gamagaragem.acesso;

import java.security.Principal;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/sessao")
public class SessaoController {
    private final Usuarios usuarios;

    public SessaoController(Usuarios usuarios) {
        this.usuarios = usuarios;
    }

    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken csrf) {
        return Map.of("token", csrf.getToken());
    }

    @GetMapping
    public Usuarios.Sessao atual(Principal principal) {
        return usuarios.sessaoAtiva(principal.getName())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Conta inativa."));
    }
}
