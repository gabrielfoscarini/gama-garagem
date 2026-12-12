---
cssclasses: [gama-modelos]
---
## Anexo A — DER completo

O modelo lógico completo reúne as 21 entidades e seus relacionamentos. A seção 9 apresenta três recortes para leitura durante a exposição.

### Mermaid completo e editável

```mermaid
erDiagram
    Cliente {
        int id PK
        text nome
        text cpf
        text telefone
    }
    Veiculo {
        int id PK
        text placa "Única entre ativos"
        bool ativo
        text tipo
        text modelo
    }
    Usuario {
        int id PK
        text email UK
        text nome
        text senhaHash
        text perfil
        bool ativo
    }
    ConfiguracaoOficina {
        int id PK
        text nome
        text cnpj UK
    }
    TitularidadeVeiculo {
        int id PK
        int veiculoId FK
        int clienteId FK
        int usuarioId FK
        timestamp inicio
        timestamp fim
    }
    Fornecedor {
        int id PK
        text nome
        text documento UK
        text telefone
    }
    Peca {
        int id PK
        text codigo UK
        text descricao
        text unidade
        decimal custoCadastro
        decimal precoVenda
    }
    Servico {
        int id PK
        text descricao
        decimal valorPadrao
    }
    Compra {
        int id PK
        int oficinaId FK
        int fornecedorId FK
        int usuarioId FK
        date dataCompra
        text situacao
        text origem
        text chaveAcessoNFe UK
        text numeroNota
        text serie
    }
    ItemCompra {
        int id PK
        int compraId FK
        int pecaId FK
        text codigoXml
        text descricaoXml
        decimal quantidade
        decimal custoUnitario
    }
    Recebimento {
        int id PK
        int compraId FK
        int usuarioId FK
        timestamp dataRecebimento
    }
    OrdemServico {
        int id PK
        int veiculoId FK
        int clienteAtendimentoId FK
        text numero UK
        text situacao
        int quilometragem
        text queixa
        text diagnostico
        timestamp abertura
        timestamp conclusao
        timestamp entrega
    }
    VersaoOrcamento {
        int id PK
        int osId FK
        int usuarioId FK
        int numero
        text tipo
        text situacao
        decimal totalAnterior
        decimal totalProposto
        timestamp criacao
        timestamp envio
    }
    DecisaoOrcamento {
        int id PK
        int versaoId FK
        int usuarioId FK
        text respondente
        text resposta
        text meio
        decimal valorApresentado
        timestamp respondidaEm
        timestamp registradaEm
        int linkId FK
        text origem
        text cpfInformado
        text emailInformado
        text versaoTermos
        bool aceitouTermos
    }
    OSPeca {
        int id PK
        int versaoId FK
        int pecaId FK
        int substituiId FK
        text descricaoHistorica
        decimal quantidade
        decimal precoUnitario
        timestamp utilizadaEm
    }
    OSServico {
        int id PK
        int versaoId FK
        int servicoId FK
        int substituiId FK
        text descricaoHistorica
        decimal valor
        timestamp executadoEm
    }
    EventoOS {
        int id PK
        int osId FK
        int usuarioId FK
        int versaoId FK
        int osPecaId FK
        int osServicoId FK
        text tipo
        text estadoAnterior
        text estadoNovo
        timestamp data
        text descricao
    }
    EvidenciaOS {
        int id PK
        int osId FK
        int usuarioId FK
        text momento
        bytea arquivo
        text tipo
        text legenda
        timestamp data
    }
    ChecklistOS {
        int id PK
        int osId FK
        int usuarioId FK
        text momento
        text item
        text resposta
        timestamp data
    }
    MovimentoEstoque {
        int id PK
        int pecaId FK
        int usuarioId FK
        int confirmadorId FK
        int itemCompraId FK
        int recebimentoId FK
        int osPecaId FK
        text chaveOperacao UK
        text origem
        text direcao
        decimal quantidade
        decimal saldoAnterior
        decimal saldoPosterior
        text motivo
        timestamp data
        timestamp confirmadoNegativoEm
    }
    LinkOrcamento {
        int id PK
        int versaoId FK
        int emissorId FK
        text tokenHash UK
        timestamp criadoEm
        timestamp expiraEm
        timestamp revogadoEm
        timestamp usadoEm
    }
    Veiculo ||--|{ TitularidadeVeiculo : tem_periodos
    Cliente ||--o{ TitularidadeVeiculo : foi_titular
    Usuario ||--o{ TitularidadeVeiculo : registra_troca
    ConfiguracaoOficina ||--o{ Compra : recebe_nota
    Fornecedor ||--o{ Compra : fornece
    Usuario ||--o{ Compra : registra_compra
    Peca ||--o{ ItemCompra : vincula
    Usuario ||--o{ Recebimento : confere
    Veiculo ||--o{ OrdemServico : recebe_atendimento
    Cliente ||--o{ OrdemServico : cliente_historico
    OrdemServico ||--o{ VersaoOrcamento : possui
    Usuario ||--o{ VersaoOrcamento : elabora
    Usuario |o--o{ DecisaoOrcamento : registra_resposta
    VersaoOrcamento ||--o{ OSPeca : propoe_peca
    Peca ||--o{ OSPeca : identifica
    VersaoOrcamento ||--o{ OSServico : propoe_servico
    Servico ||--o{ OSServico : identifica
    OrdemServico ||--|{ EventoOS : tem_historico
    Usuario |o--o{ EventoOS : registra_evento
    OrdemServico ||--o{ EvidenciaOS : tem_foto
    Usuario ||--o{ EvidenciaOS : anexa
    OrdemServico ||--o{ ChecklistOS : tem_resposta
    Usuario ||--o{ ChecklistOS : confere_item
    Peca ||--o{ MovimentoEstoque : movimenta
    Usuario ||--o{ MovimentoEstoque : lanca
    VersaoOrcamento ||--o{ LinkOrcamento : autoriza
    Usuario ||--o{ LinkOrcamento : emite
    LinkOrcamento |o--o| DecisaoOrcamento : registra
    Compra ||--|{ ItemCompra : contem
    Compra ||--o{ Recebimento : recebe_entregas
    VersaoOrcamento ||--o| DecisaoOrcamento : recebe_decisao
    OSPeca |o--o{ OSPeca : reve_peca
    OSServico |o--o{ OSServico : reve_servico
    VersaoOrcamento |o--o{ EventoOS : contextualiza
    OSPeca |o--o{ EventoOS : detalha_uso
    OSServico |o--o{ EventoOS : detalha_execucao
    Usuario |o--o{ MovimentoEstoque : confirma_negativo
    Recebimento |o--o{ MovimentoEstoque : gera_entradas
    ItemCompra |o--o{ MovimentoEstoque : gera_entrada
    OSPeca |o--o| MovimentoEstoque : gera_saida
```

<span style="color:var(--gama-revisao, #ad283c)">Ao cadastrar um veículo, registrar a titularidade inicial. Ao abrir uma OS, criar o primeiro evento de histórico junto com o atendimento. As duas relações têm mínimo de um registro desde a criação.</span>
