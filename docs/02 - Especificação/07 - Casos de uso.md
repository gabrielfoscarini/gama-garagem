## 7. Casos de uso

### UC01 — Acessar o sistema


| Campo           | Especificação                                                              |
| --------------- | -------------------------------------------------------------------------- |
| Ator            | Usuário cadastrado                                                         |
| Pré-condição    | Conta ativa e credencial válida                                            |
| Fluxo principal | Informar credenciais; autenticar; carregar funções permitidas pelo perfil. |
| Alternativas    | Credencial inválida ou conta inativa impede acesso.                        |
| Pós-condição    | Usuário autenticado.                                                       |
| Rastreabilidade | RF02–RF03 / RN02, RN18                                                     |

![[Anexos/Proto_01_login.png]]

### UC02 — Manter cadastros



| Campo | Especificação |
|---|---|
| Ator | Administrador; atendente nos cadastros permitidos |
| Pré-condição | Usuário ativo e permissão |
| Fluxo principal | Escolher cadastro; preencher dados; validar; salvar e consultar. <span style="color:var(--gama-revisao, #ad283c)">Na lista de clientes, filtrar pelo nome enquanto digita e abrir a ficha pela linha do cliente.</span> Ao trocar proprietário, fechar período anterior e registrar novo titular sem alterar as OS passadas. |
| Alternativas e exceções | Recusar campos obrigatórios vazios, placa ou código duplicado na oficina. |
| Pós-condição | Registro disponível na oficina. |
| Rastreabilidade | <span style="color:var(--gama-revisao, #ad283c)">RF01–RF02, RF04–RF08 / RN01–RN04, RN18, RN33</span> |

Na aba Veículos do cliente, consulte titulares e OS ou exclua logicamente o veículo. A exclusão conserva os registros anteriores. Abrange clientes, veículos, fornecedores, peças, serviços, configuração da oficina e usuários. Somente o administrador mantém configuração e usuários. Impedir a desativação ou redução de perfil do último administrador ativo sem substituição.

![[Anexos/Proto_02_cadastro.png]]

![[Anexos/Proto_13_servicos.png]]

![[Anexos/Entrega/01-titularidade.png]]

### UC03 — Registrar compra



| Campo | Especificação |
|---|---|
| Ator | Administrador ou atendente |
| Pré-condição | Fornecedor e peças da oficina |
| Fluxo principal | Selecionar fornecedor; adicionar itens; informar quantidade e custo; confirmar compra aberta. |
| Alternativas e exceções | Recusar compra sem itens ou quantidade não positiva. |
| Pós-condição | Compra aberta, sem entrada de estoque. |
| Rastreabilidade | RF09 / RN05–RN06 |

![[Anexos/Proto_03_compra.png]]

### UC04 — Receber compra



| Campo | Especificação |
|---|---|
| Ator | Administrador ou atendente |
| Pré-condição | Compra aberta ou parcial, com quantidades entregues conferidas |
| Fluxo principal | Abrir compra; conferir itens; confirmar; gravar recebimento e entradas na mesma transação; marcar PARCIAL ou RECEBIDA conforme o saldo pendente. |
| Alternativas e exceções | Repetição não cria entrada; divergência impede confirmação até corrigir compra aberta; erro desfaz toda a operação. |
| Pós-condição | Saldo incrementado pelas quantidades de cada entrega, com origem e responsável. |
| Rastreabilidade | RF10–RF11 / RN07–RN08, RN15, RN21–RN22 |

![[Anexos/Entrega/03-recebimento.png]]

### UC05 — Consultar estoque



| Campo | Especificação |
|---|---|
| Ator | Usuário autorizado |
| Pré-condição | Usuário autenticado |
| Fluxo principal | Pesquisar peça; consultar saldo; abrir histórico; consultar compra/OS de origem ou motivo do ajuste/saldo inicial. |
| Alternativas e exceções | Peça sem movimentos mostra saldo zero; negar operação sem permissão. |
| Pós-condição | Consulta sem movimentação. |
| Rastreabilidade | RF12 / RN01, RN09, RN15 |

![[Anexos/Proto_05_estoque.png]]

### UC06 — Abrir OS e orçar



