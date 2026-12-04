package br.com.gamagaragem.acesso;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.authentication.AnonymousAuthenticationToken;

@Configuration
@EnableMethodSecurity
public class Seguranca {
    @Bean
    PasswordEncoder senhas() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain filtros(HttpSecurity http) {
        return http
            .authorizeHttpRequests(regras -> regras
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers("/api/v1/sessao/csrf", "/api/v1/publico/orcamentos/**").permitAll()
                .requestMatchers("/api/v1/sessao").authenticated()
                .requestMatchers("/api/v1/**").authenticated()
                .anyRequest().denyAll())
            .requestCache(cache -> cache.disable())
            .formLogin(login -> login.loginProcessingUrl("/api/v1/sessao/entrar").usernameParameter("email")
                .passwordParameter("senha")
                .successHandler((req, res, auth) -> res.setStatus(204))
                .failureHandler((req, res, erro) -> {
                    if (erro instanceof InternalAuthenticationServiceException) {
                        mensagem(res, 503, "Não foi possível consultar as credenciais.");
                    } else {
                        mensagem(res, 401, "E-mail ou senha inválidos ou conta inativa.");
                    }
                }).permitAll())
            .logout(logout -> logout.logoutUrl("/api/v1/sessao/sair").deleteCookies("JSESSIONID")
                .logoutSuccessHandler((req, res, auth) -> res.setStatus(204)))
            .exceptionHandling(erros -> erros
                .authenticationEntryPoint((req, res, ex) -> mensagem(res, 401, "Entre para continuar."))
                .accessDeniedHandler((req, res, ex) -> {
                    Authentication identidade = SecurityContextHolder.getContext().getAuthentication();
                    if (identidade == null || identidade instanceof AnonymousAuthenticationToken) mensagem(res, 401, "Inicie uma sessão e tente novamente.");
                    else mensagem(res, 403, "Acesso negado. Confira a sessão e as permissões.");
                }))
            .build();
    }

    private static void mensagem(HttpServletResponse res, int status, String mensagem) throws IOException {
        res.setStatus(status);
        res.setContentType("application/json;charset=UTF-8");
        res.getWriter().write("{\"mensagem\":\"" + mensagem + "\"}");
    }
}
