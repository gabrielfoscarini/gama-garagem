package br.com.gamagaragem;

import java.net.*;
import java.net.http.*;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.UUID;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
abstract class ApiTestBase {
    abstract String schema();
    static final String ADMIN = "admin@example.invalid";
    static final String SENHA = UUID.randomUUID().toString();
    static final String CLIENTES = "/api/v1/clientes";
    static final String SESSAO = "/api/v1/sessao";
    @LocalServerPort int porta;
    @Autowired JdbcTemplate sql;
    @Autowired PasswordEncoder senhas;
    @Autowired ObjectMapper json;
    HttpClient navegador;

    static void configurar(DynamicPropertyRegistry props, String schema) {
        props.add("spring.datasource.url", () -> System.getenv().getOrDefault("GAMA_TEST_DB_URL",
            "jdbc:postgresql://127.0.0.1:55432/gama_teste"));
        props.add("spring.flyway.schemas", () -> schema);
        props.add("spring.datasource.hikari.connection-init-sql", () -> "SET search_path TO " + schema);
        props.add("GAMA_ADMIN_EMAIL", () -> ADMIN);
        props.add("GAMA_ADMIN_SENHA", () -> SENHA);
    }

    @BeforeAll
    void contas() {
        for (String perfil : new String[]{"ATENDENTE", "MECANICO"}) {
            sql.update("insert into usuario(email,nome,senha_hash,perfil,ativo) values (?,?,?,?,true)",
                perfil.toLowerCase() + "@example.invalid", perfil, senhas.encode(SENHA), perfil);
        }
    }

    @BeforeEach
    void novaSessao() {
        navegador = HttpClient.newBuilder().cookieHandler(new CookieManager(null, CookiePolicy.ACCEPT_ALL)).build();
    }

    @AfterAll
    void limparEsquemaDaExecucao() {
        sql.execute("DROP SCHEMA " + schema() + " CASCADE");
    }

    HttpRequest.Builder rota(String caminho) {
        return HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + porta + caminho));
    }

    HttpResponse<String> get(String caminho) throws Exception {
        return navegador.send(rota(caminho).GET().build(), BodyHandlers.ofString());
    }

    HttpResponse<String> post(String caminho, String corpo, String tipo, boolean comToken) throws Exception {
        var pedido = rota(caminho).header("Content-Type", tipo);
        if (comToken) pedido.header("X-CSRF-TOKEN", json.readTree(get(SESSAO + "/csrf").body()).get("token").asString());
        return navegador.send(pedido.POST(HttpRequest.BodyPublishers.ofString(corpo)).build(), BodyHandlers.ofString());
    }

    int entrar(String email, String senha) throws Exception {
        return post(SESSAO + "/entrar", "email=" + email + "&senha=" + senha,
            "application/x-www-form-urlencoded", true).statusCode();
    }

    HttpResponse<String> criar(String corpo) throws Exception {
        return post(CLIENTES, corpo, "application/json", true);
    }

    tools.jackson.databind.JsonNode enviar(String rota, Object payload, int status) throws Exception {
        var res=post(rota,json.writeValueAsString(payload),"application/json",true);
        assertThat(res.statusCode()).as("%s: %s",rota,res.body()).isEqualTo(status);
        return res.body().isBlank()?json.createObjectNode():json.readTree(res.body());
    }

}