| Campo | Especificação |
|---|---|
| Ator | Atendente ou administrador; mecânico no diagnóstico |
| Pré-condição | Cliente e veículo da oficina |
| Fluxo principal | Abrir OS com queixa e km em ABERTA; registrar entrada com fotos/checklist; salvar diagnóstico e orçamento versionado; calcular total; enviar para decisão em AGUARDANDO_APROVACAO. |
| Alternativas e exceções | Recusar quantidade inválida; orçamento não reserva nem baixa estoque. |
| Pós-condição | Orçamento aguardando decisão. |
| Rastreabilidade | <span style="color:var(--gama-revisao, #ad283c)">RF13–RF14, RF22 / RN04, RN10, RN16, RN31–RN32</span> |

![[Anexos/Entrega/05-entrada.png]]

![[Anexos/Entrega/06-orcamento.png]]

### UC07 — Registrar decisão




| Campo | Especificação |
|---|---|
| Ator | Atendente ou administrador |
| Pré-condição | OS aguardando aprovação inicial ou OS aprovada/em execução com item adicional pendente |
| Fluxo principal | Registrar decisão recebida, data, meio, valor, versão e responsável; aprovar proposta inicial libera apenas linhas aprovadas. Alteração de valor ou adicional cria revisão/linha pendente e exige nova decisão antes de executar a parte alterada. |
| Alternativas e exceções | Recusa do orçamento inicial encerra a OS como RECUSADA. Recusa de adicional preserva a linha sem execução e não encerra a OS; é vedado modificar linha já aprovada ou utilizada. |
| Pós-condição | Decisão vinculada à proposta registrada. |
| Rastreabilidade | <span style="color:var(--gama-revisao, #ad283c)">RF15 / RN11, RN16, RN20, RN31</span> |

![[Anexos/Entrega/oficina-link.png]]

![[Anexos/Entrega/oficina-resposta.png]]

### UC08 — Usar peças, concluir e consultar a OS



| Campo | Especificação |
|---|---|
| Ator | Mecânico/administrador na execução e conclusão; atendente/administrador na entrega |
| Pré-condição | OS aprovada/em execução; uso exige linha aprovada individualmente ainda não consumida |
| Fluxo de utilização | Selecionar a peça aprovada; exibir saldo previsto; se negativo, pedir confirmação explícita; registrar utilização e saída na mesma transação, sem duplicidade. |
| Fluxo de conclusão | Registrar execução e fotos/checklist da etapa; conferir linhas e decisões; concluir a OS; registrar entrega com fotos/checklist e data próprios; consultar o histórico do veículo. |
| Exceções | Saldo negativo sem confirmação ou falta de aprovação bloqueiam saída; repetição não duplica movimento; falha desfaz a operação; pendências impedem conclusão. |
| Pós-condição | Utilizações registradas com origem; OS concluída e posteriormente entregue, preservando o histórico. |
| Rastreabilidade | <span style="color:var(--gama-revisao, #ad283c)">RF16–RF18, RF22 / RN11–RN15, RN17, RN19, RN21–RN22, RN31–RN32</span> |

<span style="color:var(--gama-revisao, #ad283c)">O agrupamento organiza a documentação; uso de peça, conclusão e entrega continuam sendo ações distintas. Os treze casos cobrem o escopo desta edição.</span>

![[Anexos/Entrega/08-evidencias.png]]

![[Anexos/Entrega/09-historico.png]]

### UC09 — Ajustar estoque e registrar saldo inicial



| Campo | Especificação |
|---|---|
| Ator | Administrador |
| Pré-condição | Usuário ativo autorizado e peça cadastrada; saldo inicial exige ausência de movimentos anteriores. |
| Fluxo | Selecionar peça; consultar saldo; escolher entrada/saída ou saldo inicial; informar quantidade e motivo; revisar saldo previsto; confirmar; sistema revalida saldo e grava movimento com responsável, data e chave única. |
| Exceções | Bloquear quantidade inválida, motivo vazio, falta de permissão, saldo negativo sem confirmação e saldo inicial sobre histórico existente; falha não gera mudança parcial e reenvio não duplica efeito. |
| Pós-condição | Quantidade e histórico atualizados, sem alterar documentos de compra ou OS e seus valores. |
| Rastreabilidade | RF19 / RN09, RN14–RN15, RN18, RN21–RN26, RN30 |

