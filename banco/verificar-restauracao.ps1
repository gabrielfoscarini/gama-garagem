param([string]$Bin = 'C:\Program Files\PostgreSQL\18\bin')

$ErrorActionPreference = 'Stop'
$origem = 'gama_garagem'
$sufixo = [Guid]::NewGuid().ToString('N')
$destino = "gama_restauro_$sufixo"
$pasta = Join-Path $env:LOCALAPPDATA 'GaMaGaragem\etapa1'
$arquivo = Join-Path $pasta "verificacao-$sufixo.dump"
$conexao = @('-h', '127.0.0.1', '-p', '55432', '-U', 'gama_local', '-w')
$anterior = $env:PGPASSWORD
$criado = $false

function Conferir-Tabelas([string]$Banco) {
    # Compara cada linha, inclusive as imagens, sem exibir os registros.
    $consulta = @"
SELECT format(
    'SELECT %L, count(*), md5(coalesce(string_agg(h, '''' ORDER BY h), '''')) FROM (SELECT md5(to_jsonb(t)::text) AS h FROM %I.%I t) AS linhas',
    schemaname || '.' || tablename, schemaname, tablename)
FROM pg_tables WHERE schemaname NOT IN ('pg_catalog', 'information_schema')
ORDER BY schemaname, tablename
\gexec
SELECT schemaname, sequencename, last_value FROM pg_sequences ORDER BY schemaname, sequencename;
"@
    $resultado = $consulta | & (Join-Path $Bin 'psql.exe') @conexao -X -Atq -v ON_ERROR_STOP=1 -d $Banco
    if ($LASTEXITCODE) { throw "Falha ao conferir o banco $Banco." }
    return $resultado
}

try {
    $env:PGPASSWORD = (Get-Content -LiteralPath (Join-Path $pasta 'administracao.local') -Raw).Trim()
    & (Join-Path $Bin 'pg_dump.exe') @conexao -Fc -f $arquivo $origem
    if ($LASTEXITCODE) { throw 'Falha ao gerar o backup.' }
    & (Join-Path $Bin 'createdb.exe') @conexao -O gama_app -T template0 $destino
    if ($LASTEXITCODE) { throw 'Falha ao criar o banco temporário.' }
    $criado = $true
    & (Join-Path $Bin 'pg_restore.exe') @conexao --exit-on-error --single-transaction -d $destino $arquivo
    if ($LASTEXITCODE) { throw 'Falha ao restaurar o backup.' }
    $originais = @(Conferir-Tabelas $origem)
    $restaurados = @(Conferir-Tabelas $destino)
    if (!$originais.Count -or (Compare-Object $originais $restaurados)) {
        throw 'A conferência encontrou diferenças. Repita durante uma pausa nas gravações.'
    }
    Write-Output "Restauração conferida em banco temporário. $($restaurados.Count) resumos de tabelas e sequências coincidem."
} finally {
    try {
        if ($criado) {
            & (Join-Path $Bin 'dropdb.exe') @conexao $destino
            if ($LASTEXITCODE) { throw "Falha ao remover o banco temporário $destino." }
        }
    } finally {
        $env:PGPASSWORD = $anterior
        if (Test-Path -LiteralPath $arquivo) { Remove-Item -LiteralPath $arquivo }
    }
}
