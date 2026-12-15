# GaMa Garagem

Sistema local para uma oficina mecânica, com cadastros, compras, estoque, ordens de serviço, orçamentos versionados, evidências, relatórios e exibição na recepção.

## Executar no Windows

Use JDK 21, Node.js 24, npm e os binários do PostgreSQL 18. A primeira instalação precisa de internet para baixar as dependências do Maven e do npm. O projeto inclui o Maven Wrapper e o Angular CLI local.

### 1. Iniciar o PostgreSQL

Na raiz do projeto, abra o PowerShell e execute o comando abaixo.

```powershell
.\banco\postgres-local.ps1
```

O script procura os binários em `C:\Program Files\PostgreSQL\18\bin`. Para outra instalação, use `-Bin 'D:\PostgreSQL\18\bin'`. Se o Windows restringir a execução do arquivo local, execute `powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File .\banco\postgres-local.ps1`.

O script prepara uma instância em `127.0.0.1:55432`, com autenticação SCRAM, e cria os bancos `gama_garagem` e `gama_teste`. A aplicação acessa o banco como `gama_app`, um papel sem privilégios de superusuário. Dados, log e credenciais locais ficam em `%LOCALAPPDATA%\GaMaGaragem\etapa1`, fora do repositório. O Spring lê a configuração local ao iniciar. Pode repetir o comando depois de reiniciar o computador. Para parar essa instância ao terminar, execute `.\banco\postgres-local.ps1 -Parar`.

Para usar uma instância própria, crie os dois bancos com um papel que possa criar tabelas e esquemas. Configure `GAMA_DB_URL` (URL JDBC da oficina), `GAMA_TEST_DB_URL` (URL JDBC de testes), `GAMA_DB_USUARIO` e `GAMA_DB_SENHA` no ambiente do backend.

### 2. Abrir o backend no IntelliJ IDEA

1. Em **File → Open**, selecione `backend/pom.xml` e abra como projeto Maven. Escolha um JDK 21 como Project SDK e aguarde a importação.
2. Abra `br.com.gamagaragem.GaragemApplication`. Em **Run → Edit Configurations**, crie uma configuração do tipo **Application** para essa classe, com o módulo do backend.
3. Na primeira execução, informe `GAMA_ADMIN_EMAIL` e `GAMA_ADMIN_SENHA` em **Environment variables**. Use o e-mail e a senha de sua escolha. Guarde a senha para o login e mantenha essas variáveis em uma configuração local da IDE.
4. Execute a classe. O Flyway aplica as migrations pendentes e o backend cria o primeiro administrador. Quando o banco já tem usuários, a inicialização preserva suas credenciais. Após o primeiro acesso, você pode retirar as duas variáveis da configuração da IDE.

A API escuta em `http://127.0.0.1:8080/api/v1`. Para iniciá-la pelo terminal como alternativa ao botão Run, use na raiz do projeto.

```powershell
cd backend
$env:GAMA_ADMIN_EMAIL = Read-Host 'E-mail do primeiro administrador'
$env:GAMA_ADMIN_SENHA = [Net.NetworkCredential]::new('', (Read-Host 'Senha' -AsSecureString)).Password
.\mvnw.cmd spring-boot:run
```

Em execuções posteriores, basta `.\mvnw.cmd spring-boot:run` em `backend`. A base desta etapa usa a tabela `usuario` do DER e o hash BCrypt. O administrador pode manter as contas em **Usuários e perfis**. O perfil **EXIBICAO** é reservado à TV.

### 3. Executar o Angular

Em outro terminal, a partir da raiz.

```powershell
cd frontend
npm.cmd ci
npm.cmd start
```

