# Divergências e lacunas do caderno revisado

As referências seguem as seções do caderno Obsidian. As páginas correspondem ao PDF completo revisado de 74 páginas.

| Assunto | Trechos a comparar | Leitura para a implementação |
|---|---|---|
| Saldo negativo na execução e no ajuste | A mensagem de `Anexos/Proto_09_os_execucao.png` diz “Saldo insuficiente impede a ação”. A de `Anexos/Proto_06_ajuste.png` diz “Ajustes de saída não podem deixar o saldo negativo”. RF16, RF19, RN14, RN24, RN30, Q12 e o protótipo revisto `Anexos/Entrega/04-estoque.png` permitem saldo negativo com aviso e confirmação. | A revisão registra a decisão da equipe. Na futura etapa de estoque, mostrar os saldos, revalidar a prévia na transação, exigir confirmação e registrar responsável e instante. A Etapa 1 não movimenta estoque. |
| Campos de cliente | RF04 pede um cadastro válido. UC02 (PDF p. 14) fala em campos obrigatórios e cita duplicidade de placa ou código. O DER integral (p. 55) lista nome, CPF e telefone para Cliente; a chave primária é o ID e o CPF não tem marca de unicidade. | A lista de campos obrigatórios, máscara e unicidade de CPF ficam em aberto. A primeira migration representa esses atributos como texto e preserva os valores informados, removendo espaços nas extremidades. A API verifica se recebeu algum dado gravável, se os campos pertencem ao DTO e se têm tipo compatível. Nenhum campo individual foi eleito obrigatório. |
| Consulta pelo mecânico | A matriz da seção 4 (p. 8) dá ao mecânico a “consulta necessária ao atendimento”. A seção 11 (p. 58) restringe nome, telefone, CPF e placa aos perfis de atendimento e limita a consulta do mecânico a dados operacionais. | A Etapa 1 oferece a listagem e a ficha geral ao administrador e ao atendente. A consulta operacional do mecânico terá contexto de OS; os campos mínimos para essa tela dependem do fluxo de diagnóstico e execução. |
| Tela de cadastro de clientes | UC02 referencia `Proto_02_cadastro.png`. A imagem mostra “Peças e produtos” e a própria galeria a identifica como catálogo de peças (PDF p. 42). | RF04 e o DER definem a finalidade e os dados do cadastro. A nova tela reaproveita a navegação e a organização visual das telas internas. Os campos de preço, código da peça e unidade pertencem ao catálogo. |
| Identidade na aprovação por link | UC07 trata do registro pelo atendente. UC12, RN35–RN37 e a seção 9 distinguem a resposta externa do lançamento interno. Nome, CPF e e-mail são declarados por quem acessou a versão. | Os dois canais pertencem ao orçamento versionado. Na futura etapa, preservar origem, versão, resposta, identificação declarada e vínculo com o usuário interno quando aplicável. |

A coleta de campos obrigatórios e a projeção operacional do mecânico podem ser retomadas quando a oficina definir esses detalhes. O documento de origem e seus protótipos permanecem como referência da edição revisada.

## Decisões da oficina em 12/12/2026

- Manter a restrição de custo e preço das peças para MECANICO — aguarda decisão do Gabriel. Hoje esse perfil recebe id, código, descrição e unidade.
- Bloqueio do login após tentativas consecutivas — aguarda decisão do Gabriel.
- Confirmar CPF opcional e repetível no cadastro de clientes — aguarda decisão do Gabriel. Esse é o comportamento atual.

### Pendências operacionais

- Homologar o painel em uma TV física na oficina.
- Publicar a aplicação por HTTPS no domínio de operação.

## Decisões levantadas no redesign de 14/12/2026

- Atendimentos em aberto na lista de clientes — **decidido por Gabriel em 14/12/2026: manter.** Contam todas as OS que não estão entregues nem recusadas, inclusive as concluídas que aguardam retirada, porque o cliente ainda tem algo pendente com a oficina: buscar o veículo e pagar.
- Titular atual × cliente do atendimento — **decidido por Gabriel em 14/12/2026: manter.** A contagem de veículos usa o titular atual; atendimentos e última visita usam o cliente que trouxe o veículo, que é quem responde pelo serviço. Exemplo verificado: após transferir o Volvo da Transportes Kuhn para Neusa Bortolini, o veículo passou a contar para Neusa e a OS #3 continuou contando para a Kuhn.
- A exportação para Excel foi acionada pelo navegador, mas o conteúdo do arquivo baixado não foi aberto nesta verificação; os totais exportados vêm da mesma lista exibida na tela.
