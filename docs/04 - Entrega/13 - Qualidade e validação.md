## 13. Qualidade e validação

<span style="color:var(--gama-revisao, #ad283c)">Esta edição apresenta a documentação, a modelagem e propostas visuais do ERP. Os critérios CT01–CT34 orientam a validação futura, após a implementação.</span>


### Critérios de aceitação e evidências


| ID | Cenário | Resultado esperado | Evidência prevista para validação futura |
|---|---|---|---|
| CT01 | Mecânico tenta confirmar recebimento de compra | Acesso negado | Revisão da tela; teste de API |
| CT02 | Registrar compra de 10 | Saldo não muda | Capturas do saldo antes e depois do registro |
| CT03 | Receber compra de 10 | Saldo 10 | Histórico de entrada |
| CT04 | Repetir recebimento | Continua 10 | Mensagem e ausência de nova entrada |
| CT05 | Aprovar e utilizar 1 | Saldo 9 | OS e saída vinculadas |
| CT06 | Repetir utilização | Continua 9 | Ausência de duplicidade |
| CT07 | Consumir acima do saldo | Exibir saldo previsto negativo; sem confirmação bloquear, com confirmação baixar e auditar | Aviso, decisão e movimento |
| CT08 | Falhar no meio da baixa | Nenhuma mudança parcial | Teste transacional |
| CT09 | Duas saídas simultâneas da mesma peça em linhas distintas | Movimentos únicos e saldo final correto, mesmo negativo quando confirmado | Teste concorrente |
| CT10 | Tentar executar orçamento recusado | Operação bloqueada | Tela e estado da OS |
| CT11 | Tentar concluir com item aprovado ainda não executado ou adicional sem decisão | Conclusão bloqueada | Tela de pendência |
| CT12 | Saldo inicial de 10 para peça sem movimentos; tentar repetir a confirmação | Uma entrada e saldo 10; nenhum efeito duplicado | Histórico e mensagem |
| CT13 | Saldo 10, ajuste de saída de 1 com motivo | Saldo 9; compras e OS inalteradas | Histórico com motivo, data e usuário |
| CT14 | Ajuste sem motivo ou quantidade não positiva; saída acima do saldo | Dados inválidos bloqueados; negativo exige aviso e confirmação | Validação na tela/API |
| CT15 | Atendente ou mecânico tenta ajustar | Acesso negado | Teste de permissão |
| CT16 | Ajuste de entrada de 2 sobre saldo 9 | Saldo 11 e histórico preservado | Movimento de ajuste |
| CT17 | Duas saídas simultâneas sobre a última unidade, uma por ajuste e outra por OS | Cada operação confirmada é registrada uma vez; saldo negativo corresponde à soma | Teste concorrente |
| CT18 | Compra pendente, recebimento na data inicial/final e ajuste no período | Incluir só compras recebidas dentro do período, inclusive limites | Conferência manual do total |
| CT19 | OS concluída no período, posteriormente entregue, com duas peças e dois serviços | Uma OS no resultado; soma correta sem multiplicar itens | Conferência manual de subtotais |
| CT20 | Período invertido, vazio ou acesso do mecânico ao relatório | Bloquear período inválido/acesso; pesquisa válida sem resultados retorna total zero | Telas e API |
| CT21 | Tentar saldo inicial em peça com histórico ou editar ajuste confirmado | Bloquear; correção exige novo ajuste comum justificado | Histórico e mensagens |
| CT22 | Falha ao confirmar ajuste; tentar novamente com mesma chave | Sem efeito parcial nem duplicação | Teste transacional |
| CT23 | Após aprovar OS, incluir peça adicional, tentar utilizá-la antes da resposta e depois registrar aprovação | Uso bloqueado antes da aprovação; após aprovação, uso permitido e uma saída registrada | Linha da OS, decisão e movimento |
| CT24 | Cliente recusa serviço adicional; concluir OS após executar demais itens aprovados | Serviço recusado permanece no histórico e não compõe total; conclusão permitida se não houver outras pendências | OS e relatório de OS concluídas |
| <span style="color:var(--gama-revisao, #ad283c)">CT25</span> | <span style="color:var(--gama-revisao, #ad283c)">Mudar proprietário após uma OS concluída</span> | <span style="color:var(--gama-revisao, #ad283c)">Histórico de titularidade atualizado; OS anterior continua com cliente original</span> | <span style="color:var(--gama-revisao, #ad283c)">OS e períodos</span> |
| <span style="color:var(--gama-revisao, #ad283c)">CT26</span> | <span style="color:var(--gama-revisao, #ad283c)">Aumentar preço de item aprovado</span> | <span style="color:var(--gama-revisao, #ad283c)">Nova versão pendente; uso do valor alterado bloqueado até nova aprovação; original preservado</span> | <span style="color:var(--gama-revisao, #ad283c)">Versões, decisões, eventos</span> |
| <span style="color:var(--gama-revisao, #ad283c)">CT27</span> | <span style="color:var(--gama-revisao, #ad283c)">Tirar fotos e preencher checklist na entrada, execução e entrega</span> | <span style="color:var(--gama-revisao, #ad283c)">Cada arquivo/resposta conserva momento, data, responsável e OS</span> | <span style="color:var(--gama-revisao, #ad283c)">Anexos e consulta da OS</span> |
| <span style="color:var(--gama-revisao, #ad283c)">CT28</span> | <span style="color:var(--gama-revisao, #ad283c)">Enviar XML válido duas vezes ou XML de outro destinatário</span> | <span style="color:var(--gama-revisao, #ad283c)">Prévia na primeira; duplicidade/identidade recusada; saldo inalterado até recebimento</span> | <span style="color:var(--gama-revisao, #ad283c)">Tela de importação, compra criada e histórico do recebimento</span> |
| <span style="color:var(--gama-revisao, #ad283c)">CT29</span> | <span style="color:var(--gama-revisao, #ad283c)">API recebe operação inválida ou sem autorização</span> | <span style="color:var(--gama-revisao, #ad283c)">HTTP adequado e mensagem legível sem expor dado pessoal</span> | <span style="color:var(--gama-revisao, #ad283c)">Teste futuro da API</span> |

### Critérios adicionais planejados

<span style="color:var(--gama-revisao, #ad283c)">CT30 — Aprovar e recusar propostas iniciais em OS distintas e conferir estados e histórico. CT31 — Aprovar ou recusar adicional durante execução e conferir linhas e total. CT32 — Tentar usar link vencido, substituído ou já respondido e simular respostas simultâneas. CT33 — Conferir identificação e termos, inclusive recusa sem aceite. CT34 — Conferir campos públicos, atualização da TV, perda de conexão e remoção após entrega. Estes cenários descrevem a aceitação prevista.</span>

<span style="color:var(--gama-revisao, #ad283c)">CT35 — Digitar na busca de clientes e abrir uma ficha antes da resposta: a ficha permanece aberta. CT36 — Cliente sem veículo e sem atendimento: a linha mostra "Sem veículo cadastrado", sem separador solto. CT37 — Cada tela mostra no máximo um botão âmbar, e as abas nunca usam âmbar. CT38 — Quantidades de compra e estoque aparecem no formato brasileiro, como 10 e 2,5.</span>