Abra **[GaMa Garagem local](http://127.0.0.1:4200)** e entre com a conta criada. Selecione **Novo cliente**, preencha os dados, salve e volte à lista. Pesquise por parte do nome e abra a ficha pelo número do cadastro. O servidor de desenvolvimento encaminha `/api` à API na porta 8080.

## Estrutura e dependências

| Local | Responsabilidade |
|---|---|
| `backend/src/main/java/br/com/gamagaragem/cliente` | Controller REST, DTOs, serviço transacional, entidade e repositório JPA. |
| `backend/src/main/java/br/com/gamagaragem/acesso` | Login, sessão, verificação do perfil atual e primeiro administrador. |
| `backend/src/main/resources/db/migration` | Scripts SQL versionados. O Hibernate valida o esquema na inicialização. A V6 habilita recebimentos parciais e a V7, exclusão lógica de veículos. A V8 restringe a unicidade da placa aos veículos ativos. A V9 cria o índice das contagens da lista de clientes. A próxima alteração de esquema deve usar V10. |
| `frontend/src/app/clientes` | Tela de cadastro, busca e ficha individual. As chamadas HTTP ficam em `frontend/src/app/oficina-api.ts`. |
| `banco` | Preparação, parada e ensaio de restauração do PostgreSQL local. |
| `docs` | Caderno original do projeto e seus anexos. |
| [Divergências e lacunas](analise/DIVERGENCIAS.md) | Comparação entre requisitos, DER e protótipos, com as referências de origem. |

**Versões usadas na verificação** — JDK Temurin 21.0.13.1, Maven 3.9.16, Spring Boot 4.1.3, PostgreSQL 18.3, Node.js 24.22.0, npm 11.19.1, Angular e CLI 22.2.4, TypeScript 6.0.3.

Spring MVC fornece o servidor REST. O cadastro de clientes usa Spring Data JPA. Os demais módulos usam JdbcTemplate com SQL direto no PostgreSQL. Flyway registra a versão do esquema. Bean Validation trata campos incompatíveis. Spring Security controla acesso, sessão, CSRF e hash das senhas. O Angular usa formulários, HttpClient e o proxy local. JUnit e Spring Boot Test exercitam a API com PostgreSQL real. Vitest e jsdom testam a interface. As versões transitivas ficam no gerenciamento do Spring Boot e no `frontend/package-lock.json`.

## Contratos de acesso e clientes

| Método e rota sob `/api/v1` | Resultado |
|---|---|
| `GET /sessao/csrf` | Token para enviar no cabeçalho `X-CSRF-TOKEN` das requisições POST, com o mesmo cookie de sessão. O frontend obtém o token antes de cada operação. |
| `POST /sessao/entrar` | Recebe formulário com `email` e `senha`. Retorna 204 no acesso válido. |
| `GET /sessao` · `POST /sessao/sair` | Consulta nome e perfil da conta ativa ou encerra a sessão. |
| `POST /clientes` | Recebe JSON com `nome`, `cpf` e `telefone` como texto. Retorna 201, identificador e cabeçalho `Location`. |
| `GET /clientes?nome=...&pagina=0` | Lista nome, telefone, ID, `veiculos` (titularidades em aberto de veículos ativos), `ordensAbertas` (OS fora de entregue ou recusada) e `ultimaVisita` (data ISO da OS mais recente ou nulo). Busca por trecho do nome, com 20 registros por página, dos mais recentes aos mais antigos. A primeira página é 0. |
| `GET /clientes/{id}` | Retorna a ficha com nome, CPF e telefone. |

Administrador e atendente acessam o cadastro geral. Cada operação consulta o perfil ativo no servidor. A interface trata formulário vazio, dados incompatíveis, acesso vencido, falta de permissão e falhas de comunicação. A API usa 400 para formato inválido, 401 para autenticação, 403 para acesso negado, 404 para cliente inexistente, 409 para conflito de integridade, 422 para conteúdo inválido e 503 para falha de persistência. O código de conflito se aplica a restrições existentes no banco. A coluna CPF segue o DER sem índice de unicidade.

## Rodar os testes e os builds

Com o PostgreSQL iniciado, execute na raiz.

```powershell
cd backend
.\mvnw.cmd verify
cd ..\frontend
npm.cmd ci
npm.cmd test
npm.cmd run build
```

Os testes da API criam um esquema com identificador aleatório no banco de testes, aplicam as migrations, sobem o servidor HTTP em porta livre e removem o esquema ao final. As contas e os documentos de teste são fictícios. Os testes do Angular executam localmente com a API simulada. O JAR executável é `backend/target/gama-garagem-0.1.0.jar`. Os arquivos do frontend compilado ficam em `frontend/dist/gama-garagem/browser`.

## Menus da oficina

Na barra superior, clique no ícone ou no nome do grupo para abrir as opções do seu perfil. Use Tab para percorrer as opções e Esc para fechar o menu.

| Menu | Opções |
|---|---|
| Cadastros | Clientes (com aba Veículos), fornecedores, peças e produtos, serviços |
| Operacional | Abertura de OS, consulta de OS, fechamento de OS e orçamentos |
| Estoque | Saldos e movimentos, compras e recebimento de mercadorias |
| Relatórios | Compras recebidas e OS concluídas |
| Suporte | Dados da oficina e usuários e perfis, para o administrador |

## Percorrer a oficina

1. Em **Dados da oficina**, informe nome e CNPJ para conferir o destinatário dos XMLs. Crie clientes, veículos, fornecedores, peças e serviços. O histórico do veículo mostra as titularidades e o cliente de cada OS anterior.
2. Em **Compras**, registre uma compra aberta ou importe um XML de NF-e de até 2 MB. Confira os itens e suas associações. Na ficha da compra, confirme as quantidades entregues ou todo o restante em **Estoque → Recebimento de mercadorias**. Em **Estoque**, abra o histórico de uma peça. Cada entrada de compra ou saída de OS identifica o documento de origem. O clique abre a ficha conforme o perfil. O administrador também pode registrar um ajuste identificado.
3. Abra uma **Ordem de serviço** para o veículo. Registre quilometragem, queixa, diagnóstico e evidências. Prepare a proposta, confira as linhas e envie para decisão. Uma alteração de valor pode referenciar a linha vigente que será substituída.
4. Gere o link da versão ou registre a resposta recebida no atendimento. A aprovação pelo link guarda a identificação declarada. A página externa abre em `/orcamento/{token}`. O endereço local só é acessível no mesmo computador; para uso em outros dispositivos é necessária uma implantação HTTPS acessível a eles, servindo Angular e API na mesma origem.
5. Em **Execução e entrega**, confirme peça por peça e serviço por serviço. A saída que gera saldo negativo exige confirmação explícita. Conclua o serviço e registre a entrega. A aba **Fotos e checklist** permite salvar JPEG ou PNG de até 5 MB e 20 megapixels, com momento, data e responsável. O banco armazena a imagem regravada sem os metadados originais.
6. **Compras recebidas** usa a data do recebimento. **OS concluídas** usa a data de conclusão. A TV em `/recepcao` exige login com a conta de exibição e atualiza número da OS, modelo e etapa a cada 15 segundos.

O esquema atual abrange as migrations V1 a V9. As migrations V2 a V5 criam os cadastros, o estoque, as OS e suas evidências. O perfil de exibição materializa o acesso restrito da TV previsto no caderno. Angular Router permite abrir as áreas internas, links e painel por endereço direto. Os dados nos testes são gravados em esquemas separados no banco de testes.

## Validação e manutenção

O Maven executou 30 testes de integração contra o PostgreSQL. O Angular executou 33 casos de interface em 8 arquivos (um bloco parametrizado tem duas variantes), incluindo a navegação pelos menus superiores, e gerou o build de produção. A matriz de aceitação relaciona os 34 critérios aos testes, incluindo os casos de concorrência, recuperação de falhas e TV sem conexão. [Resultados por critério](analise/ACEITACAO.md)

Para repetir a restauração local, inicie o PostgreSQL e execute o comando a seguir durante uma pausa nas gravações. O script gera uma cópia em formato custom, restaura em um banco temporário, compara tabelas e sequências e remove os recursos do ensaio. Para manter um backup, guarde uma cópia independente fora do repositório.

```powershell
powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File .\banco\verificar-restauracao.ps1
```

O guia de implantação descreve como servir o Angular e a API por HTTPS na mesma origem. [Implantação com domínio próprio](implantacao/README.md)

Para as próximas mudanças, registre no mesmo commit o código, os testes e a documentação afetada. A matriz em `analise/` registra o estado da implementação. Uma decisão da oficina sobre uma divergência pode então orientar a revisão do caderno em `docs/`.

O limite temporário de tentativas de login está pendente de decisão da oficina sobre bloqueio por e-mail e recuperação de acesso.

## Interface

A identidade visual está descrita em [Protótipos](docs/02%20-%20Especificação/08%20-%20Protótipos.md#identidade-visual--14122026), com as variáveis em `frontend/src/styles.css` (`:root`). O arquivo de referência no Figma é [GaMa Garagem — Interface da oficina](https://www.figma.com/design/TqEjUZAIy0RevPw71fKOMI). As decisões do redesign estão em [analise/REDESIGN.md](analise/REDESIGN.md).
