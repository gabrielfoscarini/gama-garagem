## 6. Regras de negócio

| ID | Regra |
|---|---|
| RN01 | O sistema atende uma única oficina e possui no máximo um registro de configuração. |
| RN02 | Cada usuário possui um perfil com permissões específicas, verificadas no servidor. |
| RN03 | A placa é única dentro da oficina após normalização; transferência de proprietário preserva períodos anteriores. |
| RN04 | A OS pertence a veículo e mantém o cliente do atendimento como referência histórica, independentemente do proprietário atual. |
| RN05 | Compra confirmada contém fornecedor e pelo menos um item com quantidade positiva. |
| RN06 | Registrar compra não altera estoque. |
| RN07 | Recebimento integral confirmado gera entrada para cada item comprado. |
| RN08 | Uma compra ABERTA ou PARCIAL pode receber até a quantidade pendente por item. A compra RECEBIDA e o reenvio com revisão desatualizada bloqueiam nova entrada. |
| RN09 | Saldo corresponde à soma das entradas menos a soma das saídas da peça na oficina. |
| RN10 | Inserir peça no orçamento não dá baixa nem reserva saldo. |
| RN11 | Execução e utilização dependem de aprovação do orçamento inicial e, para linhas adicionadas depois, de aprovação específica antes de cada uso/execução. |
| RN12 | Saída por uso em OS ocorre ao confirmar a utilização da linha; ajustes de saída obedecem às regras próprias. |
| RN13 | Cada linha de peça da OS pode gerar uma única saída na v1. |
| RN14 | Saída pode produzir saldo negativo. Exibir saldo anterior e previsto, exigir confirmação explícita e registrar evento; concorrência não pode perder movimentos nem duplicar saída. |
| RN15 | Movimentação identifica origem COMPRA, OS, AJUSTE ou SALDO_INICIAL, peça, data e usuário; ajuste e saldo inicial exigem motivo. |
| <span style="color:var(--gama-revisao, #ad283c)">RN16</span> | <span style="color:var(--gama-revisao, #ad283c)">Total da proposta soma quantidades × preços das peças e valores dos serviços propostos; após decisão, o total aprovado soma somente linhas aprovadas vigentes, inclusive adicionais aprovados, com valores históricos. Linhas recusadas ficam no histórico sem compor esse total.</span> |
| RN17 | OS concluída mantém histórico e os preços registrados no atendimento. |
| RN18 | Ações exigem usuário ativo e permissão compatível com o perfil. |
| <span style="color:var(--gama-revisao, #ad283c)">RN19</span> | <span style="color:var(--gama-revisao, #ad283c)">A conclusão exige que as peças e os serviços aprovados e vigentes estejam utilizados ou executados e que cada proposta enviada tenha decisão. Uma linha substituída ou recusada permanece no histórico.</span> |
| RN20 | Recusa inicial encerra a OS como RECUSADA. Adicional ou aumento de valor entra como versão/linha pendente na OS ainda aberta; guarda decisão, data, meio, usuário e valores. Aprovação anterior não autoriza a parte alterada. Item aprovado/consumido não pode ser sobrescrito ou excluído. |
| RN21 | Compra recebida, movimentações e itens consumidos não podem ser excluídos ou editados diretamente. |
| RN22 | Recebimento/entradas, utilização/saída e ajustes são operações atômicas e resistentes à repetição da mesma confirmação. |
| RN23 | Somente administrador ativo pode confirmar ajuste manual ou saldo inicial, com autorização verificada no servidor. |
| RN24 | Ajuste exige peça cadastrada, entrada/saída, quantidade maior que zero e motivo não vazio; saída que gere saldo negativo exige aviso e confirmação. |
| RN25 | Saldo inicial é uma entrada para peça ainda sem movimentações, com origem SALDO_INICIAL e motivo “Saldo inicial”. Se já houver histórico, usar ajuste comum com justificativa. |
| RN26 | Ajuste altera apenas quantidade e histórico; não corrige compras, OS, preços ou valores dos relatórios. Movimento confirmado é imutável; correção de ajuste exige novo movimento justificado. |
| RN27 | Relatório de compras seleciona recebimentos entre as datas informadas e totaliza quantidade × custo registrado em cada item; compra pendente e ajuste não entram. |
| <span style="color:var(--gama-revisao, #ad283c)">RN28</span> | <span style="color:var(--gama-revisao, #ad283c)">O relatório usa a data de conclusão e inclui OS concluídas e entregues. Soma uma vez os valores históricos das linhas vigentes e executadas. Revisões substituídas e adicionais recusados ficam fora do total.</span> |
| RN29 | Relatórios exigem administrador ou atendente, datas inicial/final válidas com inicial ≤ final, incluindo ambos os dias. Sem registros: lista vazia e total zero. |
| RN30 | Ajuste usa chave única de operação para impedir duplicidade em reenvio. Saldo é revalidado na confirmação, inclusive sob concorrência; se a prévia mudar, mostrar novo saldo previsto e solicitar confirmação novamente. |
| <span style="color:var(--gama-revisao, #ad283c)">RN31</span> | <span style="color:var(--gama-revisao, #ad283c)">Cada OS registra eventos de criação, envio de proposta, decisões, revisões, uso, conclusão e entrega com data, autor e referência à versão/linha.</span> |
| <span style="color:var(--gama-revisao, #ad283c)">RN32</span> | <span style="color:var(--gama-revisao, #ad283c)">Fotos e checklist pertencem à OS e identificam momento ENTRADA, EXECUCAO ou ENTREGA; anexos não substituem decisão registrada.</span> |
| <span style="color:var(--gama-revisao, #ad283c)">RN33</span> | <span style="color:var(--gama-revisao, #ad283c)">Troca de proprietário encerra a titularidade atual e inicia outra; períodos de um veículo não se sobrepõem. OS anteriores mantêm ClienteAtendimentoId.</span> |
| <span style="color:var(--gama-revisao, #ad283c)">RN34</span> | <span style="color:var(--gama-revisao, #ad283c)">XML de compra enviado pelo usuário apenas preenche uma proposta conferível; chave de acesso duplicada é rejeitada e recebimento confirmado continua sendo o único fato que gera entrada.</span> |

