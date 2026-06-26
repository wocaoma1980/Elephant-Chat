<#
.SYNOPSIS
  Start the Docker stack (infra, gateway, Go, frontend, nginx; Spring optional).

.DESCRIPTION
  Two common modes - pick ONE (do not run Spring in Docker and on the host at once; port 22599):

  - Full Docker (default): includes the Spring container (`spring-app`).
  - IDE Spring: omit the Spring container; use `.\deploy\run-spring-local.ps1 -StackEnv <same Env>` so the JVM uses `127.0.0.1` for MySQL, Redis, Cassandra, RocketMQ name server, etc.
    RocketMQ broker is wired for both (see `docker/rocketmq/broker.conf` and published port 10911).

.PARAMETER Env
  Name of `deploy/env/<Env>.env` (default: dev).

.PARAMETER WithoutSpring
  Do not start `compose_spring.yml`. Same as -LocalSpring.

.PARAMETER LocalSpring
  Alias for -WithoutSpring (run Spring in your IDE / local JVM).

.EXAMPLE
  .\deploy\up.ps1 -Env dev
  Full stack including Spring in Docker.

.EXAMPLE
  .\deploy\up.ps1 -Env dev -LocalSpring; .\deploy\run-spring-local.ps1 -StackEnv dev

  Everything in Docker except Spring; Spring on the host.
#>
param(
  [Parameter(Mandatory = $false)]
  [ValidatePattern("^[A-Za-z0-9._-]+$")]
  [string]$Env = "dev",

  # Start Redis, MySQL, Cassandra, RocketMQ, MinIO, Go services, frontend, nginx - omit the Spring container so you can run Spring in your IDE on the host.
  [Parameter(Mandatory = $false)]
  [Alias("LocalSpring")]
  [switch]$WithoutSpring
)

$ErrorActionPreference = "Stop"
$startedAt = Get-Date

$projectRoot = Split-Path -Parent $PSScriptRoot
$envFile = Join-Path $PSScriptRoot ("env/$Env.env")
$composeFiles = @(
  (Join-Path $projectRoot "docker/compose_infra.yml"),
  (Join-Path $projectRoot "docker/compose_gateway.yml"),
  (Join-Path $projectRoot "docker/compose_go.yml"),
  (Join-Path $projectRoot "docker/compose_ipservice.yml")
)
if (-not $WithoutSpring) {
  $composeFiles += (Join-Path $projectRoot "docker/compose_spring.yml")
}
$composeFiles += @(
  (Join-Path $projectRoot "docker/compose_frontend.yml"),
  (Join-Path $projectRoot "docker/compose_nginx.yml"),
  (Join-Path $projectRoot "docker/compose_telegram_watcher.yml")
)

if (-not (Test-Path $envFile)) {
  throw "Missing env file: $envFile. Create it (deploy/env/<env>.env) before running."
}

if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
  throw "Docker CLI not found. Install Docker Desktop / Docker Engine and ensure 'docker' is on PATH."
}

foreach ($file in $composeFiles) {
  if (-not (Test-Path $file)) {
    throw "Missing compose file: $file"
  }
}

Write-Host ""
Write-Host "=== Start Elephant-Chat stack ===" -ForegroundColor Cyan
Write-Host ""
Write-Host "Configuration" -ForegroundColor White
Write-Host "  Profile (env name)     : $Env   (uses deploy\env\$($Env).env)"
if ($WithoutSpring) {
  Write-Host "  Spring Boot            : not in Docker - run it on your PC with deploy\run-spring-local.ps1"
} else {
  Write-Host "  Spring Boot            : included as a Docker container"
}
Write-Host "  Secrets / settings file: $envFile"
Write-Host "  Repository root        : $projectRoot"
Write-Host ""
Write-Host "Docker will load these compose files:" -ForegroundColor White
foreach ($file in $composeFiles) {
  Write-Host "  - $file"
}
Write-Host ""
Write-Host "[1/3] Prerequisites OK (Docker found, files present)." -ForegroundColor Green
Write-Host "[2/3] Starting containers (images build on first run - may take a few minutes)..." -ForegroundColor Yellow

$dockerComposeArgs = @("compose", "--env-file", $envFile)
foreach ($file in $composeFiles) {
  $dockerComposeArgs += @("-f", $file)
}
$dockerComposeArgs += @("up", "-d", "--build")

& docker @dockerComposeArgs

if ($LASTEXITCODE -ne 0) {
  $elapsedSec = [Math]::Round(((Get-Date) - $startedAt).TotalSeconds, 1)
  Write-Host ""
  Write-Host "[3/3] Something went wrong - the stack did not finish starting." -ForegroundColor Red
  Write-Host "Time before failure: $elapsedSec s"
  Write-Host ""
  Write-Host "What to do next:" -ForegroundColor Yellow
  Write-Host "  - Scroll up and read the red error lines from Docker."
  Write-Host "  - See which containers are running:  docker ps"
  Write-Host "  - View recent logs (same env file and compose files as this script):"
  Write-Host "      docker compose --env-file `"$envFile`" <your -f files...> logs --tail=100"
  Write-Host "    (Re-run this script's command and copy the -f arguments, or see RUN.md.)"
  throw "docker compose exited with code $LASTEXITCODE."
}

$psArgs = @("compose", "--env-file", $envFile)
foreach ($file in $composeFiles) {
  $psArgs += @("-f", $file)
}
$psArgs += @("ps")
& docker @psArgs

if ($LASTEXITCODE -ne 0) {
  throw "docker compose ps failed with exit code $LASTEXITCODE."
}

$elapsedSec = [Math]::Round(((Get-Date) - $startedAt).TotalSeconds, 1)
Write-Host ""
Write-Host "[3/3] Done - containers are up." -ForegroundColor Green
Write-Host "Profile '$Env' is running. Elapsed time: $elapsedSec s"
Write-Host ""
Write-Host "Open in your browser (default ports):" -ForegroundColor Cyan
Write-Host "  Main site (nginx)     http://localhost"
Write-Host "  Frontend only         http://localhost:9090"
Write-Host "  API gateway only      http://localhost:8866"
if (-not $WithoutSpring) {
  Write-Host "  Spring Boot (API)     http://127.0.0.1:22599"
} else {
  Write-Host ""
  Write-Host "  Spring Boot is not in Docker. Start it locally (same profile $Env):" -ForegroundColor Yellow
  Write-Host "    .\deploy\run-spring-local.ps1 -StackEnv $Env"
  Write-Host "  Then open: http://127.0.0.1:22599"
}
Write-Host ""
Write-Host "Tip: " -NoNewline -ForegroundColor Yellow
Write-Host 'Stop the stack with: docker compose ... down (same --env-file and -f files as this script; see RUN.md).'
Write-Host ""
