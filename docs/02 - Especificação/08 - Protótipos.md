## 8. Protótipos


<span style="color:var(--gama-revisao, #ad283c)">As telas usam dados fictícios. Na OS #102, João Martins autorizou R$ 381,00. Uma alteração de serviço elevou a proposta para R$ 411,00. Na compra #428, acompanhe a quantidade de filtros desde a importação até o recebimento.</span>


### Navegação da oficina

A interface em uso desde 04/12/2026 reúne as telas internas em cinco menus no topo. Clique no ícone ou no nome do grupo para abrir a lista e selecione a tela desejada. <span style="color:var(--gama-revisao, #ad283c)">Um sublinhado verde abaixo do ícone identifica o grupo da tela atual. Os cinco ícones são desenhos vetoriais de traço fino, que acompanham a cor do menu.</span> Pelo teclado, use **Tab** para percorrer os controles, **Enter** para abrir ou selecionar e **Esc** para fechar a lista.

![[Anexos/Entrega/menu-superior.png|Barra superior da oficina com o menu Cadastros aberto: Clientes, Fornecedores, Peças e produtos e Serviços]]

| Menu | Telas | Quem vê as opções |
|---|---|---|
| Cadastros | Clientes · Fornecedores · Peças e produtos · Serviços | Administrador e atendente veem clientes e os demais cadastros. O mecânico pode consultar fornecedores, peças e produtos e serviços. |
| Operacional | Abertura de OS · Consulta de OS · Fechamento de OS · Orçamentos | Administrador e atendente podem abrir uma OS. Os três perfis acessam consulta, fechamento e orçamentos, com ações conforme o perfil. |
| Estoque | Saldos e movimentos · Compras · Recebimento de mercadorias | Os três perfis consultam saldos e movimentos. Administrador e atendente acessam compras e recebimentos. |
| Relatórios | Compras recebidas · OS concluídas | Administrador e atendente. |
| Suporte | Dados da oficina · Usuários e perfis | Administrador. |

Grupos sem opções para o perfil ficam ocultos. A conta de exibição abre diretamente o painel da recepção. O cliente acessa sua proposta pelo link individual. As imagens a seguir documentam os fluxos da edição anterior dos protótipos.

Na ficha de **Clientes**, a aba **Veículos** reúne os veículos vinculados. Nela, o atendente pode cadastrar e editar placa, modelo e tipo; buscar outro cliente para transferir a titularidade; e excluir um veículo do cadastro. A exclusão preserva o histórico de titulares e ordens de serviço, mas retira o veículo das listas de seleção.

<span style="color:var(--gama-revisao, #ad283c)">A lista de **Clientes** filtra enquanto se digita o nome, sem botão de busca. Cada cliente ocupa uma linha com o telefone e uma segunda linha de contexto: quantidade de veículos, atendimentos em aberto e data da última visita (com o ano, quando não for o ano corrente). A linha inteira abre a ficha, pelo clique ou pela tecla Enter.</span>

### Área de trabalho e janelas

Após o login, a equipe vê o nome **GaMa Garagem** no centro da área de trabalho. Cada opção do menu abre uma janela interna. Arraste a barra de título para mover a janela ou o canto inferior direito para redimensioná-la. Os controles da barra permitem minimizar, maximizar, restaurar e fechar. Uma janela minimizada conserva o formulário e pode ser recuperada pelo botão na parte inferior.

![[Anexos/Entrega/mesa-operacional.png|Área de trabalho logo após o login, com a marca GaMa Garagem ao centro]]

Em **Abertura de OS**, registre a entrada do veículo. **Consulta de OS** abre a ficha do atendimento escolhido. Em **Fechamento de OS**, selecione a ordem para conferir a execução e registrar a conclusão ou entrega. Em **Orçamentos**, selecione a OS para consultar versões, preparar a proposta e acompanhar a decisão.

### Identidade visual · 14/12/2026

