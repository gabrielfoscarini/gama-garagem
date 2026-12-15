package br.com.gamagaragem.cliente.controller;

import br.com.gamagaragem.cliente.dto.*;
import br.com.gamagaragem.cliente.service.ClienteService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@PreAuthorize("@usuarios.podeManterClientes(authentication.name)")
@RequestMapping("/api/v1/clientes")
public class ClienteController {
    private final ClienteService service;

    public ClienteController(ClienteService service) {
        this.service = service;
    }

    public record Resumo(int id, String nome, String telefone, int veiculos, int ordensAbertas, String ultimaVisita) {
        static Resumo de(ClienteResposta cliente, ContagemCliente contagem) {
            return new Resumo(cliente.id(), cliente.nome(), cliente.telefone(),
                contagem.veiculos(), contagem.ordensAbertas(), contagem.ultimaVisita());
        }
    }

    public record Lista(List<Resumo> clientes, long total, int paginas) {}

    @GetMapping
    public Lista listar(@RequestParam(defaultValue = "") String nome, @RequestParam(defaultValue = "0") int pagina) {
        var resultado = service.listar(nome, pagina);
        var contagens = service.contagens(resultado.getContent().stream().map(ClienteResposta::id).toList());
        var clientes = resultado.getContent().stream()
            .map(cliente -> Resumo.de(cliente, contagens.getOrDefault(cliente.id(), ContagemCliente.VAZIA)))
            .toList();
        return new Lista(clientes, resultado.getTotalElements(), resultado.getTotalPages());
    }

    @GetMapping("/{id}")
    public ClienteResposta consultar(@PathVariable int id) {
        return service.consultar(id);
    }

    @PutMapping("/{id}")
    public ClienteResposta atualizar(@PathVariable int id, @Valid @RequestBody NovoCliente dados) {
        return service.atualizar(id, dados);
    }

    @PostMapping
    public ResponseEntity<ClienteResposta> cadastrar(@Valid @RequestBody NovoCliente dados) {
        ClienteResposta cliente = service.cadastrar(dados);
        return ResponseEntity.created(URI.create("/api/v1/clientes/" + cliente.id())).body(cliente);
    }
}