![[Anexos/Proto_06_ajuste.png]]

![[Anexos/Entrega/04-estoque.png]]

### UC10 — Consultar relatórios


| Campo | Especificação |
|---|---|
| Ator | Administrador ou atendente |
| Pré-condição | Usuário ativo autorizado. |
| Fluxo | Selecionar compras recebidas ou OS concluídas; informar período; consultar; sistema filtra pela data correspondente e exibe registros e totais. |
| Alternativas | Compras: itens com custos registrados. OS: subtotais de peças e serviços e valor total, incluindo as já entregues. |
| Exceções | Bloquear período inválido e acesso do mecânico; sem resultados, mostrar lista vazia e total zero. |
| Pós-condição | Consulta apresentada com opção de exportar o resultado para Excel. |
| Rastreabilidade | RF20–RF21 / RN17–RN18, RN27–RN29 |

![[Anexos/Proto_11_relatorio_compras.png]]

![[Anexos/Proto_12_relatorio_os.png]]

### UC11 — Importar XML de compra


O atendente ou administrador envia um arquivo XML da NF-e que já possui; a API verifica estrutura, chave, destinatário e itens, associa os itens às peças (com correção manual quando necessário), mostra prévia para conferência e só então cria uma compra aberta. XML inválido ou chave já importada gera mensagem específica. O recebimento posterior gera a entrada no estoque. A importação utiliza o arquivo fornecido pelo usuário, sem consulta à SEFAZ ou serviço de terceiros.

| <span style="color:var(--gama-revisao, #ad283c)">Ator</span> | <span style="color:var(--gama-revisao, #ad283c)">Pré-condição</span> | <span style="color:var(--gama-revisao, #ad283c)">Resultado</span> | <span style="color:var(--gama-revisao, #ad283c)">Rastreabilidade</span> |
|---|---|---|---|
| <span style="color:var(--gama-revisao, #ad283c)">Atendente ou administrador</span> | <span style="color:var(--gama-revisao, #ad283c)">XML de NF-e de compra disponível e destinatário identificado</span> | <span style="color:var(--gama-revisao, #ad283c)">Compra aberta com chave única. O recebimento posterior movimenta as peças.</span> | <span style="color:var(--gama-revisao, #ad283c)">RF23 · RN05–RN08, RN22, RN34 · CT28</span> |

![[Anexos/Entrega/02-xml.png]]

![[Anexos/Entrega/10-xml-validacao.png]]

### UC12 — Responder ao orçamento pelo link


<span style="color:var(--gama-revisao, #ad283c)">O atendente envia a versão inicial ou complementar, copia o link e o encaminha ao cliente. No celular, o cliente confere a proposta inteira, informa nome, CPF e e-mail e escolhe Aprovar orçamento ou Recusar orçamento. A aprovação exige aceite das condições exibidas. A recusa permite registrar a decisão sem autorizar o serviço. Nome, CPF e e-mail são dados declarados por quem acessou o link; o projeto não prevê verificação automática da identidade civil do respondente. A oficina visualiza a versão, resposta, valor e horário. Link vencido orienta solicitar novo envio. Repetir uma decisão já concluída exibe o resultado registrado.</span>

![[Anexos/Entrega/cliente-v1.png]]

![[Anexos/Entrega/cliente-v2.png]]

![[Anexos/Entrega/cliente-aceite.png]]

![[Anexos/Entrega/cliente-recusa.png]]

![[Anexos/Entrega/cliente-vencido.png]]

### UC13 — Acompanhar o atendimento na recepção


<span style="color:var(--gama-revisao, #ad283c)">A TV da recepção mostra o número da OS, o modelo do veículo e a etapa em linguagem simples. A tela é somente leitura e consulta a API a cada 15 segundos. Ao entregar o veículo, retirar a OS do painel. Nome, CPF, e-mail, telefone, placa, valores e links de decisão ficam restritos ao atendimento. Se a consulta falhar, indicar a última atualização e avisar que os dados podem estar desatualizados.</span>

![[Anexos/Entrega/tv.png]]

![[Anexos/Entrega/tv-offline.png]]

