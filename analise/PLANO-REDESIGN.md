# Plano de implementação do redesign

> **Para quem executa:** use a skill superpowers:executing-plans ou
> superpowers:subagent-driven-development, tarefa por tarefa. Os passos usam
> caixas (`- [ ]`) para acompanhamento.

**Objetivo:** dar identidade própria à interface da oficina sem alterar a
navegação, as regras de negócio nem o esquema do banco.

**Arquitetura:** hoje existem três folhas de estilo paralelas que repetem os
mesmos valores (`styles.css` global, `telas.css` do módulo de ordens e
`externo.css` da proposta pública e do painel). A primeira tarefa cria uma
camada de variáveis em `:root` e converte as três para consumi-la; as tarefas
seguintes mexem só em marcação. Assim uma mudança de tom acontece em um lugar
e as telas não divergem.

**Tecnologias:** Angular 22 standalone, signals, CSS puro sem pré-processador,
Vitest com jsdom, Spring Boot 4.1.3 com JdbcTemplate e JPA.

**Especificação:** `analise/REDESIGN.md`

## Restrições globais

- Verde da marca `#20583f` preservado em login, faixa superior e marca.
- Grafite `#2b312c`, papel `#fbfbf9`, mesa `#eef1ee`, âmbar `#b8731a`, texto
  `#22261f` e `#6f756b`, divisória `#e3e3dc`.
- Âmbar em no máximo um botão por tela. Nunca em rótulo ou aviso.
- Cantos de 2 a 3 px. Sem sombra decorativa.
- `ui-monospace` em placa, telefone, código, quantidade e valor.
- Nenhuma alteração em migrations, permissões ou regras de negócio.
- Texto em português, em caixa de frase.
- Contraste mínimo 4.5:1 para texto normal. Se o âmbar não fechar com branco,
  escurecer o âmbar — nunca aumentar a fonte para contornar.

## Foco da revisão

1. Cliente sem nome: a lista já trata com "Nome não informado"; a linha de
   contexto nova não pode reintroduzir `null` na tela. Testado na Tarefa 4.
2. Cliente sem veículo e sem atendimento: a linha de contexto não pode
   render­izar separadores soltos (" · · "). Testado na Tarefa 4.
3. Digitação rápida no filtro instantâneo: respostas fora de ordem podem
   sobrescrever a lista com um resultado antigo. Testado na Tarefa 4.
4. Filtro aplicado estando numa página maior que zero: a consulta precisa
   voltar à página 0, senão a lista vem vazia. Testado na Tarefa 4.
5. Perfil sem permissão: os campos novos de `GET /clientes` seguem a regra do
   recurso; mecânico continua recebendo 403. Testado na Tarefa 3.

---

### Tarefa 1: Camada de variáveis e primitivos

**Arquivos:**
- Modificar: `frontend/src/styles.css`
- Modificar: `frontend/src/app/ordens/telas.css`
- Modificar: `frontend/src/app/ordens/externo.css`

**Interfaces:**
- Produz: variáveis `--grafite --papel --mesa --verde --ambar --tinta
  --tinta-fraca --linha --mono --raio`, declaradas em `:root` de `styles.css`
  e usadas pelas três folhas. As tarefas seguintes só consomem.

- [ ] **Passo 1: Declarar as variáveis em `:root` de `styles.css`** com os
  valores da seção de restrições globais. `--raio: 3px`. `--mono:
  ui-monospace, "Cascadia Mono", Consolas, monospace`.

- [ ] **Passo 2: Converter os primitivos globais** de `styles.css`:
  `button`, `.primario`, `.secundario`, `.texto`, `input`, `select`,
  `textarea`, `.cartao`, `table`, `th`, `td`, `.erro`, `.sucesso`, `.vazio`.
  `.primario` passa a âmbar com texto branco; `.secundario` ganha contorno
  grafite. Todo `border-radius` literal vira `var(--raio)`.

- [ ] **Passo 3: Converter o chrome da área de trabalho**: `.janela`,
  `.barra-janela`, `.mesa`, `.bandeja`, `.menu-oficina`, `.menu-botao`,
  `.menu-opcoes`, `.faixa-oficina`. A barra da janela passa a grafite com
  texto claro; o degradê do menu sai e vira cor sólida.

