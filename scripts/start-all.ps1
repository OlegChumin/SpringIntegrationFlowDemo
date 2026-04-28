param(
    [switch]$SkipDocker
)

$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
$gradlew = Join-Path $root "gradlew.bat"

$apps = @(
    @{ Name = "admin-server"; Module = ":apps:admin-server:bootRun"; Port = 8090 },
    @{ Name = "demo-basic-flow"; Module = ":apps:demo-basic-flow:bootRun"; Port = 8081 },
    @{ Name = "demo-patterns"; Module = ":apps:demo-patterns:bootRun"; Port = 8082 },
    @{ Name = "inventory-service"; Module = ":apps:inventory-service:bootRun"; Port = 8084 },
    @{ Name = "payment-service"; Module = ":apps:payment-service:bootRun"; Port = 8085 },
    @{ Name = "shipping-service"; Module = ":apps:shipping-service:bootRun"; Port = 8086 },
    @{ Name = "notification-service"; Module = ":apps:notification-service:bootRun"; Port = 8087 },
    @{ Name = "order-orchestrator"; Module = ":apps:order-orchestrator:bootRun"; Port = 8083 }
)

$uiUrls = @(
    "http://localhost:8090/applications",
    "http://localhost:15672",
    "http://localhost:8081/swagger-ui.html",
    "http://localhost:8082/swagger-ui.html",
    "http://localhost:8083/swagger-ui.html",
    "http://localhost:8084/swagger-ui.html",
    "http://localhost:8085/swagger-ui.html",
    "http://localhost:8086/swagger-ui.html",
    "http://localhost:8087/swagger-ui.html"
)

function Test-PortOpen {
    param([int]$Port)

    try {
        $connection = Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction Stop
        return $null -ne $connection
    }
    catch {
        return $false
    }
}

function Start-GradleApp {
    param(
        [string]$Name,
        [string]$Module,
        [int]$Port
    )

    if (Test-PortOpen -Port $Port) {
        Write-Host "Skipping $Name because port $Port is already in use."
        return
    }

    Write-Host "Starting $Name on port $Port..."
    Start-Process powershell.exe `
        -ArgumentList @(
            "-NoExit",
            "-ExecutionPolicy", "Bypass",
            "-Command", "Set-Location '$root'; & '$gradlew' $Module"
        ) `
        -WorkingDirectory $root `
        -WindowStyle Minimized | Out-Null
}

if (-not $SkipDocker) {
    Write-Host "Starting RabbitMQ via docker compose..."
    Set-Location $root
    docker compose up -d | Out-Host
}

foreach ($app in $apps) {
    Start-GradleApp -Name $app.Name -Module $app.Module -Port $app.Port
    Start-Sleep -Seconds 2
}

Write-Host "Waiting for applications to initialize before opening UIs..."
Start-Sleep -Seconds 20

foreach ($url in $uiUrls) {
    Start-Process $url
}

Write-Host "All start commands were sent."
