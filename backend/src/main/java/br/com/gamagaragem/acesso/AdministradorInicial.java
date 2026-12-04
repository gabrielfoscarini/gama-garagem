package br.com.gamagaragem.acesso;

import java.util.Locale;
import org.springframework.boot.*;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AdministradorInicial implements ApplicationRunner {
    private final JdbcTemplate sql;
    private final PasswordEncoder senhas;
    private final Environment ambiente;

    public AdministradorInicial(JdbcTemplate sql, PasswordEncoder senhas, Environment ambiente) {
        this.sql = sql;
        this.senhas = senhas;
        this.ambiente = ambiente;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        sql.execute("lock table usuario in share row exclusive mode");
        if (Boolean.TRUE.equals(sql.queryForObject("select exists(select 1 from usuario)", Boolean.class))) return;

        String email = ambiente.getProperty("GAMA_ADMIN_EMAIL", "").strip().toLowerCase(Locale.ROOT);
        String senha = ambiente.getProperty("GAMA_ADMIN_SENHA", "");
        if (!email.matches("[^@\\s]+@[^@\\s]+") || senha.isBlank()) {
            throw new IllegalStateException("Primeiro acesso: defina GAMA_ADMIN_EMAIL com um e-mail e GAMA_ADMIN_SENHA antes de iniciar.");
        }
        sql.update("insert into usuario (email, nome, senha_hash, perfil, ativo) values (?, ?, ?, 'ADMINISTRADOR', true)",
            email, "Administrador", senhas.encode(senha));
    }
}