- [ ] **Passo 4: Eliminar os valores repetidos** em `telas.css` e
  `externo.css`, apontando para as variáveis. `.os-cartao` e `.indicador`
  passam a herdar de `.cartao`; remover o que ficar idêntico.

- [ ] **Passo 5: Rodar os testes e o build**

Comando, em `frontend`: `npm.cmd test` e `npm.cmd run build`
Esperado: 18 casos passando e build concluído.

- [ ] **Passo 6: Conferir no navegador** login, mesa com duas janelas abertas,
  lista de clientes e painel da recepção. Nenhuma deve ter texto ilegível nem
  elemento fora da caixa.

- [ ] **Passo 7: Commit**

```bash
git add frontend/src/styles.css frontend/src/app/ordens/telas.css frontend/src/app/ordens/externo.css
git commit -m "Cria camada de variaveis visuais e converte as folhas de estilo"
```

---

### Tarefa 2: Ícones do menu em SVG

**Arquivos:**
- Criar: `frontend/src/app/icones.ts`
- Modificar: `frontend/src/app/app.html`
- Modificar: `frontend/src/styles.css`
- Remover: `frontend/public/icones-menu/*.png` e `LICENSE`
- Teste: `frontend/src/app/app.spec.ts`

**Interfaces:**
- Produz: `export const icones: Record<string, string>` com as chaves
  `cadastros`, `operacional`, `estoque`, `relatorios`, `suporte`, cada uma
  com o conteúdo interno de um `<svg viewBox="0 0 24 24">`, traço de 1,5 px,
  `stroke="currentColor"`, `fill="none"`.

- [ ] **Passo 1: Escrever o teste que falha** em `app.spec.ts`: renderizada a
  barra com sessão de administrador, existe um `svg` dentro de cada
  `.menu-botao` e nenhum `img`.

- [ ] **Passo 2: Rodar o teste e confirmar a falha**

Comando: `npm.cmd test`
Esperado: FALHA, o template ainda usa `img`.

- [ ] **Passo 3: Criar `icones.ts`** com os cinco desenhos: cadastros uma
  ficha com aba, operacional uma chave de boca, estoque uma prateleira de
  três níveis, relatórios uma folha com linhas, suporte uma engrenagem.

- [ ] **Passo 4: Trocar o `img` por `svg` em `app.html`**, usando
  `[innerHTML]` com conteúdo sanitizado ou um `@switch` por grupo — a escolha
  é de quem implementa, desde que não exija `DomSanitizer.bypassSecurityTrust`.
  Ajustar `.menu-botao svg` em `styles.css` no lugar de `.menu-botao img`.

- [ ] **Passo 5: Rodar o teste e confirmar que passa**

- [ ] **Passo 6: Commit**

```bash
git add frontend/src/app/icones.ts frontend/src/app/app.html frontend/src/app/app.spec.ts frontend/src/styles.css frontend/public/icones-menu
git commit -m "Substitui os icones do menu por desenhos vetoriais"
```

---

### Tarefa 3: Contexto do cliente na API

**Arquivos:**
- Modificar: `backend/src/main/java/br/com/gamagaragem/cliente/controller/ClienteController.java`
- Modificar: `backend/src/main/java/br/com/gamagaragem/cliente/service/ClienteService.java`
- Teste: `backend/src/test/java/br/com/gamagaragem/ClientesApiTest.java`

**Interfaces:**
- Produz: `ClienteController.Resumo` passa a
  `record Resumo(int id, String nome, String telefone, int veiculos,
  int ordensAbertas, String ultimaVisita)`. `ultimaVisita` é a data da
  abertura mais recente entre as OS do cliente, em ISO, ou `null`.
  `ordensAbertas` conta OS com situação fora de `ENTREGUE` e `RECUSADA`.
  `veiculos` conta titularidades em aberto de veículos ativos.

- [ ] **Passo 1: Escrever o teste que falha** em `ClientesApiTest.java`,
  método `listaDeClientesTrazContagens`: cria um cliente com dois veículos
  ativos e uma OS aberta, outro cliente sem nada; a listagem devolve
  `veiculos=2`, `ordensAbertas=1` e `ultimaVisita` preenchida para o
  primeiro, e `veiculos=0`, `ordensAbertas=0`, `ultimaVisita` nula para o
  segundo. No mesmo método, uma sessão de mecânico recebe 403 na rota.

- [ ] **Passo 2: Rodar o teste e confirmar a falha**

