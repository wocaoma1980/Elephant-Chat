<#
.SYNOPSIS
  Run Spring Boot on the host while Docker runs everything else.

.DESCRIPTION
  Prerequisite: start Docker **without** the Spring container, e.g.
    .\deploy\up.ps1 -Env dev -WithoutSpring
  or
    .\deploy\up.ps1 -Env dev -LocalSpring

  Loads secrets from `deploy/env/<StackEnv>.env`, forces DB/Redis/Cassandra/RocketMQ/MinIO to `127.0.0.1` (and published ports), then `mvnw spring-boot:run` in `chat-java/`.

.PARAMETER StackEnv
  Must match the `-Env` value used with `up.ps1` (same `deploy/env/<name>.env`).

.EXAMPLE
  .\deploy\run-spring-local.ps1 -StackEnv dev

.EXAMPLE
  .\deploy\run-spring-local.ps1 -StackEnv dev -ExportLaunchEnv

  Refreshes deploy/env/.vscode-spring-launch.<StackEnv>.env for VS Code Java debug (see .vscode/launch.json).
#>
param(
  [Parameter(Mandatory = $false)]
  [ValidatePattern("^[A-Za-z0-9._-]+$")]
  [Alias("Env")]
  [string]$StackEnv = "dev",

  # Write deploy/env/.vscode-spring-launch.<StackEnv>.env and exit (for VS Code Java debug envFile).
  [switch]$ExportLaunchEnv,

  [string]$LaunchEnvPath = ""
)

$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot
$stackEnvFile = Join-Path $PSScriptRoot ("env/$StackEnv.env")
$overlayFile = Join-Path $PSScriptRoot "env/local-spring-host.env"

if (-not (Test-Path $stackEnvFile)) {
  throw "Missing env file: $stackEnvFile. Use the same name as for Docker (e.g. -StackEnv dev)."
}

function Import-DotEnv {
  param([string]$Path)
  Get-Content -LiteralPath $Path -Encoding UTF8 | ForEach-Object {
    $line = $_.Trim()
    if ($line -eq "" -or $line.StartsWith("#")) {
      return
    }
    $eq = $line.IndexOf("=")
    if ($eq -lt 1) {
      return
    }
    $key = $line.Substring(0, $eq).Trim()
    $val = $line.Substring($eq + 1).Trim()
    Set-Item -Path "Env:$key" -Value $val
  }
}

# Secrets + shared values from the same file Docker Compose uses
Import-DotEnv $stackEnvFile

# Spring on host → Docker services via published ports on localhost
Set-Item Env:DB_HOST            "127.0.0.1"
Set-Item Env:DB_PORT            "3306"
Set-Item Env:DB_USER            $env:MYSQL_USER
Set-Item Env:DB_PASSWORD        $env:MYSQL_PASSWORD
Set-Item Env:DB_NAME            $env:MYSQL_DATABASE

Set-Item Env:REDIS_HOST         "127.0.0.1"
Set-Item Env:REDIS_PORT         "6379"
Set-Item Env:REDIS_PASSWORD     $env:REDIS_PASSWORD
if (-not $env:REDIS_DB) { Set-Item Env:REDIS_DB "8" }
if (-not $env:REDIS_TIMEOUT) { Set-Item Env:REDIS_TIMEOUT "2000" }

Set-Item Env:CASSANDRA_HOST     "127.0.0.1"
Set-Item Env:CASSANDRA_PORT     "9042"
if (-not $env:CASSANDRA_DC) { Set-Item Env:CASSANDRA_DC "datacenter1" }
if (-not $env:CASSANDRA_KEYSPACE) { Set-Item Env:CASSANDRA_KEYSPACE "chat" }
if (-not $env:CASSANDRA_USER) { Set-Item Env:CASSANDRA_USER "cassandra" }
if (-not $env:CASSANDRA_PASS) { Set-Item Env:CASSANDRA_PASS "cassandra" }

Set-Item Env:ROCKETMQ_NAME_SERVER "127.0.0.1:9876"

Set-Item Env:MINIO_ENDPOINT     "http://127.0.0.1:9000"
Set-Item Env:MINIO_ACCESS_KEY   $env:MINIO_ROOT_USER
Set-Item Env:MINIO_SECRET_KEY   $env:MINIO_ROOT_PASSWORD

Set-Item Env:GEO_HOST           "127.0.0.1"
Set-Item Env:GEO_PORT           "4545"

Set-Item Env:CENTRIFUGE_SOCKET_URL          "ws://127.0.0.1:8865/connection/websocket"
Set-Item Env:CENTRIFUGE_BROWSER_SOCKET_URL   "ws://127.0.0.1:8865/connection/websocket"
Set-Item Env:APP_API_BASE                    "http://127.0.0.1:8866"

if (-not $env:JAVA_TOOL_OPTIONS) {
  Set-Item Env:JAVA_TOOL_OPTIONS "-Drocketmq.client.logRoot=/tmp/rocketmqlogs"
}

if (Test-Path $overlayFile) {
  Import-DotEnv $overlayFile
}

