## 11. Arquitetura


<span style="color:var(--gama-revisao, #ad283c)">Escolhemos Angular com TypeScript para a interface, Java com Spring Boot para a API e PostgreSQL para o banco de dados. Já estudamos as três tecnologias em aula. Essa experiência nos permite aplicar componentes e formulários na tela de orçamento, regras de negócio no recebimento e transações no estoque.</span>

Aplicação única dividida em acesso, cadastros, compras, estoque (incluindo ajustes), OS e consultas de relatórios. Na arquitetura proposta, o domínio reúne as regras de compras, estoque e OS. Os serviços de aplicação coordenam a autorização e as transações. Os repositórios leem e gravam os dados no PostgreSQL.

```mermaid
flowchart TD
    U["Administrador, atendente e mecânico"] --> T["Angular e TypeScript"]
    T --> A["API Java com Spring Boot e autorização por perfil"]
    A --> S["Serviços de aplicação"]
    S --> D["Domínio: compras, estoque e OS"]
    S --> R["Repositórios"]
    R --> B["PostgreSQL"]
```


| Escolha técnica | Justificativa da equipe |
|---|---|
| Aplicação web responsiva | Acesso pelo navegador em computador ou celular. |
| <span style="color:var(--gama-revisao, #ad283c)">Angular com TypeScript</span> | <span style="color:var(--gama-revisao, #ad283c)">Componentes e formulários estudados em aula permitem reutilizar os campos de peças, serviços e aprovações.</span> |
| <span style="color:var(--gama-revisao, #ad283c)">Java com Spring Boot</span> | <span style="color:var(--gama-revisao, #ad283c)">Controllers recebem as requisições. Serviços aplicam regras de aprovação e recebimento. Repositórios fazem a persistência.</span> |
| <span style="color:var(--gama-revisao, #ad283c)">PostgreSQL</span> | <span style="color:var(--gama-revisao, #ad283c)">As tabelas relacionam veículos, clientes e OS. Transações e chaves únicas permitem registrar cada entrega com suas entradas uma única vez.</span> |


[[Anexos/Arquitetura_proposta.png|Ampliar o desenho da arquitetura]]

### API da oficina

<span style="color:var(--gama-revisao, #ad283c)">No planejamento anterior, a equipe considerou React e SQL Server. Para esta entrega, a arquitetura adotada usa Angular, Spring Boot e PostgreSQL. A interface chama a API própria em /api/v1. A leitura local do XML dispensa serviço fiscal pago e consulta à SEFAZ.</span>

| <span style="color:var(--gama-revisao, #ad283c)">Operação</span> | <span style="color:var(--gama-revisao, #ad283c)">Rota relativa a /api/v1</span> | <span style="color:var(--gama-revisao, #ad283c)">Resposta</span> |
|---|---|---|
| <span style="color:var(--gama-revisao, #ad283c)">Ler o XML local</span> | <span style="color:var(--gama-revisao, #ad283c)">POST /compras/importacoes-xml</span> | <span style="color:var(--gama-revisao, #ad283c)">200 com identificador de prévia, cabeçalho e itens. O cliente envia os bytes do arquivo.</span> |
| <span style="color:var(--gama-revisao, #ad283c)">Confirmar associações</span> | <span style="color:var(--gama-revisao, #ad283c)">POST /compras/importacoes-xml/confirmar</span> | <span style="color:var(--gama-revisao, #ad283c)">201 com a compra aguardando recebimento. Conferir destinatário, chave, vínculos e unidades novamente.</span> |
| <span style="color:var(--gama-revisao, #ad283c)">Receber a compra</span> | <span style="color:var(--gama-revisao, #ad283c)">POST /compras/{id}/recebimento</span> | <span style="color:var(--gama-revisao, #ad283c)">200 sem corpo. Consulte a compra para ver PARCIAL ou RECEBIDA. Repetir a revisão já confirmada retorna 409.</span> |
| <span style="color:var(--gama-revisao, #ad283c)">Registrar titularidade</span> | <span style="color:var(--gama-revisao, #ad283c)">POST /veiculos/{id}/titularidades</span> | <span style="color:var(--gama-revisao, #ad283c)">201 com o novo período e o encerramento do anterior.</span> |
| <span style="color:var(--gama-revisao, #ad283c)">Enviar proposta ou registrar resposta</span> | <span style="color:var(--gama-revisao, #ad283c)">POST /os/{id}/propostas e POST /os/{id}/propostas/{versao}/decisao</span> | <span style="color:var(--gama-revisao, #ad283c)">201 com a versão ou decisão. A resposta do cliente fica ligada ao valor apresentado.</span> |
| <span style="color:var(--gama-revisao, #ad283c)">Registrar evidências</span> | <span style="color:var(--gama-revisao, #ad283c)">POST /os/{id}/fotos e POST /os/{id}/checklists</span> | <span style="color:var(--gama-revisao, #ad283c)">201 com OS, etapa, autor e horário. O servidor controla também a consulta dos anexos.</span> |
| <span style="color:var(--gama-revisao, #ad283c)">Consultar histórico</span> | <span style="color:var(--gama-revisao, #ad283c)">GET /os/{id}/eventos</span> | <span style="color:var(--gama-revisao, #ad283c)">200 com eventos em ordem cronológica.</span> |
| <span style="color:var(--gama-revisao, #ad283c)">Confirmar uso de peça</span> | <span style="color:var(--gama-revisao, #ad283c)">POST /os/{id}/pecas/{linha}/utilizacao</span> | <span style="color:var(--gama-revisao, #ad283c)">Registrar uma saída aprovada uma única vez. Revalidar saldo e confirmação na transação.</span> |