Comando, em `backend`: `.\mvnw.cmd test -Dtest=ClientesApiTest`
Esperado: FALHA, os campos não existem.

- [ ] **Passo 3: Implementar** — injetar `JdbcTemplate` em `ClienteService` e,
  depois de obter a página, buscar as três contagens dos ids daquela página
  em uma única consulta. Não consultar por cliente dentro de laço.

- [ ] **Passo 4: Rodar o teste e confirmar que passa**

- [ ] **Passo 5: Rodar a suíte inteira**

Comando: `.\mvnw.cmd verify`
Esperado: 30 testes, zero falhas.

- [ ] **Passo 6: Commit**

```bash
git add backend/src/main/java/br/com/gamagaragem/cliente backend/src/test/java/br/com/gamagaragem/ClientesApiTest.java
git commit -m "Inclui contagens de veiculos e atendimentos na lista de clientes"
```

---

### Tarefa 4: Lista de clientes redesenhada

**Arquivos:**
- Modificar: `frontend/src/app/clientes/clientes.html`
- Modificar: `frontend/src/app/clientes/clientes.ts`
- Modificar: `frontend/src/app/oficina-api.ts`
- Modificar: `frontend/src/app/clientes/veiculos-cliente.ts`
- Teste: `frontend/src/app/clientes/clientes.spec.ts`
- Teste: `frontend/src/app/clientes/veiculos-cliente.spec.ts`

**Interfaces:**
- Consome: os campos da Tarefa 3.
- Produz: `ListaClientes.clientes` passa a
  `{ id, nome, telefone, veiculos, ordensAbertas, ultimaVisita }[]`.
  `ClientesTela.contexto(c)` devolve a segunda linha já montada, sem
  separadores soltos.

- [ ] **Passo 1: Escrever os testes que falham** em `clientes.spec.ts`:
  - `contexto` de um cliente com 2 veículos e 1 OS aberta devolve
    "2 veículos · 1 OS em execução · esteve aqui em 28/11";
  - `contexto` de um cliente sem veículo e sem OS devolve "Sem veículo
    cadastrado" e nenhum " · " solto;
  - digitar no filtro dispara a consulta sem clique em botão e sempre com
    página 0;
  - uma resposta que chega depois de outra mais recente não sobrescreve a
    lista.

- [ ] **Passo 2: Rodar os testes e confirmar a falha**

- [ ] **Passo 3: Implementar em `clientes.ts`** — `contexto(c)` monta as
  partes não vazias e junta com " · "; o filtro instantâneo usa atraso entre
  200 e 400 ms e descarta resposta obsoleta por contador de sequência.

- [ ] **Passo 4: Reescrever a marcação em `clientes.html`** — sai o
  formulário com botão "Buscar", sai a tabela de três colunas; entra uma
  lista de linhas com nome, linha de contexto e telefone em monoespaçado,
  linha inteira acionável por clique e por Enter, e rodapé com a contagem.
  Sem placa, por decisão registrada na especificação.

- [ ] **Passo 5: Rodar os testes e confirmar que passam**

- [ ] **Passo 6: Aplicar o padrão à aba Veículos** em `veiculos-cliente.ts`:
  a placa ganha o tratamento monoespaçado em fundo grafite — é aqui que ela
  vive —, os quatro botões por veículo deixam de ser fileira solta e o teste
  existente deixa de depender do primeiro `button` da árvore, passando a
  localizar o botão pelo texto.

- [ ] **Passo 7: Conferir no navegador** com teclado: Tab alcança cada linha,
  Enter abre a ficha, o foco fica visível.

- [ ] **Passo 8: Commit**

```bash
git add frontend/src/app/clientes frontend/src/app/oficina-api.ts
git commit -m "Redesenha a lista de clientes com contexto e busca instantanea"
```

---

### Tarefa 5: Cadastros, compras e estoque

**Arquivos:**
- Modificar: `frontend/src/app/cadastros/cadastros.html`
- Modificar: `frontend/src/app/compras/compras.html`
- Modificar: `frontend/src/app/ordens/relatorio.ts`
- Teste: `frontend/src/app/compras/recebimento.spec.ts`

- [ ] **Passo 1: Escrever o teste que falha** em `recebimento.spec.ts`: na
  ficha da compra, as colunas aparecem rotuladas "Comprado", "Já recebido",
  "Chegou agora" e "Pendente", e os números saem em monoespaçado alinhados à
  direita.

