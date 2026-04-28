param(
    [switch]$SkipDocker
)

$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
$appPorts = @(8090, 8081, 8082, 8083, 8084, 8085, 8086, 8087)

function Get-ListeningProcessIds {
    param([int]$Port)

    try {
        return Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction Stop |
            Select-Object -ExpandProperty OwningProcess -Unique
    }
    catch {
        return @()
    }
}

function Stop-ApplicationProcess {
    param([int]$Port)

    $processIds = @(Get-ListeningProcessIds -Port $Port)

    if ($processIds.Count -eq 0) {
        Write-Host "Nothing is listening on port $Port."
        return
    }

    foreach ($processId in $processIds) {
        try {
            $process = Get-Process -Id $processId -ErrorAction Stop
            Write-Host "Stopping process $($process.ProcessName) (PID $processId) on port $Port..."
            Stop-Process -Id $processId -Force -ErrorAction Stop
        }
        catch {
            Write-Host "Process with PID $processId on port $Port was already stopped."
        }
    }
}

foreach ($port in $appPorts) {
    Stop-ApplicationProcess -Port $port
}

if (-not $SkipDocker) {
    Write-Host "Stopping docker compose services and removing containers..."
    Set-Location $root
    docker compose down --remove-orphans | Out-Host
}

Write-Host "All stop commands were sent."
