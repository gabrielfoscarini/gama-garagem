## 19. Glossário e mensagens

#### Glossário

| Termo | Definição no projeto |
|---|---|
| OS | Registro do atendimento com veículo, cliente histórico, estados, execução e entrega. |
| Orçamento | Proposta versionada de peças, serviços e valores vinculada à OS. |
| Compra | Registro da aquisição de peças, sem alteração imediata do saldo. |
| Recebimento | Confirmação das quantidades entregues que gera entradas por item. |
| Movimento | Entrada ou saída de peça com origem, data e responsável. |
| Baixa | Saída lançada ao confirmar a utilização da peça em uma OS aprovada; pode gerar saldo negativo confirmado. |
| Ajuste | Movimento manual justificado que corrige quantidade sem alterar compras ou OS. |
| Saldo inicial | Entrada das peças existentes no início do uso, antes de qualquer outra movimentação da peça. |
| Relatório por período | Consulta das compras recebidas ou OS concluídas pelas respectivas datas, sem representar fluxo financeiro. |
| Wireframe | Desenho estático de tela para avaliação da ideia. |

#### Mensagens do sistema

| ID | Situação | Texto sugerido |
|---|---|---|
| MSG-01 | Compra registrada | Compra salva. O estoque será atualizado no recebimento. |
| MSG-02 | Recebimento repetido | Esta compra já foi recebida. |
| MSG-03 | Saldo previsto negativo | Esta saída deixará o saldo da peça em {saldoPrevisto}. Confirma a utilização mesmo assim? |
| MSG-04 | Uso repetido | Esta linha da OS já possui saída confirmada. |
| MSG-05 | Sem autorização | Seu perfil não permite executar esta ação. |
| MSG-06 | Falha transacional | Não foi possível concluir. Nenhuma movimentação foi registrada. |
| MSG-07 | Ajuste sem motivo | Informe o motivo do ajuste. |
| MSG-08 | Ajuste confirmado | Ajuste registrado. Consulte o saldo e o histórico atualizados. |
| MSG-09 | Período inválido | Informe datas válidas; a data inicial deve ser anterior ou igual à final. |
| MSG-10 | Pesquisa vazia | Nenhum registro encontrado no período. Total: R$ 0,00. |
| MSG-11 | Valor alterado | O valor desta proposta mudou para R$ {valor}. Aguarde nova aprovação do cliente antes de executar a parte alterada. |
| MSG-12 | XML duplicado | Este XML já foi importado. Confira a compra existente. |
| MSG-13 | XML inválido | Não foi possível ler a NF-e. Confira o arquivo XML e tente novamente. |
| MSG-14 | Saldo mudou | O saldo foi atualizado por outra operação. Revise o novo saldo previsto e confirme novamente. |

Textos propostos; validar linguagem com usuário da oficina.

| <span style="color:var(--gama-revisao, #ad283c)">ID</span> | <span style="color:var(--gama-revisao, #ad283c)">Situação</span> | <span style="color:var(--gama-revisao, #ad283c)">Mensagem</span> |
|---|---|---|
| <span style="color:var(--gama-revisao, #ad283c)">MSG-15</span> | <span style="color:var(--gama-revisao, #ad283c)">Destinatário incompatível</span> | <span style="color:var(--gama-revisao, #ad283c)">O CNPJ da nota difere do CNPJ da oficina. Confira o arquivo selecionado.</span> |
| <span style="color:var(--gama-revisao, #ad283c)">MSG-16</span> | <span style="color:var(--gama-revisao, #ad283c)">Item sem peça</span> | <span style="color:var(--gama-revisao, #ad283c)">Associe cada item do XML a uma peça antes de confirmar a compra.</span> |
| <span style="color:var(--gama-revisao, #ad283c)">MSG-17</span> | <span style="color:var(--gama-revisao, #ad283c)">Revisão recusada</span> | <span style="color:var(--gama-revisao, #ad283c)">A revisão foi recusada. O valor anterior continua registrado; o adicional recusado fica fora do total.</span> |
| <span style="color:var(--gama-revisao, #ad283c)">MSG-18</span> | <span style="color:var(--gama-revisao, #ad283c)">Número ou série divergente</span> | <span style="color:var(--gama-revisao, #ad283c)">O número ou a série da NF-e diverge da chave de acesso.</span> |
| <span style="color:var(--gama-revisao, #ad283c)">MSG-19</span> | <span style="color:var(--gama-revisao, #ad283c)">Quantidade incompatível com o estoque</span> | <span style="color:var(--gama-revisao, #ad283c)">A quantidade deve caber no estoque com até três casas decimais.</span> |
