package br.com.gamagaragem.acesso;

import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AcessoOficina {
    private record Conta(int id, String perfil) {}
    private final JdbcTemplate sql;

    public AcessoOficina(JdbcTemplate sql) { this.sql = sql; }

    private Conta conta() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) throw semSessao();
        return sql.query("select id, perfil from usuario where email = ? and id = ? and ativo",
            (rs, i) -> new Conta(rs.getInt("id"), rs.getString("perfil")), auth.getName(), Usuarios.idDaSessao())
            .stream().findFirst().orElseThrow(this::semSessao);
    }

    private ResponseStatusException semSessao() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Entre com uma conta ativa para continuar.");
    }

    public int id() { return conta().id(); }
    public String perfil() { return conta().perfil(); }
    public void exigirEquipe() { exigir("ADMINISTRADOR", "ATENDENTE", "MECANICO"); }
    public void exigirAtendimento() { exigir("ADMINISTRADOR", "ATENDENTE"); }
    public void exigirOperacional() { exigir("ADMINISTRADOR", "MECANICO"); }
    public void exigirAdministrador() { exigir("ADMINISTRADOR"); }
    public void exigirExibicao() { exigir("EXIBICAO"); }

    private void exigir(String... perfis) {
        if (!Set.of(perfis).contains(perfil()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Seu perfil não tem permissão para esta operação.");
    }
}