<span style="color:var(--gama-revisao, #ad283c)">Uma revisão pode substituir uma linha aprovada que ainda não foi executada. Enquanto a resposta está pendente, a execução dessa linha fica bloqueada e as demais linhas aprovadas podem prosseguir. Aprovar a revisão torna a nova linha vigente. Recusar mantém o valor anterior disponível para execução nas condições já autorizadas. Um adicional recusado nunca entra no total. Uma linha já executada permanece com o valor registrado no atendimento.</span>

<span style="color:var(--gama-revisao, #ad283c)">A aplicação serializa as revisões enviadas de uma mesma OS. Há no máximo uma proposta aguardando decisão por vez, para que o valor anterior e o total apresentado ao cliente permaneçam inequívocos. Um rascunho é editável até o envio.</span>

### Regras de aprovação digital e exibição

<span style="color:var(--gama-revisao, #ad283c)">RN35 — Cada link pertence a uma versão enviada, tem validade e deixa de admitir decisão após uso, revogação ou substituição. RN36 — A primeira resposta válida prevalece, inclusive se cliente e atendente responderem simultaneamente. Decisão, evento e mudança de estado são gravados juntos. RN37 — Aprovação inicial muda a OS para APROVADA e recusa inicial para RECUSADA. Aprovar um adicional libera somente suas linhas. Recusá-lo preserva as condições anteriores. Durante a execução a OS continua EM_EXECUCAO. RN38 — A API da TV retorna exclusivamente número da OS, modelo e etapa de atendimentos em andamento ou prontos para retirada.</span>

<span style="color:var(--gama-revisao, #ad283c)">A confirmação de saldo negativo registra autorização operacional, data e responsável. A existência física da peça depende de conferência própria.</span>
