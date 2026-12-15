## 5. Requisitos

### Requisitos funcionais


| ID | Requisito | Critério de aceitação |
|---|---|---|
| RF01 | O sistema deve permitir manter os dados da própria oficina. | Existe somente um registro de configuração. |
| RF02 | O sistema deve permitir gerenciar usuários e seus perfis. | Cada usuário possui um perfil e pode ser desativado. |
| RF03 | O sistema deve restringir operações conforme o perfil autenticado. | Mecânico não pode confirmar compras nem gerenciar usuários. |
| RF04 | O sistema deve permitir manter clientes. | Cadastro válido é salvo no sistema. |
| <span style="color:var(--gama-revisao, #ad283c)">RF05</span> | <span style="color:var(--gama-revisao, #ad283c)">O sistema deve permitir manter veículos e registrar troca de proprietário.</span> | <span style="color:var(--gama-revisao, #ad283c)">A exclusão lógica preserva o histórico e libera a placa. Placa duplicada entre veículos ativos é recusada; histórico de titularidade preserva períodos e OS anteriores conservam o cliente do atendimento.</span> |
| RF06 | O sistema deve permitir manter fornecedores. | Fornecedor pode ser consultado ao criar compra. |
| RF07 | O sistema deve permitir cadastrar e manter peças/produtos e seus preços. | Código é único na oficina e valores não são negativos; a peça cadastrada pode ser selecionada em compras e OS. |
| RF08 | O sistema deve permitir cadastrar e manter serviços. | Descrição e valor padrão ficam disponíveis para seleção na OS; serviço não movimenta estoque. |
| RF09 | O sistema deve permitir registrar compras com itens. | Compra com fornecedor, quantidade positiva e itens é registrada sem alterar saldo. |
| RF10 | O sistema deve permitir confirmar recebimentos parciais ou integrais. | A soma recebida respeita a quantidade comprada. |
| RF11 | O sistema deve permitir gerar entradas pelo recebimento. | Cada item recebido gera entrada com origem identificável. |
| RF12 | O sistema deve permitir consultar saldo e histórico. | Compra de 10 e consumo de 1 resultam em saldo 9. |
| RF13 | O sistema deve permitir abrir OS para veículo. | OS recebe número único na oficina, queixa e quilometragem. |
| RF14 | O sistema deve permitir registrar diagnóstico e orçamento. | Total soma peças (quantidade x preço) e serviços. |
| <span style="color:var(--gama-revisao, #ad283c)">RF15</span> | <span style="color:var(--gama-revisao, #ad283c)">O sistema deve registrar decisão sobre orçamento inicial e cada revisão de valor ou adicional na mesma OS.</span> | <span style="color:var(--gama-revisao, #ad283c)">Decisão preserva versão/linha, valor proposto, data, meio, resposta e usuário; parte pendente bloqueia sua execução e a conclusão.</span> |
| RF16 | O sistema deve permitir confirmar uso de peças. | Aprovação e duplicidade são verificadas; saldo negativo exige aviso, confirmação e registro da operação. |
| <span style="color:var(--gama-revisao, #ad283c)">RF17</span> | <span style="color:var(--gama-revisao, #ad283c)">Registrar execução, conclusão e entrega.</span> | <span style="color:var(--gama-revisao, #ad283c)">Concluir quando as linhas aprovadas vigentes estiverem executadas e todas as propostas enviadas tiverem decisão. A entrega tem data própria.</span> |
| RF18 | O sistema deve permitir consultar histórico de OS do veículo. | Na aba Veículos do cliente, OS anteriores continuam consultáveis sem mudança retroativa de valores. |
| RF19 | Permitir ajuste manual de entrada/saída e saldo inicial pelo administrador. | Quantidade positiva, motivo obrigatório, prévia de saldo e histórico; saldo negativo exige aviso e confirmação; reenvio não duplica. |
| RF20 | Consultar e exportar para Excel as compras recebidas por período de recebimento. | Mostrar itens, custos históricos e total, excluindo compras pendentes e ajustes. |
| <span style="color:var(--gama-revisao, #ad283c)">RF21</span> | <span style="color:var(--gama-revisao, #ad283c)">Consultar e exportar para Excel as OS concluídas por período de conclusão.</span> | <span style="color:var(--gama-revisao, #ad283c)">Somar uma vez as peças e serviços vigentes e executados. Incluir OS entregues. Preservar versões substituídas apenas no histórico.</span> |
| <span style="color:var(--gama-revisao, #ad283c)">RF22</span> | <span style="color:var(--gama-revisao, #ad283c)">Registrar fotos e checklist da OS por etapa.</span> | <span style="color:var(--gama-revisao, #ad283c)">Arquivos identificam OS, ENTRADA/EXECUCAO/ENTREGA, data e responsável; checklist guarda itens e respostas por momento.</span> |
| <span style="color:var(--gama-revisao, #ad283c)">RF23</span> | <span style="color:var(--gama-revisao, #ad283c)">Importar o XML local de uma NF-e de compra após conferência.</span> | <span style="color:var(--gama-revisao, #ad283c)">Validar formato, chave de acesso, destinatário e duplicidade; extrair itens, permitir associação às peças, exibir prévia e exigir conferência antes de criar compra aberta; nenhum saldo muda antes do recebimento.</span> |

### Requisitos não funcionais propostos

| ID | Requisito | Como verificar |
|---|---|---|
| RNF01 | Autorizar cada operação pelo usuário e perfil autenticados | Testar operação sem permissão na API |
| RNF02 | Gravar recebimento/entrada, uso/saída e ajustes de forma atômica | Simular falha e verificar rollback na implementação |
| RNF03 | Preservar origem, data e usuário das movimentações | Inspecionar campos e histórico |
| RNF04 | Informar campos inválidos e motivo de bloqueio de forma legível | Revisão das telas com usuário |
| RNF05 | Armazenar credenciais com hash de senha apropriado, sem texto puro | Revisão da implementação de autenticação |
| RNF06 | Permitir manter modelos e documentos em formato editável | Abrir o caderno e os diagramas no Obsidian |
| RNF07 | Proteger dados pessoais e anexos | Verificar HTTPS, perfis, minimização, controle de acesso, cópia de segurança e política de retenção |
| <span style="color:var(--gama-revisao, #ad283c)">RNF08</span> | <span style="color:var(--gama-revisao, #ad283c)">Manter a interface legível e operável pelo teclado: contraste de 4,5:1 no texto e 3:1 nas bordas de campo, foco visível e informação que não dependa só de cor</span> | <span style="color:var(--gama-revisao, #ad283c)">Medir o contraste da paleta e percorrer as telas com Tab e Enter</span> |

### Requisitos acrescentados ao escopo projetado

<span style="color:var(--gama-revisao, #ad283c)">RF24 — Emitir e copiar link individual para proposta enviada. RF25 — Consultar a versão e registrar a decisão do cliente com identificação, valor e data. RF26 — Exibir o andamento dos atendimentos na TV da recepção.</span>

<span style="color:var(--gama-revisao, #ad283c)">RF16 e RF19 permitem saída com saldo negativo após aviso e confirmação do responsável. RF09–RF11 distinguem registro da compra e recebimentos parciais ou integrais.</span>

<span style="color:var(--gama-revisao, #ad283c)">RF27 — Listar clientes com quantidade de veículos ativos, atendimentos em aberto e data da última visita, filtrando enquanto se digita o nome.</span>
