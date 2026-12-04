param(
    [string]$Bin = "$env:ProgramFiles\PostgreSQL\18\bin",
    [switch]$Parar
)
$ErrorActionPreference = 'Stop'
$diretorio = Join-Path $env:LOCALAPPDATA 'GaMaGaragem\etapa1'
$dados = Join-Path $diretorio 'dados'
$chave = Join-Path $diretorio 'administracao.local'
$config = Join-Path $diretorio 'banco.properties'
$controle = Join-Path $Bin 'pg_ctl.exe'
if (-not (Test-Path $controle)) { throw 'Informe a pasta bin do PostgreSQL com -Bin.' }

if ($Parar) {
    & $controle -D $dados -m fast -w stop
    exit $LASTEXITCODE
}

[void][IO.Directory]::CreateDirectory($diretorio)
# Apenas uma preparação deste banco por vez.
$trava = [IO.File]::Open((Join-Path $diretorio 'preparacao.lock'), 'OpenOrCreate', 'ReadWrite', 'None')
$senhaAnterior = $env:PGPASSWORD
try {
    if (-not (Test-Path $chave)) {
        if (Test-Path (Join-Path $dados 'PG_VERSION')) { throw 'Credencial local ausente. Restaure administracao.local a partir da sua cópia.' }
        [IO.File]::WriteAllText($chave, [Guid]::NewGuid().ToString('N') + [Guid]::NewGuid().ToString('N'))
    }
    if (-not (Test-Path (Join-Path $dados 'PG_VERSION'))) {
        & (Join-Path $Bin 'initdb.exe') -D $dados -U gama_local -A scram-sha-256 "--pwfile=$chave" -E UTF8
        if ($LASTEXITCODE) { throw 'Falha ao inicializar o PostgreSQL local.' }
    }
    & $controle -D $dados status | Out-Null
    if ($LASTEXITCODE -ne 0) {
        & $controle -D $dados -l (Join-Path $diretorio 'postgres.log') -o '-p 55432 -h 127.0.0.1' -w start
        if ($LASTEXITCODE) { throw "Falha ao iniciar. Consulte $diretorio\postgres.log." }
    }
    if (-not (Test-Path $config)) {
        $senhaApp = [Guid]::NewGuid().ToString('N') + [Guid]::NewGuid().ToString('N')
        [IO.File]::WriteAllText($config, "GAMA_DB_SENHA=$senhaApp")
    }
    $senhaApp = (Get-Content -LiteralPath $config -Raw).Trim() -replace '^GAMA_DB_SENHA=', ''
    if ($senhaApp -notmatch '^[0-9a-f]{64}$') { throw 'Arquivo de credencial local inválido.' }
    $env:PGPASSWORD = (Get-Content -LiteralPath $chave -Raw).Trim()
    $sql = @"
SELECT 'CREATE ROLE gama_app LOGIN PASSWORD ''$senhaApp''' WHERE NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'gama_app')
\gexec
SELECT 'CREATE DATABASE gama_garagem OWNER gama_app' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'gama_garagem')
\gexec
SELECT 'CREATE DATABASE gama_teste OWNER gama_app' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'gama_teste')
\gexec
"@
    $sql | & (Join-Path $Bin 'psql.exe') -X -w -q -v ON_ERROR_STOP=1 -h 127.0.0.1 -p 55432 -U gama_local -d postgres
    if ($LASTEXITCODE) { throw 'Falha ao preparar os bancos da aplicação e de testes.' }
    Write-Output 'PostgreSQL pronto em 127.0.0.1:55432. Bancos gama_garagem e gama_teste disponíveis.'
} finally {
    $env:PGPASSWORD = $senhaAnterior
    $trava.Dispose()
}
