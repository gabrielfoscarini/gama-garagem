package br.com.gamagaragem.acesso;

import java.util.Locale;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Repository;

@Repository
public class Usuarios implements UserDetailsService {
    public record Sessao(String nome, String perfil) {}
    private final JdbcTemplate sql;

    public Usuarios(JdbcTemplate sql) {
        this.sql = sql;
    }

    private static final class Conta extends User {
        final int id;
        Conta(int id,String email,String hash,String perfil,boolean ativo) {
            super(email, hash, ativo, true, true, true,
                org.springframework.security.core.authority.AuthorityUtils.createAuthorityList("ROLE_"+perfil));
            this.id=id;
        }
    }

    static int idDaSessao() {
        var auth=org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        return auth!=null && auth.getPrincipal() instanceof Conta conta ? conta.id : -1;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        return sql.query("select id, email, senha_hash, perfil, ativo from usuario where email = ?",
            (rs, n) -> new Conta(rs.getInt("id"),rs.getString("email"),rs.getString("senha_hash"),rs.getString("perfil"),rs.getBoolean("ativo")),
            email.strip().toLowerCase(Locale.ROOT)).stream().findFirst()
            .orElseThrow(() -> new UsernameNotFoundException("Credencial inválida."));
    }

    public boolean podeManterClientes(String email) {
        return sessaoAtiva(email).map(u -> u.perfil().equals("ADMINISTRADOR") || u.perfil().equals("ATENDENTE")).orElse(false);
    }

    public Optional<Sessao> sessaoAtiva(String email) {
        return sql.query("select nome, perfil from usuario where email = ? and id = ? and ativo",
            (rs, n) -> new Sessao(rs.getString("nome"), rs.getString("perfil")), email,idDaSessao()).stream().findFirst();
    }
}