- [ ] **Passo 2: Rodar o teste e confirmar a falha**

- [ ] **Passo 3: Ajustar `compras.html`** — renomear as colunas, alinhar
  números à direita, aplicar monoespaçado a quantidade e valor, e separar
  visualmente "Chegou agora" das demais por ser campo de entrada.

- [ ] **Passo 4: Ajustar `cadastros.html`** — o campo de pesquisa perde o
  rótulo flutuante e ganha o mesmo padrão da lista de clientes; o código do
  registro sai em monoespaçado; a coluna "Ações" vira ação na própria linha.

- [ ] **Passo 5: Ajustar os dois relatórios** — `relatorio.ts` e o trecho de
  relatório em `compras.html`: valores e quantidades em monoespaçado
  alinhados à direita, total destacado no topo da tabela em vez de solto
  entre os controles, e o botão de Excel como ação secundária.

- [ ] **Passo 6: Rodar os testes e o build**

- [ ] **Passo 7: Commit**

```bash
git add frontend/src/app/cadastros frontend/src/app/compras frontend/src/app/ordens/relatorio.ts
git commit -m "Aplica o padrao visual a cadastros, compras, estoque e relatorios"
```

---

### Tarefa 6: Ordem de serviço

**Arquivos:**
- Modificar: `frontend/src/app/ordens/ordens.html`
- Teste: `frontend/src/app/ordens/rascunho.spec.ts`

- [ ] **Passo 1: Escrever o teste que falha** em `rascunho.spec.ts`: com um
  rascunho aberto, a versão, a situação e o total proposto aparecem no
  cabeçalho do orçamento e continuam visíveis ao trocar entre as abas
  Produto e Serviço.

- [ ] **Passo 2: Rodar o teste e confirmar a falha**

- [ ] **Passo 3: Implementar** — mover versão, situação e total para uma
  faixa fixa no topo da seção de orçamento, fora do `@if(painel===…)`. As
  três abas Dados do cliente, Produto e Serviço permanecem como estão.

- [ ] **Passo 4: Rodar o teste e confirmar que passa**

- [ ] **Passo 5: Aplicar o padrão ao restante de `ordens.html`** — lista de
  OS, execução, histórico e fotos: monoespaçado em número de OS, quantidade e
  valor; `.estado` deixa de ser pílula arredondada.

- [ ] **Passo 6: Rodar os testes e o build**

- [ ] **Passo 7: Commit**

```bash
git add frontend/src/app/ordens/ordens.html frontend/src/app/ordens/rascunho.spec.ts
git commit -m "Mantem versao, situacao e total visiveis no orcamento"
```

---

### Tarefa 7: Proposta pública e painel da recepção

**Arquivos:**
- Modificar: `frontend/src/app/ordens/proposta-publica.html`
- Modificar: `frontend/src/app/ordens/painel-recepcao.ts`
- Modificar: `frontend/src/app/ordens/externo.css`
- Teste: `frontend/src/app/ordens/painel-recepcao.spec.ts`

- [ ] **Passo 1: Escrever o teste que falha**: o painel marca a etapa com
  rótulo textual além da cor, de modo que a distinção não dependa só de cor.

- [ ] **Passo 2: Rodar o teste e confirmar a falha**

- [ ] **Passo 3: Implementar** no painel e aplicar o padrão à proposta
  pública, que deve continuar legível em 360 px de largura.

- [ ] **Passo 4: Rodar o teste e confirmar que passa**

- [ ] **Passo 5: Conferir no navegador** a proposta em 360 px e o painel em
  tela cheia. Registrar que a homologação em TV física continua pendente.

- [ ] **Passo 6: Commit**

```bash
git add frontend/src/app/ordens
git commit -m "Aplica o padrao visual a proposta publica e ao painel"
```

---

### Tarefa 8: Fechamento

- [ ] **Passo 1: Rodar tudo** — `.\mvnw.cmd verify` em `backend`,
  `npm.cmd test` e `npm.cmd run build` em `frontend`. Anotar as contagens
  reais.

- [ ] **Passo 2: Capturar as telas depois**, no mesmo tamanho de janela das
  capturas de antes.

- [ ] **Passo 3: Abrir o PR** para `main`, em português, com as capturas de
  antes e depois, os resultados dos testes e o que não foi verificado.