<span style="color:var(--gama-revisao, #ad283c)">A revisão de 14/12/2026 substituiu a aparência genérica por uma identidade de oficina, sem alterar menus, janelas ou fluxos. O arquivo de referência visual está no Figma: [GaMa Garagem — Interface da oficina](https://www.figma.com/design/TqEjUZAIy0RevPw71fKOMI).</span>

| Elemento | Padrão |
|---|---|
| Cromo das janelas e cabeçalhos | Grafite `#2b312c`, título em caixa alta |
| Fundo das janelas · mesa | Papel `#fbfbf9` · `#eef1ee` |
| Marca, login e faixa superior | Verde da marca `#20583f`, preservado |
| Ação principal | Âmbar `#a05f12`, em um único botão por tela |
| Texto principal · secundário | `#22261f` · `#5f655b` (contraste mínimo de 4,9:1) |
| Números, placas, códigos e telefones | Fonte monoespaçada, alinhada à direita nas tabelas |
| Cantos e sombras | Cantos de 3 px, sem sombra decorativa |
| Abas | Sublinhado grafite na aba ativa, nunca âmbar |

<span style="color:var(--gama-revisao, #ad283c)">As quantidades aparecem no formato brasileiro, sem casas decimais falsas: 10 e 2,5, nunca 10.000. No recebimento, as colunas **Comprado**, **Já recebido**, **Pendente** e **Chegou agora** separam as quantidades por rótulo e alinhamento; o campo de entrada fica destacado por uma divisória, não por cor. No painel da recepção, a etapa é lida pelo texto, com uma faixa de cor apenas como reforço.</span>

![[Anexos/Entrega/redesign/02-clientes.png|Lista de clientes com busca instantânea e linha de contexto]]
![[Anexos/Entrega/redesign/03-veiculos-do-cliente.png|Aba Veículos da ficha do cliente com histórico de titulares]]
![[Anexos/Entrega/redesign/04-orcamento.png|Orçamento com versão, situação e total no topo]]
![[Anexos/Entrega/redesign/05-ordem-de-servico.png|Ficha da ordem de serviço]]
![[Anexos/Entrega/redesign/06-recebimento-parcial.png|Recebimento parcial com comprado, já recebido, pendente e chegou agora]]
![[Anexos/Entrega/redesign/07-estoque.png|Saldos de estoque com códigos e quantidades em monoespaçado]]
![[Anexos/Entrega/redesign/08-relatorio-compras.png|Relatório de compras recebidas com total do período]]
![[Anexos/Entrega/redesign/09-relatorio-os.png|Relatório de OS concluídas]]
![[Anexos/Entrega/redesign/10-proposta-publica-360.png|Proposta pública em tela de celular de 360 px]]
![[Anexos/Entrega/redesign/11-painel-recepcao-1920.png|Painel da recepção em 1920 por 1080]]
![[Anexos/Entrega/redesign/01-login.png|Tela de login]]

### Abertura de orçamento

Em **Operacional → Orçamentos**, selecione a OS. A primeira seção, **Dados do cliente**, apresenta o titular do atendimento, a placa, o veículo e a queixa, conforme o perfil. Em **Produto**, pesquise pelo nome ou código, selecione a peça e informe quantidade e preço. Em **Serviço**, pesquise pela descrição e informe o valor do serviço.

Cada inclusão ou remoção atualiza o rascunho da OS no banco. Ao trocar de aba ou reabrir a janela, os itens continuam separados por categoria. O botão **Enviar para decisão** encaminha a proposta completa, com produtos e serviços, para aprovação.

<span style="color:var(--gama-revisao, #ad283c)">Uma faixa no topo do orçamento mantém a versão, a situação e o total proposto visíveis enquanto se trabalha nas abas **Produto** e **Serviço**.</span>

### Veículo e proprietários

<span style="color:var(--gama-revisao, #ad283c)">**Histórico de proprietários**  </span>
<span style="color:var(--gama-revisao, #ad283c)">Bianca é a proprietária atual. A OS #102 continua vinculada a João, que era o cliente do atendimento. A troca encerra um período e abre o seguinte.</span>

![[Anexos/Entrega/01-titularidade.png]]

[[Anexos/Entrega/01-titularidade.svg|Fonte visual editável]]


### Importação e recebimento

<span style="color:var(--gama-revisao, #ad283c)">**Conferir XML de compra**  </span>
<span style="color:var(--gama-revisao, #ad283c)">A prévia identifica emitente, destinatário, chave e duas linhas de compra. O atendente associa cada item a uma peça antes de confirmar.</span>

![[Anexos/Entrega/02-xml.png]]

[[Anexos/Entrega/02-xml.svg|Fonte visual editável]]


<span style="color:var(--gama-revisao, #ad283c)">**Recebimento da compra**  </span>
<span style="color:var(--gama-revisao, #ad283c)">A compra já registrada mantém o filtro em −1 un. Somente o recebimento físico das duas unidades leva o saldo a 1 un.</span>

![[Anexos/Entrega/03-recebimento.png]]

[[Anexos/Entrega/03-recebimento.svg|Fonte visual editável]]


<span style="color:var(--gama-revisao, #ad283c)">**Revisar importação de XML**  </span>
<span style="color:var(--gama-revisao, #ad283c)">Cada recusa informa o que precisa ser corrigido. Uma chave já importada identifica a compra existente.</span>

![[Anexos/Entrega/10-xml-validacao.png]]

[[Anexos/Entrega/10-xml-validacao.svg|Fonte visual editável]]


### Saldo negativo

<span style="color:var(--gama-revisao, #ad283c)">**Confirmar saída de estoque**  </span>
<span style="color:var(--gama-revisao, #ad283c)">O administrador pode confirmar uma saída de 2 unidades quando há apenas 1. A tela mostra o saldo previsto de −1 e registra o motivo da confirmação.</span>

![[Anexos/Entrega/04-estoque.png]]

[[Anexos/Entrega/04-estoque.svg|Fonte visual editável]]


### Entrada do veículo

<span style="color:var(--gama-revisao, #ad283c)">**Entrada do veículo**  </span>
<span style="color:var(--gama-revisao, #ad283c)">A recepção vincula quilometragem, queixa, foto e respostas do checklist à abertura da OS.</span>

![[Anexos/Entrega/05-entrada.png]]

[[Anexos/Entrega/05-entrada.svg|Fonte visual editável]]


### Orçamento e decisão

<span style="color:var(--gama-revisao, #ad283c)">**Orçamento da OS #102**  </span>
<span style="color:var(--gama-revisao, #ad283c)">O serviço de R$ 120,00 passa a R$ 150,00 na proposta v2. As peças já utilizadas conservam seus valores. A linha alterada aguarda autorização.</span>

![[Anexos/Entrega/06-orcamento.png]]

[[Anexos/Entrega/06-orcamento.svg|Fonte visual editável]]


<span style="color:var(--gama-revisao, #ad283c)">**Registrar decisão do cliente**  </span>
<span style="color:var(--gama-revisao, #ad283c)">A aprovação complementar, já prevista, aparece com versão, valor e resposta recebida. O atendente registra o meio, a data e o responsável antes da execução.</span>

![[Anexos/Entrega/07-decisao.png]]

[[Anexos/Entrega/07-decisao.svg|Fonte visual editável]]


### Fotos, checklist e entrega

<span style="color:var(--gama-revisao, #ad283c)">**Fotos e checklist da OS**  </span>
<span style="color:var(--gama-revisao, #ad283c)">A mesma OS reúne fotos e checklist da entrada, execução e entrega. As três fotografias são ilustrações geradas para o protótipo; os nomes e horários são exemplos.</span>

![[Anexos/Entrega/08-evidencias.png]]

[[Anexos/Entrega/08-evidencias.svg|Fonte visual editável]]


<span style="color:var(--gama-revisao, #ad283c)">**Histórico e entrega da OS**  </span>
<span style="color:var(--gama-revisao, #ad283c)">A conclusão técnica ocorreu em 24/11 e a entrega em 25/11. A linha do tempo mantém as decisões e o cliente original do atendimento.</span>

![[Anexos/Entrega/09-historico.png]]

[[Anexos/Entrega/09-historico.svg|Fonte visual editável]]


### Telas já existentes

O acesso, os catálogos, a montagem inicial da OS e os relatórios continuam disponíveis para consulta. A galeria acima detalha os fluxos revistos.


**Acesso**

![[Proto_01_login.png]]

**Catálogo de peças**

![[Proto_02_cadastro.png]]

**Catálogo de serviços**

![[Proto_13_servicos.png]]

**Registro manual da compra**

![[Proto_03_compra.png]]

**Inclusão de peças e serviços na OS**

![[Proto_14_os_item.png]]

**Relatório de compras recebidas**

![[Proto_11_relatorio_compras.png]]

**Relatório de OS concluídas**

![[Proto_12_relatorio_os.png]]

### Telas da aprovação e da recepção

<span style="color:var(--gama-revisao, #ad283c)">Na OS, a ação Gerar/copiar link aparece na versão enviada. A página externa mostra oficina, OS, veículo e tabela de peças e serviços com quantidades, preços e total. Para a revisão da OS #102, destacar total aprovado R$ 381,00, acréscimo R$ 30,00 e novo total R$ 411,00. Após a identificação, exibir as condições e os dois botões de decisão. A confirmação mostra versão, resultado e horário.</span>

### Modo TV

<span style="color:var(--gama-revisao, #ad283c)">A TV da recepção mostra o número da OS, o modelo do veículo e a etapa em linguagem simples. A tela é somente leitura e consulta a API a cada 15 segundos. Ao entregar o veículo, retirar a OS do painel. Nome, CPF, e-mail, telefone, placa, valores e links de decisão ficam restritos ao atendimento. Exemplo de linha em letras grandes: OS #102 · Civic · Serviço em execução. CONCLUIDA aparece como Pronto para retirada. Uma decisão complementar pendente pode ser indicada junto da etapa atual.</span>

### Aprovação digital e TV — propostas visuais

**Orçamento inicial**

![[Anexos/Entrega/cliente-v1.png]]

[[Anexos/Entrega/cliente-v1.svg|Arquivo visual editável]]

**Revisão do orçamento**

![[Anexos/Entrega/cliente-v2.png]]

[[Anexos/Entrega/cliente-v2.svg|Arquivo visual editável]]

**Aprovação registrada**

![[Anexos/Entrega/cliente-aceite.png]]

[[Anexos/Entrega/cliente-aceite.svg|Arquivo visual editável]]

**Recusa registrada**

![[Anexos/Entrega/cliente-recusa.png]]

[[Anexos/Entrega/cliente-recusa.svg|Arquivo visual editável]]

**Link vencido**

![[Anexos/Entrega/cliente-vencido.png]]

[[Anexos/Entrega/cliente-vencido.svg|Arquivo visual editável]]

**Enviar orçamento**

![[Anexos/Entrega/oficina-link.png]]

[[Anexos/Entrega/oficina-link.svg|Arquivo visual editável]]

**Resposta do cliente**

![[Anexos/Entrega/oficina-resposta.png]]

[[Anexos/Entrega/oficina-resposta.svg|Arquivo visual editável]]

**Acompanhamento de veículos**

![[Anexos/Entrega/tv.png]]

[[Anexos/Entrega/tv.svg|Arquivo visual editável]]

**Painel sem conexão**

![[Anexos/Entrega/tv-offline.png]]

[[Anexos/Entrega/tv-offline.svg|Arquivo visual editável]]
