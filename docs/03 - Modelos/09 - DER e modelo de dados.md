---
cssclasses: [gama-modelos]
---
## 9. DER e modelo de dados

<span style="color:var(--gama-revisao, #ad283c)">O modelo lógico reúne 21 entidades. Os três recortes detalham titularidade, orçamento e estoque. O desenho completo reúne atributos, chaves e vínculos de autoria.</span>

[[Anexos/Entrega/DER-completo.pdf|Ampliar o DER completo em PDF]] · [[Anexos/Entrega/DER-completo.svg|Abrir o desenho vetorial]] · [[Anexos/Entrega/DER-completo.mmd|Abrir a fonte Mermaid]]

<span style="color:var(--gama-revisao, #ad283c)">Os cabeçalhos em vermelho no desenho vetorial identificam entidades introduzidas na revisão. No Mermaid, a barra dupla indica exatamente um, o círculo indica participação opcional e o pé de galinha indica muitos. PK identifica a chave primária, FK a estrangeira e UK uma chave única.</span>

### Titularidade e atendimento

<span style="color:var(--gama-revisao, #ad283c)">O titular atual é o vínculo sem data de fim. A OS aponta diretamente para o cliente atendido. A consulta do histórico não recalcula esse cliente a partir do proprietário atual.</span>

```mermaid
erDiagram
    direction TB
    Veiculo {
        int id PK
        text placa "Única entre ativos"
        bool ativo
    }
    TitularidadeVeiculo {
        int id PK
        int veiculoId FK
        int clienteId FK
        int usuarioId FK
    }
    Cliente {
        int id PK
    }
    OrdemServico {
        int id PK
        int veiculoId FK
        int clienteAtendimentoId FK
        text numero UK
    }
    EventoOS {
        int id PK
        int osId FK
        int usuarioId FK
        int versaoId FK
        int osPecaId FK
        int osServicoId FK
    }
    EvidenciaOS {
        int id PK
        int osId FK
        int usuarioId FK
    }
    ChecklistOS {
        int id PK
        int osId FK
        int usuarioId FK
    }
    Veiculo ||--|{ TitularidadeVeiculo : tem_periodos
    Cliente ||--o{ TitularidadeVeiculo : foi_titular
    Veiculo ||--o{ OrdemServico : recebe_atendimento
    Cliente ||--o{ OrdemServico : cliente_historico
    OrdemServico ||--|{ EventoOS : tem_historico
    OrdemServico ||--o{ EvidenciaOS : tem_foto
    OrdemServico ||--o{ ChecklistOS : tem_resposta
```

### Proposta e decisão

<span style="color:var(--gama-revisao, #ad283c)">A v1 registra os itens iniciais. Cada revisão guarda as linhas novas ou substitutas, o total anterior e o total apresentado. A decisão pertence à versão. O total vigente exclui linhas substituídas e recusadas.</span>

```mermaid
erDiagram
    direction TB
    OrdemServico {
        int id PK
        int veiculoId FK
        int clienteAtendimentoId FK
        text numero UK
    }
    VersaoOrcamento {
        int id PK
        int osId FK
        int usuarioId FK
    }
    OSPeca {
        int id PK
        int versaoId FK
        int pecaId FK
        int substituiId FK
    }
    Peca {
        int id PK
        text codigo UK
    }
    OSServico {
        int id PK
        int versaoId FK
        int servicoId FK
        int substituiId FK
    }
    Servico {
        int id PK
    }
    LinkOrcamento {
        int id PK
        int versaoId FK
        int emissorId FK
        text tokenHash UK
    }
    DecisaoOrcamento {
        int id PK
        int versaoId FK
        int usuarioId FK
        int linkId FK
    }
    OrdemServico ||--o{ VersaoOrcamento : possui
    VersaoOrcamento ||--o{ OSPeca : propoe_peca
    Peca ||--o{ OSPeca : identifica
    VersaoOrcamento ||--o{ OSServico : propoe_servico
    Servico ||--o{ OSServico : identifica
    VersaoOrcamento ||--o{ LinkOrcamento : autoriza
    LinkOrcamento |o--o| DecisaoOrcamento : registra
    VersaoOrcamento ||--o| DecisaoOrcamento : recebe_decisao
    OSPeca |o--o{ OSPeca : reve_peca
    OSServico |o--o{ OSServico : reve_servico
```

### Compra e movimento de estoque

<span style="color:var(--gama-revisao, #ad283c)">O XML fornece a chave da compra e os dados dos itens. A compra pode aguardar recebimento com o saldo intacto. Uma entrada tem origem no item recebido; a saída por OS tem origem na linha de peça utilizada.</span>

```mermaid
erDiagram
    direction TB
    ConfiguracaoOficina {
        int id PK
        text cnpj UK
    }
    Compra {
        int id PK
        int oficinaId FK
        int fornecedorId FK
        int usuarioId FK
        text chaveAcessoNFe UK
    }
    Fornecedor {
        int id PK
        text documento UK
    }
    Peca {
        int id PK
        text codigo UK
    }
    ItemCompra {
        int id PK
        int compraId FK
        int pecaId FK
    }
    OSPeca {
        int id PK
        int versaoId FK
        int pecaId FK
        int substituiId FK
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
    }
    Recebimento {
        int id PK
        int compraId FK
        int usuarioId FK
    }
    ConfiguracaoOficina ||--o{ Compra : recebe_nota
    Fornecedor ||--o{ Compra : fornece
    Peca ||--o{ ItemCompra : vincula
    Peca ||--o{ OSPeca : identifica
    Peca ||--o{ MovimentoEstoque : movimenta
    Compra ||--|{ ItemCompra : contem
    Compra ||--o{ Recebimento : recebe_entregas
    OSPeca |o--o{ OSPeca : reve_peca
    Recebimento |o--o{ MovimentoEstoque : gera_entradas
    ItemCompra |o--o{ MovimentoEstoque : gera_entrada
    OSPeca |o--o| MovimentoEstoque : gera_saida
```