<span style="color:var(--gama-revisao, #ad283c)">Arquivo ilegível ou dados incompatíveis retornam 422 com motivo. Duplicidade ou conflito de estado retornam 409. A aplicação autenticada distingue sessão ausente (401) de operação vedada ao perfil (403). O limite previsto para o XML é 2 MB (413). A confirmação física ocorre após conferir as quantidades.</span>

### Implantação e dados pessoais

<span style="color:var(--gama-revisao, #ad283c)">A implantação especificada publica o Angular compilado por HTTPS. O proxy encaminha /api para o Spring Boot. Só a API acessa o PostgreSQL, com usuário restrito e segredos no ambiente. Aplicar migrações em homologação, verificar login, recebimento e uso por OS, e testar restauração de uma cópia antes de promover o ambiente. </span>

| <span style="color:var(--gama-revisao, #ad283c)">Dados tratados</span> | <span style="color:var(--gama-revisao, #ad283c)">Finalidade</span> | <span style="color:var(--gama-revisao, #ad283c)">Acesso e cuidados</span> |
|---|---|---|
| <span style="color:var(--gama-revisao, #ad283c)">Nome, telefone, CPF e placa</span> | <span style="color:var(--gama-revisao, #ad283c)">Identificar cliente/veículo e contatar sobre a OS</span> | <span style="color:var(--gama-revisao, #ad283c)">Restringir aos perfis do atendimento. O mecânico consulta apenas os dados operacionais necessários.</span> |
| <span style="color:var(--gama-revisao, #ad283c)">Fotos, checklist e aprovações</span> | <span style="color:var(--gama-revisao, #ad283c)">Documentar condição do veículo, serviço realizado e autorização</span> | <span style="color:var(--gama-revisao, #ad283c)">Anexos privados, acesso pela OS, validação de tipo/tamanho e auditoria. Evitar rostos e documentos pessoais nas fotos.</span> |
| <span style="color:var(--gama-revisao, #ad283c)">Credenciais e trilhas</span> | <span style="color:var(--gama-revisao, #ad283c)">Autenticar usuários e identificar ações</span> | <span style="color:var(--gama-revisao, #ad283c)">Hash de senha, permissões no servidor e logs sem senha, CPF completo ou conteúdo bruto do XML.</span> |
| <span style="color:var(--gama-revisao, #ad283c)">XML e cópias de segurança</span> | <span style="color:var(--gama-revisao, #ad283c)">Conferir a compra e recuperar dados</span> | <span style="color:var(--gama-revisao, #ad283c)">Guardar os dados necessários da compra. Restringir acesso às cópias; definir com a oficina prazos de retenção e descarte antes de operar com dados reais.</span> |

### Importação de XML

A aplicação oferece prévia, associação de peças, confirmação da compra e recebimentos parciais ou integrais. A seção 8 apresenta as telas e CT28 especifica o resultado esperado.

### Rotas para aprovação e painel

<span style="color:var(--gama-revisao, #ad283c)">O mesmo domínio serve Angular e API Spring Boot. POST /api/v1/os/{id}/propostas/{versao}/links exige perfil interno e gera token aleatório. A rota Angular /orcamento/:token consulta GET /api/v1/publico/orcamentos/{token}. POST no mesmo caminho acrescido de /decisao registra a identificação declarada e valida concordância para aprovação, validade do link e versão vigente, usando os valores armazenados. Vínculo expirado retorna 410 e decisão conflitante retorna 409. GET /api/v1/recepcao/painel usa acesso restrito de exibição. Usar HTTPS e ocultar tokens e dados pessoais nos logs. O envio manual pelo botão Copiar link dispensa integração com WhatsApp.</span>

### Interface e lista de clientes · 14/12/2026

<span style="color:var(--gama-revisao, #ad283c)">`GET /api/v1/clientes` devolve, além de nome, telefone e identificador, a quantidade de veículos com titularidade em aberto, a quantidade de OS fora de entregue ou recusada e a data da OS mais recente, em uma consulta por página. A rota continua restrita a administrador e atendente. Na interface, uma camada de variáveis CSS concentra cores, fontes e cantos, e os ícones do menu são SVG desenhados no próprio código.</span>
