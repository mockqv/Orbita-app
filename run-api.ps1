# ============================================================
# Órbita — inicia a API REST de forma confiável neste ambiente.
#
# Resolve 3 armadilhas descobertas nesta máquina:
#  1) O JDK 25 tem o AF_UNIX/PipeImpl quebrado -> o Tomcat não sobe.
#     => rodamos no JDK 21 (LTS).
#  2) Mesmo no JDK 21, o socket AF_UNIX do seletor NIO precisa de um
#     diretório curto/válido => -Djdk.net.unixdomain.tmpdir=C:\orbita-tmp
#  3) O WSL desliga por ociosidade e derruba o Docker/Oracle => mantemos
#     um processo "keepalive" e a política de restart no container.
#
# Uso:  powershell -ExecutionPolicy Bypass -File run-api.ps1
# ============================================================
$ErrorActionPreference = 'Stop'

# --- 1) JDK 21 ---
$jdk = Get-ChildItem 'C:\Program Files\Eclipse Adoptium' -Directory -ErrorAction SilentlyContinue |
       Where-Object Name -like 'jdk-21*' | Select-Object -First 1
if (-not $jdk) { throw "JDK 21 não encontrado. Instale: winget install EclipseAdoptium.Temurin.21.JDK" }
$java = Join-Path $jdk.FullName 'bin\java.exe'

# --- 2) tmpdir curto para o AF_UNIX ---
New-Item -ItemType Directory -Force C:\orbita-tmp | Out-Null

# --- 3) Manter WSL + Oracle vivos ---
if ((Get-Process wsl -ErrorAction SilentlyContinue | Measure-Object).Count -eq 0) {
    Write-Host "Iniciando keepalive do WSL..."
    Start-Process -FilePath "wsl.exe" -ArgumentList "-d","Ubuntu","--exec","sleep","infinity" -WindowStyle Hidden
    Start-Sleep -Seconds 3
}
wsl docker update --restart unless-stopped orbita-oracle | Out-Null
wsl docker start orbita-oracle | Out-Null
Write-Host "Aguardando o Oracle ficar pronto..."
for ($i = 0; $i -lt 40; $i++) {
    if ((wsl docker logs orbita-oracle 2>&1) -match 'DATABASE IS READY TO USE!') { break }
    Start-Sleep -Seconds 3
}

# --- Sobe a API (porta 8090) ---
# Roda a partir de backend/ para o Config achar config/orbita.properties.
Set-Location (Join-Path $PSScriptRoot 'backend')
Write-Host "Iniciando a API Órbita em http://localhost:8090 ..." -ForegroundColor Green
& $java "-Djdk.net.unixdomain.tmpdir=C:\orbita-tmp" -jar "target\orbita.jar"
