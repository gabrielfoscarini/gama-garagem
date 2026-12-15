# Validação do GaMa Garagem

Em 12 de dezembro de 2026, os testes percorreram os 34 critérios da seção 13 do caderno revisado. Os cenários do backend usam HTTP, sessões com CSRF e PostgreSQL 18 com as migrations V1 a V8 em esquemas temporários. Os testes Angular usam API simulada. A matriz identifica as verificações que podem ser repetidas no repositório.

| Critério | Resultado observado | Teste |
|---|---|---|
| CT01 | O mecânico recebeu 403 ao consultar a compra e ao tentar confirmar o recebimento. | `recebimentoUsoERastreio` |
| CT02 | Registrar uma compra de 10 para uma peça nova deixou o histórico vazio. | `recebimentoUsoERastreio` |
| CT03 | O recebimento gerou uma entrada com saldo 10 e o ID da compra. | `recebimentoUsoERastreio` |
| CT04 | A repetição retornou 409. O histórico manteve uma entrada e saldo 10. | `recebimentoUsoERastreio` |
| CT05 | O uso de uma unidade aprovada gerou saldo 9 e referenciou a OS correta. | `recebimentoUsoERastreio` |
| CT06 | Repetir a utilização manteve saldo 9 e apenas uma saída. | `recebimentoUsoERastreio` |
| CT07 | A saída de três peças sobre saldo dois exigiu confirmação. A baixa registrou saldo −1, confirmador e instante. | `compraAprovacaoEstoqueETitularidadePassamPelaApi` |
| CT08 | Uma falha induzida depois da inserção do movimento reverteu a baixa. A linha continuou disponível e a tentativa seguinte funcionou. | `falhasTransacionaisPermitemRepeticao` |
| CT09 | Duas OS em sessões independentes disputaram a última unidade. Uma utilizou a peça, a outra recebeu conflito de saldo. A nova confirmação sobre o saldo atualizado gerou −1 e cada linha teve uma saída. | `duasOrdensDisputamUltimaUnidade` |
| CT10 | Uma OS recusada bloqueou a execução do serviço. | `recusaSemAceitePreservaHistoricoEBloqueiaExecucao` |
| CT11 | A conclusão foi bloqueada com uma linha aprovada por executar e também com um adicional pendente. | `adicionaisEvidenciasRelatorioEPainelAposEntrega` |
| CT12 | Repetir o saldo inicial de 10 com a mesma chave produziu uma única entrada. | `ajustesPermissoesEHistorico` |
| CT13 | O ajuste justificado de saída produziu saldo 9. O movimento guardou motivo, responsável e data, com campos de compra e OS vazios. | `ajustesPermissoesEHistorico` |
| CT14 | Quantidade zero e motivo em branco foram rejeitados. A saída de 12 sobre 11 exigiu confirmação para produzir −1. | `ajustesPermissoesEHistorico` |
| CT15 | As sessões de mecânico e atendente receberam 403 ao tentar ajustar. | `ajustesPermissoesEHistorico` |
| CT16 | A entrada de duas unidades elevou o saldo de 9 para 11 e preservou os movimentos anteriores. | `ajustesPermissoesEHistorico` |
| CT17 | Ajuste e uso em OS disputaram a última unidade. A prévia desatualizada foi rejeitada. A reconfirmação gerou um único negativo auditado. | `ajusteEOrdemDisputamUltimaUnidade` |
| CT18 | O relatório incluiu os recebimentos à meia-noite do primeiro dia e às 23h59min59s do último. A compra aberta, o ajuste no período e o recebimento do dia seguinte ficaram fora. Total de R$ 10. | `relatorioDeComprasIncluiOsDoisLimites` |
| CT19 | Uma OS entregue apareceu uma vez no período de conclusão. Duas peças somaram R$ 18 e dois serviços somaram R$ 18. | `adicionaisEvidenciasRelatorioEPainelAposEntrega` |
| CT20 | Os dois relatórios rejeitaram datas vazias ou invertidas e acesso do mecânico. Um período válido sem registros retornou total zero. | `relatorioDeComprasIncluiOsDoisLimites` |
| CT21 | Novo saldo inicial em peça movimentada, edição direta e reutilização da chave com quantidade diferente foram bloqueados. Um ajuste comum justificado foi aceito. | `ajustesPermissoesEHistorico` |
| CT22 | A falha induzida ao gravar o ajuste deixou o histórico vazio. A retomada com a mesma chave, inclusive em duplicata, gerou um movimento. | `falhasTransacionaisPermitemRepeticao` |
| CT23 | O uso da peça adicional foi bloqueado até aprovação. Repetir a chamada após a baixa preservou uma saída para essa linha. | `adicionaisEvidenciasRelatorioEPainelAposEntrega` |
| CT24 | Recusar o serviço adicional preservou sua versão e bloqueou sua execução. A conclusão e o relatório consideraram apenas os R$ 36 executados. | `adicionaisEvidenciasRelatorioEPainelAposEntrega` |
| CT25 | A transferência fechou o período do titular anterior, abriu o do novo e preservou o cliente da OS entregue. | `compraAprovacaoEstoqueETitularidadePassamPelaApi` |
| CT26 | A recusa manteve o preço original. Em outra OS, a aprovação da revisão alterou o total de R$ 7 para R$ 9 e bloqueou o uso da linha substituída. | `revisaoPendenteBloqueiaExecucaoERecusaPreservaPrecoOriginal`, `falhasTransacionaisPermitemRepeticao` |
| CT27 | Em entrada, execução e entrega, a API recebeu um PNG por multipart e uma resposta de checklist. A consulta devolveu os momentos, autores e datas. Os três arquivos voltaram como PNG legível. | `adicionaisEvidenciasRelatorioEPainelAposEntrega` |
| CT28 | A importação exigiu destinatário compatível e associação na prévia, recusou a chave duplicada e deixou o saldo zerado até o recebimento. | `xmlExigeConferenciaEDestinatarioESoRecebimentoMovimenta` |
| CT29 | Sessão ausente ou vencida, perfil indevido, conteúdo incompatível e falha de banco retornaram erros. A falha induzida devolveu mensagem genérica sem SQL. | `exigeSessaoContaAtivaEPerfilDeAtendimento`, `recusaConteudoVazioIncompativelEConsultaInvalida`, `falhaDePersistenciaRetornaMensagemSemDetalheInterno` |
| CT30 | Aprovação e recusa de propostas iniciais em OS distintas ficaram registradas e produziram as situações correspondentes. | `compraAprovacaoEstoqueETitularidadePassamPelaApi`, `recusaSemAceitePreservaHistoricoEBloqueiaExecucao` |
| CT31 | Durante a execução, um adicional aprovado integrou o total e um adicional recusado permaneceu no histórico. | `adicionaisEvidenciasRelatorioEPainelAposEntrega` |
| CT32 | Links vencidos, substituídos e já decididos recusaram novas respostas. Uma resposta pelo link e outra pelo atendimento, em sessões concorrentes, gravaram uma decisão por versão. | `linksExpiradosSubstituidosEDecisoesConcorrentes` |
| CT33 | Aprovação exigiu aceite. Recusa exigiu identificação e aceitou termos desmarcados. Nome, CPF e e-mail declarados ficaram vinculados à versão. | `recusaSemAceitePreservaHistoricoEBloqueiaExecucao` |
| CT34 | A conta da TV recebeu apenas número, modelo e etapa. A OS entregue saiu da consulta. Na interface, o relógio simulado verificou o intervalo de 15 s, a última leitura durante a queda, a recuperação e o encerramento da atualização. | `adicionaisEvidenciasRelatorioEPainelAposEntrega`, `painel-recepcao.spec.ts` |

