# Genera informe-prac1c.pdf a partir de informe-prac1c.html amb Chrome (o Edge) sense finestra.
# Ús (des de la carpeta del repositori):  powershell -ExecutionPolicy Bypass -File informe\genera-pdf.ps1
# Les captures van a informe\captures\prova-01.png ... prova-23.png.

$dir  = Split-Path -Parent $MyInvocation.MyCommand.Path
$html = Join-Path $dir 'informe-prac1c.html'
$pdf  = Join-Path $dir 'informe-prac1c.pdf'

$candidats = @(
    "$env:ProgramFiles\Google\Chrome\Application\chrome.exe",
    "${env:ProgramFiles(x86)}\Google\Chrome\Application\chrome.exe",
    "$env:LOCALAPPDATA\Google\Chrome\Application\chrome.exe",
    "${env:ProgramFiles(x86)}\Microsoft\Edge\Application\msedge.exe",
    "$env:ProgramFiles\Microsoft\Edge\Application\msedge.exe"
)
$navegador = $candidats | Where-Object { Test-Path $_ } | Select-Object -First 1
if (-not $navegador) { Write-Error 'No he trobat Chrome ni Edge.'; exit 1 }

$url = 'file:///' + ($html -replace '\\', '/')
$perfil = Join-Path $env:TEMP 'informe-prac1c-chrome'
& $navegador --headless=new --disable-gpu --no-first-run --user-data-dir="$perfil" `
    --no-pdf-header-footer --virtual-time-budget=5000 --print-to-pdf="$pdf" $url | Out-Null
Start-Sleep -Seconds 1
if (Test-Path $pdf) { Write-Host "PDF generat: $pdf" } else { Write-Error 'No s''ha pogut generar el PDF.'; exit 1 }
