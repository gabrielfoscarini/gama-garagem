# Somente as mudanças

### Redesign da interface · 14/12/2026

- Identidade visual — grafite, papel e âmbar sobre o verde da marca; ícones vetoriais; cantos retos; números em monoespaçado. [[08 - Protótipos#Identidade visual · 14/12/2026|Ver padrões e telas]].
- Clientes — busca enquanto se digita; cada linha mostra veículos, atendimentos em aberto e última visita; a linha abre a ficha.
- API — `GET /api/v1/clientes` devolve `veiculos`, `ordensAbertas` e `ultimaVisita`. A V9 cria o índice `ordem_por_cliente` para essas contagens.
- Orçamento — versão, situação e total ficam fixos no topo; um único botão âmbar por tela.
- Recebimento — colunas Comprado, Já recebido, Pendente e Chegou agora; quantidades no formato brasileiro.
- Painel da recepção — etapa identificada por texto, com faixa de cor como reforço; título maior para leitura a distância.
- Acessibilidade — contraste de texto e bordas revisado, foco visível nas áreas escuras, rótulos sem identificadores repetidos.
- Testes — 30 testes de backend e 33 casos de frontend.

### Revisão de 12/12/2026

- Histórico do veículo — na ficha do cliente, o botão Histórico mostra titulares, períodos, responsável e OS.
- Placas — a V8 permite reutilizar a placa após exclusão e recusa duplicidade entre veículos ativos.
- Usuários — a API verifica o perfil antes do bloqueio que protege o último administrador.
- Orçamentos — o link vale até 720 horas e a decisão manual admite tolerância de cinco minutos no futuro.
- Catálogo — o mecânico consulta identificação, descrição e unidade das peças. A decisão sobre valores está em revisão pela oficina.
- Login — o bloqueio temporário por e-mail segue pendente de decisão.
- Testes — novos cenários cobrem cadastros, recebimentos, rascunhos, histórico e decisões públicas.
- Modelos — o DER representa entregas parciais, veículo ativo e conteúdo das fotos.
- Verificação — as contagens e a matriz de testes acompanham a execução de 12/12/2026.

### Veículos na ficha do cliente · 11/12/2026

Em **Cadastros → Clientes**, abra a ficha e selecione a aba **Veículos**. Nela é possível cadastrar, editar, transferir para outro cliente e excluir um veículo do cadastro. A transferência mantém o histórico de titularidade. A exclusão retira o veículo das listas de seleção e preserva o histórico de atendimentos e ordens de serviço. [[08 - Protótipos#Navegação da oficina|Ver navegação]].

### Orçamento por abas · 05/12/2026

A abertura começa em Dados do cliente. Produto e Serviço têm pesquisa e listas separadas. Cada inclusão atualiza o rascunho automaticamente. [[08 - Protótipos#Abertura de orçamento|Ver o fluxo]].

### Recebimentos, relatórios e veículos do cliente · 04/12/2026

Em **Estoque → Recebimento de mercadorias**, selecione uma compra pendente e informe a quantidade entregue de cada item. Cada confirmação registra a entrada efetiva e sua data. A compra passa a **Parcial** quando ainda falta mercadoria e a **Recebida** quando a entrega está completa. Esta evolução amplia o recebimento integral previsto na primeira edição. O relatório de compras considera cada entrega dentro do período consultado.

Os dois relatórios oferecem **Exportar para Excel** após a consulta. A ficha do cliente permite cadastrar um veículo já vinculado ao titular.

No orçamento, **Adicionar item ao orçamento** acrescenta uma peça ou serviço. Selecionar **Substituir** propõe a troca de uma linha aprovada e ainda não executada. A nova versão precisa de aprovação para efetivar a troca.

### Menus da oficina · 04/12/2026

A navegação lateral deu lugar aos menus superiores **Cadastros**, **Operacional**, **Estoque**, **Relatórios** e **Suporte**. A seção [[08 - Protótipos#Navegação da oficina|Navegação da oficina]] mostra a interface implementada, os atalhos de teclado e as opções disponíveis para cada perfil.

### Área de trabalho e orçamentos · 04/12/2026

O login abre a área de trabalho com a marca ao centro. As telas abrem em janelas internas, e o menu Operacional reúne abertura, consulta, fechamento e orçamentos por OS. [[08 - Protótipos#Área de trabalho e janelas|Ver a área de trabalho]].

### Entrega e apresentação

<span style="color:#ad283c">A edição única registra a entrega em 27/11/2026 e a apresentação em 01/12/2026.</span>  


### OS e orçamento

<span style="color:#ad283c">A OS registra o atendimento. O orçamento preserva cada proposta. O histórico distingue transições da OS e decisões sobre alterações de valor.</span>  


### Titularidade do veículo

<span style="color:#ad283c">Cada proprietário tem um período de vínculo. A OS conserva o cliente do atendimento original.</span>  


### Compra, XML e estoque

<span style="color:#ad283c">A prévia do XML e a compra aberta preservam o saldo. O recebimento integral gera uma entrada por item, uma única vez. A saída com saldo negativo exige aviso e confirmação identificada.</span>  


### Arquitetura

<span style="color:#ad283c">Angular, Spring Boot e PostgreSQL foram escolhidos por integrarem as disciplinas cursadas. A importação planejada lê o XML fornecido pelo usuário, sem consulta à SEFAZ.</span>  


### Fotos e checklist

<span style="color:#ad283c">Os protótipos vinculam os registros à OS, ao momento do atendimento, à data e ao responsável.</span>  


### Aprovação por link

<span style="color:#ad283c">Os protótipos mostram o envio, o orçamento inicial e sua revisão, a identificação do cliente, a aprovação ou recusa, o link vencido e o retorno à oficina. O DER registra a versão, a origem e o respondente.</span>  


### TV da recepção

<span style="color:#ad283c">As duas propostas visuais mostram o painel em operação e sem conexão. O acesso de exibição é restrito. A consulta do painel exibe apenas o número da OS, o modelo do veículo e a etapa do serviço.</span>  


### Clareza da aprovação e modelo completo

A identificação informada no link fica registrada sem comprovação automática da identidade civil. O DER integral consta no Anexo A, em página própria; a seção 9 mantém os três recortes.

### Validação prevista

<span style="color:#ad283c">Os 34 critérios de aceitação incluem a aprovação externa, a privacidade do painel e a perda de conexão.</span>