function Get-KeysFromOverlay {
  param([string]$Path)
  if (-not (Test-Path $Path)) { return @() }
  $keys = [System.Collections.Generic.List[string]]::new()
  Get-Content -LiteralPath $Path -Encoding UTF8 | ForEach-Object {
    $line = $_.Trim()
    if ($line -eq "" -or $line.StartsWith("#")) { return }
    $eq = $line.IndexOf("=")
    if ($eq -lt 1) { return }
    $keys.Add($line.Substring(0, $eq).Trim())
  }
  return $keys
}

function Format-DotEnvValue {
  param([string]$Value)
  if ($null -eq $Value) { return "" }
  if ($Value -match '[\r\n]' -or $Value.Contains('"')) {
    return '"' + ($Value -replace '\\', '\\\\' -replace '"', '\"') + '"'
  }
  if ($Value.Contains(" ") -or $Value.Contains("#") -or $Value.StartsWith("=")) {
    return '"' + $Value + '"'
  }
  return $Value
}

if ($ExportLaunchEnv) {
  if ([string]::IsNullOrWhiteSpace($LaunchEnvPath)) {
    $LaunchEnvPath = Join-Path $PSScriptRoot "env/.vscode-spring-launch.$StackEnv.env"
  }
  $baseKeys = @(
    "DB_HOST", "DB_PORT", "DB_USER", "DB_PASSWORD", "DB_NAME",
    "REDIS_HOST", "REDIS_PORT", "REDIS_PASSWORD", "REDIS_DB", "REDIS_TIMEOUT",
    "CASSANDRA_HOST", "CASSANDRA_PORT", "CASSANDRA_DC", "CASSANDRA_KEYSPACE", "CASSANDRA_USER", "CASSANDRA_PASS",
    "ROCKETMQ_NAME_SERVER", "MINIO_ENDPOINT", "MINIO_ACCESS_KEY", "MINIO_SECRET_KEY",
    "GEO_HOST", "GEO_PORT",
    "CENTRIFUGE_SOCKET_URL", "CENTRIFUGE_BROWSER_SOCKET_URL", "APP_API_BASE",
    "JAVA_TOOL_OPTIONS", "SERVER_PORT"
  )
  $allKeys = ($baseKeys + @(Get-KeysFromOverlay $overlayFile)) | Select-Object -Unique
  $lines = [System.Collections.Generic.List[string]]::new()
  foreach ($k in $allKeys) {
    $v = [Environment]::GetEnvironmentVariable($k, "Process")
    if ($null -eq $v -or $v -eq "") { continue }
    $lines.Add("$k=$(Format-DotEnvValue $v)")
  }
  $dir = Split-Path -Parent $LaunchEnvPath
  if ($dir -and -not (Test-Path $dir)) {
    New-Item -ItemType Directory -Path $dir -Force | Out-Null
  }
  $utf8NoBom = New-Object System.Text.UTF8Encoding $false
  [System.IO.File]::WriteAllLines($LaunchEnvPath, $lines.ToArray(), $utf8NoBom)
  Write-Host ""
  Write-Host "VS Code Java debug env file written:" -ForegroundColor Green
  Write-Host "  $LaunchEnvPath"
  Write-Host ""
  Write-Host "In VS Code, pick a Spring launch config that uses envFile pointing at this file (see .vscode\launch.json)." -ForegroundColor White
  Write-Host ""
  exit 0
}

$chatJava = Join-Path $projectRoot "chat-java"
if (-not (Test-Path $chatJava)) {
  throw "Missing chat-java folder: $chatJava"
}

Write-Host ""
Write-Host "=== Run Spring Boot on your machine ===" -ForegroundColor Cyan
Write-Host ""
Write-Host "This script connects Spring to MySQL, Redis, Cassandra, RocketMQ, etc. running in Docker on localhost." -ForegroundColor White
Write-Host ""
Write-Host "Before you continue, make sure:" -ForegroundColor Yellow
Write-Host "  1. Docker is already up for the same profile, without the Spring container."
Write-Host "     Example:  .\deploy\up.ps1 -Env $StackEnv -WithoutSpring"
Write-Host "     (or -LocalSpring — same thing.)"
Write-Host "  2. The profile name matches: you used -Env $StackEnv with up.ps1 and -StackEnv $StackEnv here."
Write-Host ""
Write-Host "Settings loaded from" -ForegroundColor White
Write-Host "  Shared env (same as Docker): $stackEnvFile"
Write-Host "  Optional extra overrides   : $overlayFile  (only if this file exists)"
Write-Host "  Maven / Spring runs in     : $chatJava"
Write-Host ""
Write-Host "Starting Maven (spring-boot:run)…" -ForegroundColor Green
Write-Host ""

Set-Location $chatJava
$mvnwCmd = Join-Path $chatJava "mvnw.cmd"
$mvnwSh = Join-Path $chatJava "mvnw"
if (Test-Path $mvnwCmd) {
  & $mvnwCmd @("spring-boot:run")
} elseif (Test-Path $mvnwSh) {
  & bash $mvnwSh @("spring-boot:run")
} else {
  throw "No Maven wrapper found in chat-java (mvnw.cmd or mvnw)."
}
