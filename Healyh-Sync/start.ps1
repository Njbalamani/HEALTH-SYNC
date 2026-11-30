param([switch]$NoStart)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location -LiteralPath $root

function New-Base64Secret {
    param([int]$ByteCount)
    $bytes = New-Object byte[] $ByteCount
    $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    try {
        $rng.GetBytes($bytes)
    } finally {
        $rng.Dispose()
    }
    [Convert]::ToBase64String($bytes)
}

function ConvertTo-Base64Url {
    param([string]$Value)
    $Value.Replace('+', '-').Replace('/', '_').TrimEnd('=')
}

function Get-EnvValue {
    param([string]$Key)
    $prefix = $Key + '='
    $line = $script:envLines | Where-Object { $_.StartsWith($prefix) } | Select-Object -First 1
    if ($null -eq $line) {
        return $null
    }
    return $line.Substring($prefix.Length)
}

function Set-EnvValue {
    param([string]$Key, [string]$Value)
    $prefix = $Key + '='
    for ($i = 0; $i -lt $script:envLines.Count; $i++) {
        if ($script:envLines[$i].StartsWith($prefix)) {
            $script:envLines[$i] = $prefix + $Value
            return
        }
    }
    $script:envLines += $prefix + $Value
}

function Set-GeneratedValue {
    param([string]$Key, [string]$Value)
    $current = Get-EnvValue -Key $Key
    if ($null -eq $current -or $current.StartsWith('replace-with-')) {
        Set-EnvValue -Key $Key -Value $Value
    }
}

$envPath = Join-Path $root '.env'
$examplePath = Join-Path $root '.env.example'

if (-not (Test-Path -LiteralPath $envPath)) {
    if (-not (Test-Path -LiteralPath $examplePath)) {
        throw 'Missing .env.example; cannot create .env.'
    }
    Copy-Item -LiteralPath $examplePath -Destination $envPath
    Write-Host 'Created .env from .env.example.'
}

$script:envLines = @(Get-Content -LiteralPath $envPath)

$databasePassword = ConvertTo-Base64Url -Value (New-Base64Secret -ByteCount 32)
$pgAdminPassword = ConvertTo-Base64Url -Value (New-Base64Secret -ByteCount 24)
$adminPassword = ConvertTo-Base64Url -Value (New-Base64Secret -ByteCount 24)

$postgresPassword = Get-EnvValue -Key 'POSTGRES_PASSWORD'
$springPassword = Get-EnvValue -Key 'SPRING_DATASOURCE_PASSWORD'
if ($postgresPassword -like 'replace-with-*' -and $springPassword -notlike 'replace-with-*') {
    $databasePassword = $springPassword
} elseif ($springPassword -like 'replace-with-*' -and $postgresPassword -notlike 'replace-with-*') {
    $databasePassword = $postgresPassword
}

Set-GeneratedValue -Key 'POSTGRES_PASSWORD' -Value $databasePassword
Set-GeneratedValue -Key 'SPRING_DATASOURCE_PASSWORD' -Value $databasePassword
Set-GeneratedValue -Key 'JWT_SECRET' -Value (New-Base64Secret -ByteCount 48)
Set-GeneratedValue -Key 'JWT_REFRESH_SECRET' -Value (New-Base64Secret -ByteCount 48)
Set-GeneratedValue -Key 'HEALTHSYNC_ENCRYPTION_KEY' -Value (New-Base64Secret -ByteCount 32)
Set-GeneratedValue -Key 'HEALTHSYNC_ADMIN_PASSWORD' -Value $adminPassword
Set-GeneratedValue -Key 'PGADMIN_DEFAULT_PASSWORD' -Value $pgAdminPassword

[System.IO.File]::WriteAllLines($envPath, [string[]]$script:envLines, (New-Object System.Text.UTF8Encoding($false)))

$encryptionKey = Get-EnvValue -Key 'HEALTHSYNC_ENCRYPTION_KEY'
try {
    if ([Convert]::FromBase64String($encryptionKey).Length -ne 32) {
        Write-Warning 'HEALTHSYNC_ENCRYPTION_KEY must decode to exactly 32 bytes.'
    }
} catch {
    Write-Warning 'HEALTHSYNC_ENCRYPTION_KEY is not valid base64.'
}

$adminEmail = Get-EnvValue -Key 'HEALTHSYNC_ADMIN_EMAIL'
if ($adminEmail -eq 'admin@example.invalid') {
    Write-Warning 'Set HEALTHSYNC_ADMIN_EMAIL to a real development administrator address in .env.'
}

Write-Warning 'Generated secrets are development-only. Use a secrets manager and newly generated values for any shared or production environment.'

if ($NoStart) {
    Write-Host 'Environment prepared. Containers were not started.'
    exit 0
}

docker compose up -d --build
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}
docker compose ps