## Cenários complementares verificados em 12/12/2026

| Fluxo | Teste de integração ou cenário Vitest |
|---|---|
| Placa normalizada, conflito na edição e reutilização após exclusão | `placaUnicaSomenteEntreAtivos` |
| Permissões e último administrador ativo | `administracaoExigePerfilEPreservaUltimoAdministrador` |
| Validade de 720 horas e tolerância de cinco minutos | `limitaValidadeEHorarioDaDecisao` |
| Projeção de peças por perfil | `catalogoDePecasRespeitaPerfil` |
| Edição e exclusão de veículo, preservação de OS e histórico | `exclusaoPreservaOsETitularidade` |
| Atualização de cliente e de oficina | `editarClienteValidaDadosEIdentificador`, `atualizarOficinaExigeAdministrador` |
| Entregas parciais e total por recebimento | `recebimentosParciaisUsamApenasAQuantidadeEntregue` |
| Abertura de OS | “abre uma OS com o veículo, a queixa e a quilometragem e mostra o resumo” |
| Edição de cliente | “edita o cliente e abre a ficha atualizada” |
| Ficha de veículo | “abre o histórico e exibe titulares atual e anterior” |
| Quantidades por item e restante integral | “recebe quantidades informadas ou todo o restante” (duas variantes) |
| Orçamento | “adiciona ao rascunho, substitui linha e envia para decisão” |
| Proposta pública | “exige aceite para aprovar”, “mostra link vencido ao receber 410”, “recarrega a decisão já registrada ao receber 409” |

