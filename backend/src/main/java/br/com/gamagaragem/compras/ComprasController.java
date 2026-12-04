package br.com.gamagaragem.compras;

import java.util.*;
import java.io.IOException;
import java.time.LocalDate;
import jakarta.servlet.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import br.com.gamagaragem.acesso.AcessoOficina;

@RestController
@RequestMapping("/api/v1")
public class ComprasController {
    private final CompraService compras;
    private final EstoqueService estoque;
    private final AcessoOficina acesso;
    public ComprasController(CompraService compras, EstoqueService estoque, AcessoOficina acesso) {
        this.compras=compras; this.estoque=estoque; this.acesso=acesso;
    }
    @GetMapping("/compras") public Object listar(){return compras.listar();}
    @GetMapping("/compras/{id}") public Object detalhe(@PathVariable int id){return compras.detalhe(id);}
    @PostMapping("/compras") @ResponseStatus(HttpStatus.CREATED)
    public Object criar(@RequestBody CompraService.Formulario pedido){return Map.of("id",compras.criar(pedido));}
    @PutMapping("/compras/{id}") public void corrigir(@PathVariable int id,@RequestBody CompraService.Formulario pedido){compras.corrigir(id,pedido);}
    public record Revisao(Integer revisao, Map<Integer,java.math.BigDecimal> quantidades){}
    @PostMapping("/compras/{id}/recebimento") public void receber(@PathVariable int id,@RequestBody Revisao pedido){compras.receber(id,pedido.revisao(),pedido.quantidades());}
    @GetMapping("/estoque") public Object saldos(){return estoque.saldos();}
    @GetMapping("/estoque/{id}") public Object historico(@PathVariable int id){return estoque.historico(id);}
    @PostMapping("/estoque/ajustes") public void ajustar(@RequestBody EstoqueService.Ajuste pedido){estoque.ajustar(pedido);}
    @GetMapping("/relatorios/compras") public Object relatorio(@RequestParam LocalDate inicio,@RequestParam LocalDate fim){return compras.relatorio(inicio,fim);}
    @PostMapping("/compras/importacoes-xml") public CompraService.Previa importar(HttpServletRequest req) throws IOException {
        acesso.exigirAtendimento();
        byte[] bytes=req.getInputStream().readNBytes(NfeLocal.LIMITE+1);
        if(bytes.length>NfeLocal.LIMITE) throw new ResponseStatusException(HttpStatus.CONTENT_TOO_LARGE,"O XML excede 2 MB.");
        var previa=compras.prever(bytes);
        req.getSession().setAttribute("previaCompra",previa);
        return previa;
    }
    @PostMapping("/compras/importacoes-xml/confirmar") @ResponseStatus(HttpStatus.CREATED)
    public Object confirmar(@RequestBody CompraService.ConfirmacaoXml dados,HttpSession sessao){
        int id=compras.confirmarXml((CompraService.Previa)sessao.getAttribute("previaCompra"),dados);
        sessao.removeAttribute("previaCompra"); return Map.of("id",id);
    }
}
