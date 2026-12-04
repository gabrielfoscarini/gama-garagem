## 3. Escopo

### Entrega acadêmica de 27/11/2026

<span style="color:var(--gama-revisao, #ad283c)">Para a entrega de 27/11/2026, o escopo reúne todos os pontos orientados pela professora. As telas, o modelo de dados e a especificação do XML acompanham esta edição. A seção de qualidade identifica a evidência disponível para cada fluxo. A expressão "v1" nas regras descreve o escopo da aplicação, não outra edição deste caderno. </span>

### O que a aplicação terá

| Área | Funcionalidades incluídas |
|---|---|
| Acesso e configuração | Usuário e senha, perfis administrador/atendente/mecânico e identificação da única oficina. |
| Cadastros | Clientes, veículos, fornecedores, peças/produtos, serviços e usuários. Peças terão código, descrição, unidade, custo e preço de venda; serviços terão descrição e valor padrão. Ambos podem ser selecionados ao montar ou complementar uma OS. Apenas peças/produtos possuem saldo e movimentação de estoque. |
| Compras | Lista das compras e situações; cadastro de fornecedor, itens, quantidades e custos; consulta e edição antes do recebimento; importação manual de XML de NF-e de compra com prévia e conferência. |
| Recebimento | Conferência e confirmação integral nos detalhes da própria compra, gerando uma entrada por item. A compra passa de aguardando recebimento para recebida. |
| Estoque | Saldo e histórico por peça, com origem, data e responsável; saldo negativo é permitido e exibido como pendência de reposição. |
| Ajuste manual | Administrador acrescenta ou retira quantidade mediante motivo obrigatório. Tela mostra saldo atual e saldo previsto. Também permite registrar peças já existentes como saldo inicial. |
| OS e orçamento | A OS é o registro persistente do atendimento; o orçamento é a proposta de peças, serviços e valores vinculada à OS. Guarda cliente do atendimento, veículo, km, queixa, diagnóstico, revisões da proposta e decisões. Adicionais ou alteração de valor exigem nova aprovação antes da execução afetada. |
| Execução e encerramento | Uso de peças aprovadas com saída de estoque, registro de serviços executados, conclusão, entrega, fotos e checklist em cada etapa e histórico do veículo. |
| Relatório de compras recebidas | Filtro por período de recebimento; compra, data, fornecedor, peça, quantidade, custo unitário, subtotal e total geral. |
| Relatório de OS concluídas | Filtro por período de conclusão; OS, data, cliente, veículo, subtotal de peças, subtotal de serviços e total. Inclui OS posteriormente entregues. |

### Limites e regras do funcionamento

1. Uma oficina e um único estoque; acesso web pelo navegador. Cliente e fornecedor não terão login.
2. Compra e recebimento são duas etapas da mesma compra. Registrar a compra não altera saldo. Receber confirma todos os itens juntos uma única vez, sem redigitação.
3. Compra recebida não pode ser editada ou excluída. Conferir quantidades e valores antes de confirmar.
4. O orçamento não reserva nem baixa peças. A utilização exige aprovação e confirma a quantidade integral da linha uma única vez.
5. <span style="color:var(--gama-revisao, #ad283c)">A proposta pode ser editada enquanto estiver em rascunho. A versão enviada ao cliente preserva os valores apresentados.</span> Após aprovação, linhas já aprovadas ou utilizadas não podem ter descrição, quantidade nem preço substituídos; peças e serviços descobertos depois são adicionados à mesma OS como pendentes de autorização, com valor próprio. Somente linhas aprovadas podem ser executadas; linhas recusadas permanecem registradas e não entram no valor da OS concluída. Conclusão exige todas as linhas aprovadas vigentes executadas/utilizadas e nenhuma autorização complementar pendente.
6. Ajustes são feitos somente pelo administrador, uma peça por confirmação, com quantidade positiva, motivo e histórico. Se a saída ultrapassar o saldo, permitir saldo negativo mediante aviso e confirmação; registrar a pendência no histórico. Saldo inicial é uma entrada somente para peça ainda sem movimentações.
7. Ajuste altera apenas quantidade: não muda compras recebidas, valores das OS, custos ou preços. Se uma compra foi lançada com 11 unidades e chegaram 10, um ajuste de saída de 1 corrige o saldo, mas a compra e seu relatório continuam com 11 unidades e o valor originalmente registrado. Correção desse documento está fora desta versão.
8. Movimentos confirmados não são apagados nem editados. Um ajuste digitado errado pode ser compensado por outro ajuste, com motivo que identifique o anterior; o saldo pode ficar negativo mediante aviso e confirmação.
9. Relatórios serão consultas em tela com seleção de tipo, data inicial e final inclusivas e totais. Administrador e atendente terão acesso. Mecânico consultará o estoque e suas funções operacionais, sem acesso a esses relatórios.
10. Relatórios representam compras recebidas e valores de OS concluídas. Não indicam pagamentos, recebimentos financeiros ou lucro. Ajustes e saldo inicial não entram nesses totais.