### Restrições de integridade

| <span style="color:var(--gama-revisao, #ad283c)">Processo</span> | <span style="color:var(--gama-revisao, #ad283c)">Regra de persistência</span> |
|---|---|
| <span style="color:var(--gama-revisao, #ad283c)">Proprietário do veículo</span> | <span style="color:var(--gama-revisao, #ad283c)">Cada intervalo usa início inclusivo e fim exclusivo. Uma restrição de exclusão por veículo evita sobreposição e um índice único parcial limita a um período aberto. Na troca, fechar o anterior e abrir o seguinte na mesma transação.</span> |
| <span style="color:var(--gama-revisao, #ad283c)">Propostas</span> | <span style="color:var(--gama-revisao, #ad283c)">Número único por OS. No máximo uma versão enviada sem resposta. A versão inicial e cada revisão enviada preservam preços e quantidades. Cada versão recebe no máximo uma decisão, com valor apresentado, resposta, autor, canal e horários.</span> |
| <span style="color:var(--gama-revisao, #ad283c)">Substituição de linha</span> | <span style="color:var(--gama-revisao, #ad283c)">A referência substituiId é opcional e do mesmo tipo de linha. A linha referenciada deve pertencer à mesma OS, estar vigente e ainda não ter sido executada. Recusas de revisão sucessivas podem apontar para a mesma linha; somente uma substituição aprovada pode vigorar.</span> |
| <span style="color:var(--gama-revisao, #ad283c)">Eventos e evidências</span> | <span style="color:var(--gama-revisao, #ad283c)">Cada evento identifica a OS, a data e o tipo. No registro manual, usuarioId identifica o usuário interno. Na resposta pelo link, esse campo pode ficar vazio. A versão do orçamento vincula o evento à decisão, que registra a origem LINK, o link utilizado e a identificação informada pelo cliente. Transições guardam estado anterior e novo. Decisões e usos também apontam para a versão ou linha da mesma OS. EvidenciaOS armazena arquivo (bytea) e tipo. Foto e resposta de checklist exigem momento, data e autor.</span> |
| <span style="color:var(--gama-revisao, #ad283c)">Compra e recebimento</span> | <span style="color:var(--gama-revisao, #ad283c)">Chave de NF-e única quando presente. Compra manual dispensa chave. Compra.situacao admite ABERTA, PARCIAL e RECEBIDA. Uma compra admite vários recebimentos. Cada ItemCompra pode gerar uma entrada por recebimento e cada OSPeca no máximo uma saída de uso.</span> |
| <span style="color:var(--gama-revisao, #ad283c)">Movimentação</span> | <span style="color:var(--gama-revisao, #ad283c)">A origem define a referência obrigatória. COMPRA usa itemCompraId; OS usa osPecaId. AJUSTE e SALDO_INICIAL exigem motivo. Confirmar uma saída negativa grava confirmador, instante e saldos anterior/posterior.</span> |
| <span style="color:var(--gama-revisao, #ad283c)">Unicidade e concorrência</span> | <span style="color:var(--gama-revisao, #ad283c)">Placa normalizada, número da OS, código de peça, e-mail e chave de operação são únicos. Bloquear a peça e revalidar o saldo dentro da transação. Prévia vencida exige nova confirmação.</span> |
| <span style="color:var(--gama-revisao, #ad283c)">Tipos e relatórios</span> | <span style="color:var(--gama-revisao, #ad283c)">PostgreSQL usa NUMERIC(12,2) para valores finais em reais, precisão adicional para o custo unitário do XML e NUMERIC(10,3) para quantidades de estoque. Tratar precisão incompatível antes de receber. Datas de eventos têm fuso horário. Relatórios usam valores históricos e não criam movimentos.</span> |

### DER completo em página própria

O modelo integral está no **Anexo A — DER completo**. Os três recortes acima preservam a leitura dos principais fluxos. A fonte Mermaid editável e o PDF vetorial também acompanham os anexos.

### Vínculos da decisão

<span style="color:var(--gama-revisao, #ad283c)">Guardar somente o hash do token. Uma versão admite reemissão com revogação do link anterior e no máximo uma decisão. Na origem LINK, registrar link, nome informado em respondente, CPF, e-mail e versão das condições. O usuário interno da decisão e do evento é opcional para resposta externa e obrigatório para registro manual. A TV consulta OS e veículo.</span>

<span style="color:var(--gama-revisao, #ad283c)">A migration V9 cria o índice `ordem_por_cliente` em `ordem_servico(cliente_atendimento_id, abertura)`. Ele atende às contagens de atendimentos e à última visita mostradas na lista de clientes. As migrations V1 a V8 não foram alteradas.</span>
