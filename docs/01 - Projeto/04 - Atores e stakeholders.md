## 4. Atores e stakeholders

| Papel                    | Interesse / responsabilidade                                       | Acesso direto     |
| ------------------------ | ------------------------------------------------------------------ | ----------------- |
| Administrador da oficina | Gerenciar equipe, cadastros, compras e atendimento                 | Sim               |
| Atendente                | Cadastrar cliente/veículo, abrir OS e registrar decisão do cliente | Sim               |
| Mecânico                 | Diagnosticar, registrar execução e utilização de peças             | Sim               |
| Cliente                  | Consultar a proposta e registrar sua decisão pelo link | Sim, restrito à versão         |
| Fornecedor               | Fornecer peças e informações da compra                             | Não na v1         |


### Matriz de permissões proposta

| Ação | Administrador | Atendente | Mecânico |
|---|---|---|---|
| Gerenciar usuários e perfis | Sim | Não | Não |
| Manter clientes e veículos | Sim | Sim | Consulta necessária ao atendimento |
| Manter fornecedores, peças e serviços | Sim | Sim | Consulta |
| Registrar compra e recebimento | Sim | Sim | Não |
| Consultar saldo | Sim | Sim | Sim |
| Confirmar ajuste manual e saldo inicial | Sim | Não | Não |
| Consultar relatórios de compras recebidas e OS concluídas | Sim | Sim | Não |
| Abrir OS e registrar decisão do cliente | Sim | Sim | Não |
| Registrar diagnóstico, execução e consumo | Sim | Não | Sim |
| <span style="color:var(--gama-revisao, #ad283c)">Registrar fotos e checklist de entrada ou entrega</span> | <span style="color:var(--gama-revisao, #ad283c)">Sim</span> | <span style="color:var(--gama-revisao, #ad283c)">Sim</span> | <span style="color:var(--gama-revisao, #ad283c)">Não</span> |
| <span style="color:var(--gama-revisao, #ad283c)">Registrar fotos e checklist da execução</span> | <span style="color:var(--gama-revisao, #ad283c)">Sim</span> | <span style="color:var(--gama-revisao, #ad283c)">Não</span> | <span style="color:var(--gama-revisao, #ad283c)">Sim</span> |
| <span style="color:var(--gama-revisao, #ad283c)">Importar XML e confirmar sua compra</span> | <span style="color:var(--gama-revisao, #ad283c)">Sim</span> | <span style="color:var(--gama-revisao, #ad283c)">Sim</span> | <span style="color:var(--gama-revisao, #ad283c)">Não</span> |
| Registrar entrega | Sim | Sim | Não |

O administrador gerencia todos os usuários deste sistema de uma oficina. Cada ação continua exigindo autorização pelo perfil. A matriz deve ser validada antes da implementação.

### Registro de levantamento

| Data                            | Participante e função                                                                                       | Perguntas                                                          | Evidências                  | Decisões                                                 |
| ------------------------------- | ----------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------ | --------------------------- | -------------------------------------------------------- |
| <span style="color:var(--gama-revisao, #ad283c)">Conversa e registro: 24/09/2026</span> | <span style="color:var(--gama-revisao, #ad283c)">Gustavo Hofstteter, ex-mecânico por cerca de um ano; participação e identificação autorizadas em 24/09/2026</span> | <span style="color:var(--gama-revisao, #ad283c)">Estoque, compra, recebimento, OS, autorização, relatórios e acesso</span> | <span style="color:var(--gama-revisao, #ad283c)">Respostas vindas do Gustavo</span> | <span style="color:var(--gama-revisao, #ad283c)">Apoio parcial às regras; escolhas registradas em Q08–Q10</span> |

### Acesso externo

<span style="color:var(--gama-revisao, #ad283c)">O cliente responde apenas à proposta vinculada ao link. A TV usa acesso de exibição restrito à consulta da recepção. O atendente conserva a opção de registrar uma resposta recebida por telefone.</span>