### Ciclo da ordem de serviço proposto

1. **Abrir OS:** cadastrar cliente, veículo e queixa; salvar rascunho, completar diagnóstico e enviar orçamento. Situação: ABERTA até o envio, então AGUARDANDO_APROVACAO. Nenhuma peça é baixada.
<span style="color:var(--gama-revisao, #ad283c)">2. **Registrar decisão inicial:** anotar aprovação recebida (por exemplo, via WhatsApp), data, meio e usuário. Se houver recusa, encerrar como recusada; se aprovada, a OS passa a APROVADA e permite iniciar a execução.</span>
3. **Executar:** registrar serviço realizado e dar baixa apenas nas peças efetivamente usadas, com aviso se o saldo ficar negativo. Se aparecer serviço ou peça nova, incluir uma linha pendente na mesma OS e pedir autorização complementar ao cliente. Registrar a decisão antes de executar a nova linha.
<span style="color:var(--gama-revisao, #ad283c)">4. **Concluir:** quando todos os itens aprovados vigentes estiverem resolvidos e não houver decisão pendente, registrar a conclusão técnica. Após a conclusão, os itens e seus valores ficam bloqueados. O atendente ainda pode registrar a entrega.</span>
5. **Entregar:** registrar a entrega ao cliente com data própria; a comunicação com ele ocorre fora do sistema.

Neste caderno, **“OS aberta”** significa que ainda pode avançar em aprovação e execução; **“OS concluída”** significa que o mecânico terminou o trabalho; **“OS entregue”** registra a etapa posterior de atendimento. Adicionar um item cria uma nova linha e preserva os itens e valores já aprovados. O envio automático de mensagens pelo WhatsApp não está previsto. Fotos e checklist são vinculados à OS com momento ENTRADA, EXECUCAO ou ENTREGA e data/autor; a decisão pode ser registrada pelo cliente no link ou pelo atendente ao receber a resposta por outro canal.

**Catálogos usados na OS:** o usuário seleciona uma peça/produto previamente cadastrado e informa quantidade e preço daquela OS; seleciona também um serviço cadastrado e seu valor naquela OS. O preço e o valor padrão ajudam a preencher a proposta, mas o valor registrado na linha da OS fica preservado no histórico mesmo que o cadastro seja alterado depois. O serviço não tem saldo; a peça entra no estoque pelo recebimento ou pelo saldo inicial/ajuste e sai quando utilizada.

### O que a aplicação não contemplará nesta versão

- <span style="color:var(--gama-revisao, #ad283c)">Emissão de NF-e ou NFS-e, apuração de impostos e consulta à SEFAZ. A leitura de uma NF-e de compra enviada em XML faz parte da entrega.</span>
- Contas a pagar/receber, caixa, cobrança, parcelas, registro de pagamentos e integração bancária.
- Apuração de lucro, valorização contábil do estoque, gráficos e relatórios avançados.
- Venda avulsa de peças fora de OS.
- Recebimento parcial, cancelamento/estorno de recebimento e correção de quantidades ou valores de compras já recebidas.
- Fluxos de devolução ao fornecedor ou de devolução de peça da OS. Ajuste de quantidade não modifica esses documentos nem registra reembolso.
- Reserva de peças, múltiplos depósitos, transferências e várias oficinas.
- Sobrescrever ou excluir itens já aprovados/utilizados, executar adicionais sem aprovação, reabrir ou estornar OS concluída. Itens adicionais são registrados em linhas novas na mesma OS antes da conclusão.
- Agendamento, aplicativo móvel instalado, operação sem internet, busca automática de XML na SEFAZ e integrações com terceiros. Esta etapa inclui a documentação e o protótipo do fluxo de leitura do XML enviado pelo usuário. A importação funcional está planejada para a implementação do sistema.


### Revisão de orçamento e histórico de proprietários

<span style="color:var(--gama-revisao, #ad283c)">O cliente atual do veículo pode mudar sem alterar o cliente registrado nas OS antigas. Cada troca cria um período de titularidade com início, fim e usuário responsável; a OS conserva o cliente do atendimento e o veículo como referências históricas. Revisão de preço, quantidade ou escopo cria uma nova versão da proposta ou uma linha adicional, com valor anterior e novo preservados. A parte alterada fica PENDENTE, sem execução até a decisão do cliente; linhas já aprovadas/executadas não são sobrescritas.</span>

<span style="color:var(--gama-revisao, #ad283c)">Fotos da chegada, execução e entrega e checklist de entrada, execução e entrega ficam vinculados à OS e ao momento correspondente. O cliente acessa a proposta pelo link individual, sem criar conta.</span>

