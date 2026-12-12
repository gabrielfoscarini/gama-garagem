package br.com.gamagaragem.cadastros;

import br.com.gamagaragem.acesso.AcessoOficina;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1")
public class CatalogosController {
    private final JdbcTemplate sql;
    private final AcessoOficina acesso;
    public CatalogosController(JdbcTemplate sql, AcessoOficina acesso) {
        this.sql = sql;
        this.acesso = acesso;
    }

    public record Peca(@NotBlank String codigo, @NotBlank String descricao, @NotBlank String unidade,
        @NotNull @PositiveOrZero @Digits(integer=10,fraction=2) BigDecimal custoCadastro,
        @NotNull @PositiveOrZero @Digits(integer=10,fraction=2) BigDecimal precoVenda) {}
    public record Servico(@NotBlank String descricao,
        @NotNull @PositiveOrZero @Digits(integer=10,fraction=2) BigDecimal valorPadrao) {}
    public record Fornecedor(@NotBlank String nome, String documento, String telefone) {}
    public record Oficina(@NotBlank String nome, String cnpj) {}

    @GetMapping("/pecas")
    public List<Map<String,Object>> pecas() {
        acesso.exigirEquipe();
        if (acesso.perfil().equals("MECANICO"))
            return sql.queryForList("select id,codigo,descricao,unidade from peca order by descricao,id");
        return sql.queryForList("""
            select id, codigo, descricao, unidade, custo_cadastro as "custoCadastro", preco_venda as "precoVenda"
            from peca order by descricao, codigo
            """);
    }
    @PostMapping("/pecas") @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Integer> criarPeca(@Valid @RequestBody Peca p) {
        acesso.exigirAtendimento();
        return Map.of("id", sql.queryForObject("""
            insert into peca(codigo,descricao,unidade,custo_cadastro,preco_venda) values (?,?,?,?,?) returning id
            """, Integer.class, p.codigo.strip(), p.descricao.strip(), p.unidade.strip(), p.custoCadastro, p.precoVenda));
    }
    @PutMapping("/pecas/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void editarPeca(@PathVariable int id, @Valid @RequestBody Peca p) {
        acesso.exigirAtendimento();
        encontrado(sql.update("update peca set codigo=?, descricao=?, unidade=?, custo_cadastro=?, preco_venda=? where id=?",
            p.codigo.strip(), p.descricao.strip(), p.unidade.strip(), p.custoCadastro, p.precoVenda, id));
    }
    @GetMapping("/servicos")
    public List<Map<String,Object>> servicos() {
        acesso.exigirEquipe();
        return sql.queryForList("select id, descricao, valor_padrao as \"valorPadrao\" from servico order by descricao,id");
    }
    @PostMapping("/servicos") @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Integer> criarServico(@Valid @RequestBody Servico s) {
        acesso.exigirAtendimento();
        return Map.of("id", sql.queryForObject("insert into servico(descricao,valor_padrao) values (?,?) returning id",
            Integer.class, s.descricao.strip(), s.valorPadrao));
    }
    @PutMapping("/servicos/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void editarServico(@PathVariable int id, @Valid @RequestBody Servico s) {
        acesso.exigirAtendimento();
        encontrado(sql.update("update servico set descricao=?, valor_padrao=? where id=?", s.descricao.strip(), s.valorPadrao, id));
    }
    @GetMapping("/fornecedores")
    public List<Map<String,Object>> fornecedores() {
        acesso.exigirEquipe();
        return sql.queryForList("select id,nome,documento,telefone from fornecedor order by nome,id");
    }
    @PostMapping("/fornecedores") @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Integer> criarFornecedor(@Valid @RequestBody Fornecedor f) {
        acesso.exigirAtendimento();
        return Map.of("id", sql.queryForObject("insert into fornecedor(nome,documento,telefone) values (?,?,?) returning id",
            Integer.class, f.nome.strip(), opcional(f.documento), opcional(f.telefone)));
    }
    @PutMapping("/fornecedores/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void editarFornecedor(@PathVariable int id, @Valid @RequestBody Fornecedor f) {
        acesso.exigirAtendimento();
        encontrado(sql.update("update fornecedor set nome=?,documento=?,telefone=? where id=?",
            f.nome.strip(), opcional(f.documento), opcional(f.telefone), id));
    }
    @GetMapping("/oficina")
    public Map<String,Object> oficina() {
        acesso.exigirAdministrador();
        return sql.queryForMap("select id,nome,cnpj from configuracao_oficina where id=1");
    }
    @PutMapping("/oficina") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void salvarOficina(@Valid @RequestBody Oficina oficina) {
        acesso.exigirAdministrador();
        sql.update("update configuracao_oficina set nome=?,cnpj=? where id=1", oficina.nome.strip(), opcional(oficina.cnpj));
    }
    static void encontrado(int quantidade) {
        if (quantidade == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cadastro não encontrado.");
    }
    static String opcional(String valor) { return valor == null || valor.isBlank() ? null : valor.strip(); }
}