## Cenários do redesign verificados em 14/12/2026

| Fluxo | Teste de integração ou cenário Vitest |
|---|---|
| Contagens da lista de clientes e 403 para o mecânico | `listaDeClientesTrazContagens` |
| Linha de contexto, ano da última visita e campos ausentes | “resume a frota…”, “não deixa separador solto…”, “mostra o ano…”, “não escreve undefined…” |
| Busca instantânea, página 0, resposta fora de ordem e busca pendente | “consulta ao digitar…”, “descarta a resposta antiga…”, “busca pendente não tira o usuário da ficha…” |
| Um único destaque âmbar | ficha do cliente, orçamento editável e recebimento |
| Colunas e formato das quantidades no recebimento | “separa comprado, já recebido…”, “mostra quantidades sem casas decimais falsas…” |
| Faixa do orçamento e etapa do painel por texto | “mantém versão, situação e total…”, “distingue a etapa por texto…” |

Pelo navegador, com dados fictícios: orçamento com produto e serviço persistiu após fechar e reabrir a janela (R$ 119,90); recebimento parcial de 4 de 10 filtros deixou 6 pendentes e o relatório de compras somou R$ 74,00; a transferência de um veículo encerrou o titular anterior, abriu o novo e manteve o cliente da OS histórica; o relatório de OS somou R$ 390,00; a proposta pública foi conferida em 360 px e o painel em 1920×1080 e 1024×768.

## Reproduzir a verificação

- Na pasta `backend`, com o PostgreSQL local iniciado, execute `.\mvnw.cmd verify`. Os 30 testes passaram e o Maven gerou o JAR (verificação de 14/12/2026). [Cenários da oficina](../backend/src/test/java/br/com/gamagaragem/AceitacaoOficinaTest.java) e [testes de acesso e fluxos integrados](../backend/src/test/java/br/com/gamagaragem/ClientesApiTest.java).
- Na pasta `frontend`, execute `npm.cmd test` e `npm.cmd run build`. Os 33 casos passaram em 8 arquivos, incluindo as duas variantes de recebimento (verificação de 14/12/2026). Todos passaram e a compilação de produção terminou. Dois cenários verificam a navegação do histórico para compra e OS e a restrição do mecânico. [Testes do histórico](../frontend/src/app/compras/historico.spec.ts) e [teste da TV](../frontend/src/app/ordens/painel-recepcao.spec.ts).
- Na raiz, execute `powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File .\banco\verificar-restauracao.ps1`. O ensaio com PostgreSQL 18 restaurou a cópia em um banco novo. Os 42 resumos de tabelas e sequências coincidiram.
- O ensaio HTTPS local usou o Caddyfile de implantação, o JAR e os arquivos compilados. Foram verificadas a cadeia do certificado local, a entrega de quatro rotas Angular, a integridade do JavaScript, o token CSRF, o atributo `Secure` do cookie e a resposta 401 a uma consulta de clientes sem sessão. A publicação em domínio público depende de hospedagem e DNS.

As falhas transacionais foram induzidas exclusivamente nos esquemas de teste. As datas de fronteira, a expiração de links e a indisponibilidade da TV foram controladas para que os ensaios sejam repetíveis. A conferência visual e operacional em uma TV física continua disponível à oficina como homologação. A decisão sobre obrigatoriedade e unicidade de CPF continua registrada em [Divergências e lacunas](DIVERGENCIAS.md).
