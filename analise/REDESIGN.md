# Redesign da interface — design acordado em 12/12/2026

## Intenção

Dar identidade própria à interface da oficina. Hoje as telas seguem o padrão
genérico de cartão branco arredondado, campo de busca com botão ao lado e
tabela sem contexto: funciona, mas não diz a quem pertence nem ajuda quem
opera o sistema o dia inteiro. O alvo é uma interface que pareça ferramenta de
bancada, não página institucional.

## Objetivos

- Identidade visual própria, reconhecível, sóbria.
- Mais informação útil por tela, sem aumentar o número de cliques.
- Densidade adequada a quem consulta a mesma lista dezenas de vezes por dia.

## Não objetivos

- Alterar a estrutura de navegação: os cinco menus superiores, a mesa de
  trabalho e as janelas arrastáveis permanecem como estão.
- Alterar regras de negócio, permissões por perfil ou o esquema do banco.
- Refazer o fluxo de nenhum caso de uso.

## Anti objetivos

Seria fracasso entregar algo que: pareça gerado por template; esconda
informação que hoje está visível; quebre a leitura por teclado; ou force o
usuário a abrir uma ficha para descobrir algo que a lista poderia dizer.

## Restrições

- Angular 22, componentes standalone, sem biblioteca de UI nova.
- As migrations V1 a V8 estão aplicadas e não se tocam.
- Os testes existentes protegem comportamento e devem continuar passando.
- O verde da marca (`#20583f`) é patrimônio do projeto e permanece.

## Abordagens consideradas

**A — Ferramenta de bancada.** Densidade alta, sem cartão, filtro instantâneo,
navegação por teclado. Ganha em velocidade de uso; arrisca ficar árida.

**B — Identidade de oficina.** Grafite e âmbar, placa em monoespaçado como
elemento de identidade, cantos retos. Ganha em personalidade; o âmbar exige
cuidado de contraste.

**C — Recepção.** Mantém o ar atual e acrescenta números do dia no topo.
Descartada: os cartões de número são justamente o padrão que produz a
aparência de template.

**Escolhida: mistura de B e C, com a densidade de A.** Decidido em conversa
com Gabriel em 12/12/2026.

## O que foi decidido

### Cor

| Papel | Valor |
|---|---|
| Chrome de janela, cabeçalhos | `#2b312c` grafite |
| Fundo de janela | `#fbfbf9` |
| Fundo da mesa | `#eef1ee` |
| Marca, login, menu superior | `#20583f` verde atual, preservado |
| Ação principal (uma por tela) | `#a05f12` âmbar (o `#b8731a` original dava 3,81:1 com texto branco) |
| Texto principal / secundário | `#22261f` / `#5f655b` (o `#6f756b` original ficava abaixo de 4,5:1 nos fundos claros) |
| Divisórias | `#e3e3dc` |

O âmbar aparece em um único botão por tela — o que conclui a tarefa. Nunca em
rótulo, aviso ou enfeite.

### Tipografia

Inter permanece. Placas, códigos, telefones, quantidades e valores passam a
`ui-monospace`, para alinharem na vertical e não se confundirem entre si.
Escala em pixels: 11,5 · 12,5 · 13,5 · 16 · 19.

### Forma

Cantos de 2 a 3 px em controles e janelas, no lugar do `.8rem` atual. Sem
sombra decorativa. Cartão só quando agrupa conteúdo de fato — nunca cartão
dentro de cartão.

### Ícones

Os cinco PNG de `frontend/public/icones-menu/` saem e dão lugar a SVG inline,
traço de 1,5 px, sem preenchimento, desenhados para a oficina. Vantagem
adicional: acompanham a cor do texto e não desfocam.

### Listas

Cada linha ganha uma segunda linha de contexto e a linha inteira abre o
registro. Na lista de clientes: número de veículos, situação do atendimento em
curso e data da última visita. Placas não aparecem na lista de clientes —
decisão de Gabriel: na lista elas eram enfeite, e quem procura cliente procura
por nome. A placa permanece onde há contexto de veículo: aba Veículos, OS,
recebimento e painel.

### Busca

O botão "Buscar" sai. A lista filtra enquanto se digita, com atraso curto. O
rodapé passa a informar a contagem e a navegação por teclado.

### Alcance

Login, mesa e menus, clientes e veículos, cadastros (peças, serviços,
fornecedores, usuários, oficina), OS em todas as abas, compras, recebimento,
estoque, relatórios, proposta pública e painel da recepção.

### Alteração de backend autorizada

`GET /clientes` passa a devolver, por cliente: contagem de veículos ativos,
contagem de OS em aberto e data da última visita. É a única mudança de API
desta rodada, autorizada por Gabriel em 12/12/2026. Sem alteração de esquema e
sem alteração de permissão: os campos seguem a mesma regra de acesso do
recurso, restrito a administrador e atendente.

## Deixado a critério de quem implementa

- Forma exata de obter as contagens sem penalizar a paginação.
- Desenho de cada um dos cinco ícones.
- Onde o atraso do filtro instantâneo fica melhor entre 200 e 400 ms.
- Quais testes de interface acrescentar para proteger o que mudar.

## Segunda rodada · 14/12/2026

A limpeza de código, a atualização do caderno no Obsidian, a recaptura do menu de Cadastros, o arquivo do Figma e a revisão independente foram feitos na segunda rodada. A V9 acrescentou o índice das contagens, autorizada por Gabriel.