### Estados e transições da OS

| <span style="color:var(--gama-revisao, #ad283c)">Estado atual</span> | <span style="color:var(--gama-revisao, #ad283c)">Ação e condição</span> | <span style="color:var(--gama-revisao, #ad283c)">Próximo estado</span> |
|---|---|---|
| <span style="color:var(--gama-revisao, #ad283c)">ABERTA</span> | <span style="color:var(--gama-revisao, #ad283c)">Salvar rascunho, diagnóstico, fotos e checklist de entrada</span> | <span style="color:var(--gama-revisao, #ad283c)">ABERTA</span> |
| <span style="color:var(--gama-revisao, #ad283c)">ABERTA</span> | <span style="color:var(--gama-revisao, #ad283c)">Enviar versão inicial do orçamento ao cliente</span> | <span style="color:var(--gama-revisao, #ad283c)">AGUARDANDO_APROVACAO</span> |
| <span style="color:var(--gama-revisao, #ad283c)">AGUARDANDO_APROVACAO</span> | <span style="color:var(--gama-revisao, #ad283c)">Registrar aprovação da versão inicial</span> | <span style="color:var(--gama-revisao, #ad283c)">APROVADA</span> |
| <span style="color:var(--gama-revisao, #ad283c)">AGUARDANDO_APROVACAO</span> | <span style="color:var(--gama-revisao, #ad283c)">Registrar recusa da versão inicial</span> | <span style="color:var(--gama-revisao, #ad283c)">RECUSADA (terminal)</span> |
| <span style="color:var(--gama-revisao, #ad283c)">APROVADA</span> | <span style="color:var(--gama-revisao, #ad283c)">Iniciar primeiro item autorizado</span> | <span style="color:var(--gama-revisao, #ad283c)">EM_EXECUCAO</span> |
| <span style="color:var(--gama-revisao, #ad283c)">APROVADA ou EM_EXECUCAO</span> | <span style="color:var(--gama-revisao, #ad283c)">Acrescentar item ou revisar valor</span> | <span style="color:var(--gama-revisao, #ad283c)">mesmo estado; item/versão PENDENTE</span> |
| <span style="color:var(--gama-revisao, #ad283c)">APROVADA ou EM_EXECUCAO</span> | <span style="color:var(--gama-revisao, #ad283c)">Aprovar/recusar adicional</span> | <span style="color:var(--gama-revisao, #ad283c)">mesmo estado; decisão registrada</span> |
| <span style="color:var(--gama-revisao, #ad283c)">EM_EXECUCAO</span> | <span style="color:var(--gama-revisao, #ad283c)">Todas as linhas aprovadas vigentes resolvidas, sem pendências</span> | <span style="color:var(--gama-revisao, #ad283c)">CONCLUIDA</span> |
| <span style="color:var(--gama-revisao, #ad283c)">CONCLUIDA</span> | <span style="color:var(--gama-revisao, #ad283c)">Registrar entrega e evidências</span> | <span style="color:var(--gama-revisao, #ad283c)">ENTREGUE (terminal)</span> |

<span style="color:var(--gama-revisao, #ad283c)">RECUSADA e ENTREGUE são terminais na v1; CONCLUIDA só permite entrega e consulta. O estado da OS não substitui o estado de cada versão/linha. Cada transição gera EventoOS com situação anterior/nova, data e identificação do responsável conforme a origem da decisão (usuário interno no registro manual ou respondente na decisão vinculada à versão pelo link).</span>

<span style="color:var(--gama-revisao, #ad283c)">**Fluxo de importação de XML documentado e prototipado.** No fluxo proposto, o atendente ou administrador envia o arquivo de NF-e de compra que já possui. O sistema valida formato, chave, destinatário e duplicidade, mostra prévia dos itens, permite associar cada item à peça cadastrada e cria a compra aberta após confirmação humana. O saldo permanece igual até o recebimento.</span>

Ver os valores de duas versões da mesma OS · Ver os vínculos no DER

### Aprovação digital e acompanhamento na recepção

<span style="color:var(--gama-revisao, #ad283c)">O atendente envia a versão inicial ou complementar, copia o link e o encaminha ao cliente. No celular, o cliente confere a proposta inteira, informa nome, CPF e e-mail e escolhe Aprovar orçamento ou Recusar orçamento. A aprovação exige aceite das condições exibidas. A recusa permite registrar a decisão sem autorizar o serviço. A TV da recepção mostra o número da OS, o modelo do veículo e a etapa em linguagem simples. A tela é somente leitura e consulta a API a cada 15 segundos. Ao entregar o veículo, retirar a OS do painel. Nome, CPF, e-mail, telefone, placa, valores e links de decisão ficam restritos ao atendimento.</span>
