---
cssclasses: [gama-modelos]
---
## 10. Diagrama de classes

### Classes de domínio propostas

Modelo conceitual com comportamentos.

<span style="color:var(--gama-revisao, #ad283c)">ItemPecaOS e ItemServicoOS representam as linhas OSPeca e OSServico no DER. A aprovação da linha deriva da versão decidida e vigente.</span>
#### Atendimento

```mermaid
classDiagram
    direction TB
    class TitularidadeVeiculo {
        +veiculoId
        +clienteId
        +inicio
        +fim
    }
    class ChecklistOS {
        +momento
        +item
        +resposta
        +data
    }
    class EventoOS {
        +tipo
        +estadoAnterior
        +estadoNovo
        +data
        +descricao
    }
    class DecisaoOrcamento {
        +respondente
        +resposta
        +origem
        +valorApresentado
        +respondidaEm
    }
    class OrdemServico {
        +id
        +status
        +clienteAtendimentoId
        +registrarDiagnostico(texto)
        +calcularOrcamento()
        +registrarDecisao(decisao)
        +incluirAdicionalPendente()
        +decidirAdicional(item, decisao)
        +concluir()
        +registrarEntrega()
        +registrarEvento()
        +anexarEvidencia()
    }
    class ItemPecaOS {
        +pecaId
        +quantidade
        +valorUnitario
        +statusDecisao
        +statusUso
        +marcarUtilizada()
    }
    class ItemServicoOS {
        +servicoId
        +valor
        +statusDecisao
        +statusExecucao
        +marcarExecutado()
    }
    class Veiculo {
        +id
        +placa
        +consultarTitularAtual()
        +registrarTitularidade()
    }
    VersaoOrcamento "1" *-- "0..*" ItemPecaOS
    VersaoOrcamento "1" *-- "0..*" ItemServicoOS
    Veiculo "1" <-- "0..*" OrdemServico

    class VersaoOrcamento {
        +numero
        +totalProposto
        +statusDecisao
        +registrarDecisao()
    }
    class EvidenciaOS {
        +momento
        +arquivo
        +data
    }
    OrdemServico "1" *-- "0..*" VersaoOrcamento
    OrdemServico "1" *-- "0..*" EvidenciaOS
    OrdemServico "1" *-- "0..*" ChecklistOS
    OrdemServico "1" *-- "1..*" EventoOS
    VersaoOrcamento "1" *-- "0..1" DecisaoOrcamento
    Veiculo "1" *-- "1..*" TitularidadeVeiculo
```



#### Compra e movimentação

```mermaid
classDiagram
    direction TB
    class Compra {
        +fornecedorId
        +status
        +adicionarItem()
        +calcularTotal()
        +confirmarRecebimento()
    }
    class ItemCompra {
        +pecaId
        +quantidade
        +custoUnitario
    }
    class MovimentoEstoque {
        +pecaId
        +tipo
        +quantidade
        +origem
        +origemId
        +motivo
        +chaveOperacao
        +usuarioId
    }
    class ServicoEstoque {
        +consultarSaldo()
        +avisarSaldoNegativo()
        +registrarEntrada()
        +registrarSaida()
        +registrarAjuste()
        +registrarSaldoInicial()
    }
    Compra "1" *-- "1..*" ItemCompra
    ServicoEstoque ..> MovimentoEstoque : registra
    ServicoEstoque ..> ItemCompra : valida origem
```



### Responsabilidade das camadas

A entidade valida seu estado local. Um serviço de aplicação coordena autorização, transação e persistência quando compra, OS ou ajuste afetam o estoque. A confirmação de consumo não pode ocorrer apenas alterando o status da entidade em memória.

Consultas de relatórios são responsabilidade do serviço de aplicação: autorizar usuário, validar período e consultar totais, sem criar movimentações.


<span style="color:var(--gama-revisao, #ad283c)">Uma proposta aprovada libera suas linhas. O serviço de aplicação confere se a linha continua vigente antes de confirmar o uso. O DER detalha os campos, as referências e as restrições de integridade.</span>

### Responsabilidades

<span style="color:var(--gama-revisao, #ad283c)">LinkOrcamento controla validade e revogação. VersaoOrcamento recebe uma decisão. O serviço de aplicação coordena a atualização da OS e do histórico. O painel consulta uma projeção de OS e veículo.</span>
