# Sobe todo o CarsHub no Docker (rebuild de back e front) e abre o navegador
# quando o frontend e o backend estiverem respondendo.
# Uso: powershell -ExecutionPolicy Bypass -File .\iniciar.ps1

$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

# --build: sempre recompila as imagens, para o container não ficar com código antigo.
# --wait: só retorna quando os containers estão rodando (e o frontend saudável).
docker compose up -d --build --wait
if ($LASTEXITCODE -ne 0) { throw "docker compose falhou (codigo $LASTEXITCODE)." }

# O Spring Boot leva alguns segundos para subir depois do container iniciar.
# Qualquer resposta HTTP (inclusive 401) significa que a API já está no ar.
Write-Host 'Aguardando o backend em http://localhost:8080 ...'
$limite = (Get-Date).AddMinutes(3)
while ($true) {
    try {
        Invoke-WebRequest -Uri 'http://localhost:8080/api/carshub' -UseBasicParsing -TimeoutSec 3 | Out-Null
        break
    } catch {
        if ($_.Exception.Response) { break }  # respondeu com erro HTTP = está no ar
        if ((Get-Date) -gt $limite) { throw 'Backend nao respondeu em 3 minutos. Veja: docker compose logs backend' }
        Start-Sleep -Seconds 2
    }
}

# Endereço para abrir no celular (mesma rede Wi-Fi): IP do computador na rede local.
$ips = Get-NetIPAddress -AddressFamily IPv4 -ErrorAction SilentlyContinue |
    Where-Object { $_.IPAddress -notlike '127.*' -and $_.IPAddress -notlike '169.254.*' -and $_.InterfaceAlias -notmatch 'vEthernet|WSL|Loopback|Docker' } |
    Select-Object -ExpandProperty IPAddress
foreach ($ip in $ips) { Write-Host "No celular (mesma rede Wi-Fi): http://${ip}:5173" }

Write-Host 'CarsHub no ar. Abrindo http://localhost:5173'
Start-Process 'http://localhost:5173'
