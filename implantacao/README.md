# Publicar a oficina com HTTPS

A publicação do repositório no Git e a hospedagem da aplicação são etapas independentes. Para disponibilizar os links a clientes, use um servidor que execute Java 21, PostgreSQL e Caddy 2. O arquivo `Caddyfile` serve o build Angular e encaminha `/api/*` ao Spring no mesmo servidor.

1. Gere o JAR e o build de produção conforme o README da raiz. Copie o JAR e o conteúdo de `frontend/dist/gama-garagem/browser` para o servidor.
2. Configure as credenciais do banco e o administrador inicial no ambiente do backend. Defina `SERVER_SERVLET_SESSION_COOKIE_SECURE=true` para a implantação HTTPS. Inicie o JAR com `java -jar gama-garagem-0.1.0.jar`. Por padrão, a API escuta em `127.0.0.1:8080`.
3. Aponte o DNS do domínio ao servidor e disponibilize as portas 80 e 443 ao Caddy. A API e o banco usam a rede privada. O serviço do Caddy precisa ler os arquivos do frontend e conservar seu diretório de certificados entre reinícios. [HTTPS automático do Caddy](https://caddyserver.com/docs/automatic-https)
4. No ambiente do Caddy, defina `GAMA_DOMINIO` com o nome público e `GAMA_FRONTEND` com o caminho absoluto da pasta que contém `index.html`. Use barras normais no caminho do Windows. Se o backend estiver em outra porta, defina `GAMA_API`. Na pasta do Caddyfile, valide a configuração e inicie o serviço.

```powershell
caddy validate --config Caddyfile
caddy run --config Caddyfile
```

Acesse a oficina pelo domínio ao gerar um link de orçamento. O Angular usa a origem atual para compor o endereço. Para confirmar a implantação, abra o link em outro dispositivo, confira a versão apresentada e verifique o login da equipe. O teste local usou certificado de uma autoridade temporária, quatro rotas Angular e a API real. O certificado público e o acesso pela internet dependem do domínio e do servidor escolhidos.

O proxy serve os arquivos do Angular também nos acessos diretos a `/orcamento/{token}`, `/recepcao` e `/oficina/ordens/{id}`. As respostas da API preservam os códigos HTTP do backend. [Configuração de SPA e API no Caddy](https://caddyserver.com/docs/caddyfile/patterns)
