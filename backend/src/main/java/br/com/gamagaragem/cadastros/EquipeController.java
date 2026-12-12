package br.com.gamagaragem.cadastros;

import br.com.gamagaragem.acesso.AcessoOficina;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/usuarios")
public class EquipeController {
    private final JdbcTemplate sql;
    private final AcessoOficina acesso;
    private final PasswordEncoder senhas;

    public EquipeController(JdbcTemplate sql, AcessoOficina acesso, PasswordEncoder senhas) {
        this.sql = sql; this.acesso = acesso; this.senhas = senhas;
    }

    public record Dados(@NotBlank String nome, @NotBlank @Email String email,
        @NotNull @Pattern(regexp="ADMINISTRADOR|ATENDENTE|MECANICO|EXIBICAO") String perfil,
        @NotNull Boolean ativo, String senha) {}

    @GetMapping public List<Map<String,Object>> listar() {
        acesso.exigirAdministrador();
        return sql.queryForList("select id,nome,email,perfil,ativo from usuario order by nome,id");
    }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Integer> criar(@Valid @RequestBody Dados d) {
        acesso.exigirAdministrador();
        if (d.senha == null || d.senha.isBlank())
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "Informe a senha para criar a conta.");
        return Map.of("id", sql.queryForObject("""
            insert into usuario(nome,email,perfil,ativo,senha_hash) values (?,?,?,?,?) returning id
            """, Integer.class, d.nome.strip(), d.email.strip().toLowerCase(Locale.ROOT), d.perfil, d.ativo, hash(d.senha)));
    }

    @PutMapping("/{id}") @Transactional @ResponseStatus(HttpStatus.NO_CONTENT)
    public void atualizar(@PathVariable int id, @Valid @RequestBody Dados d) {
        // Serializa alterações de perfil para proteger o último administrador inclusive sob concorrência.
        acesso.exigirAdministrador();
        sql.execute("lock table usuario in share row exclusive mode");
        acesso.exigirAdministrador();
        if ((!d.ativo || !d.perfil.equals("ADMINISTRADOR")) && Boolean.TRUE.equals(sql.queryForObject("""
            select exists(select 1 from usuario where id=? and perfil='ADMINISTRADOR' and ativo)
              and not exists(select 1 from usuario where id<>? and perfil='ADMINISTRADOR' and ativo)
            """, Boolean.class, id, id))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Mantenha pelo menos um administrador ativo.");
        }
        String novaSenha = d.senha == null || d.senha.isEmpty() ? null : hash(d.senha);
        CatalogosController.encontrado(sql.update("""
            update usuario set nome=?,email=?,perfil=?,ativo=?,senha_hash=coalesce(?,senha_hash) where id=?
            """, d.nome.strip(), d.email.strip().toLowerCase(Locale.ROOT), d.perfil, d.ativo, novaSenha, id));
    }

    private String hash(String senha) {
        if (senha.isBlank() || senha.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "Informe uma senha de até 72 bytes.");
        return senhas.encode(senha);
    }
}
