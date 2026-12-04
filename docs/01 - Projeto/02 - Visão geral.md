## 2. Visão geral

<span style="color:var(--gama-revisao, #ad283c)">Esta edição apresenta a documentação, a modelagem e propostas visuais do ERP. Os critérios CT01–CT34 orientam a validação futura, após a implementação.</span>


### Contexto e problema

O projeto propõe apoiar uma oficina no registro integrado de compras, peças e ordens de serviço. O problema investigado é a dificuldade de relacionar a entrada de uma peça à sua utilização em um veículo, mantendo saldo e histórico consistentes.

Trouxemos respostas de Gustavo Hofstteter, ex-mecânico, sobre a oficina em que trabalhou. Na experiência relatada, quase todas as peças eram compradas para uma OS específica, sem manutenção de grande estoque; havia conferência semanal das sobras. 

### Objetivo geral

Modelar e prototipar um sistema web para gestão de ordens de serviço e controle de peças, acompanhando compras, recebimentos e uso de materiais nessa oficina.

### Justificativa e resultados esperados

A proposta permite estudar modelagem relacional, orientação a objetos, regras de domínio e controle de acesso em um processo integrado. Espera-se tornar consultável a origem de cada movimentação de estoque e o histórico de atendimento do veículo.

<span style="color:var(--gama-revisao, #ad283c)">Os fluxos de titularidade, aprovação de revisões, evidências por etapa e importação local de XML integram a entrega de 27/11/2026. A apresentação ocorre em 01/12/2026.</span>

<span style="color:var(--gama-revisao, #ad283c)">Escolhemos Angular para as telas, Java com Spring Boot para a API e PostgreSQL para o banco. Já estudamos essas três tecnologias em aula e podemos aplicar os mesmos conceitos aos formulários, às regras de atendimento e às transações de estoque.</span>

### Diferenciais da oficina

<span style="color:var(--gama-revisao, #ad283c)">O atendente envia a versão inicial ou complementar, copia o link e o encaminha ao cliente. No celular, o cliente confere a proposta inteira, informa nome, CPF e e-mail e escolhe Aprovar orçamento ou Recusar orçamento. A aprovação exige aceite das condições exibidas. A recusa permite registrar a decisão sem autorizar o serviço. A TV da recepção mostra o número da OS, o modelo do veículo e a etapa em linguagem simples. A tela é somente leitura e consulta a API a cada 15 segundos. Ao entregar o veículo, retirar a OS do painel. Nome, CPF, e-mail, telefone, placa, valores e links de decisão ficam restritos ao atendimento.</span>
