# Ejecuta la suite de pruebas de dominio y aplicacion sin abrir JavaFX.
# Uso: ./scripts/verificar.ps1
$ErrorActionPreference = 'Stop'
$raizProyecto = Split-Path -Parent $PSScriptRoot

Push-Location $raizProyecto
try {
    Write-Host 'Cosecha al Limite - verificando con Maven...' -ForegroundColor DarkGreen
    & mvn test
    if ($LASTEXITCODE -ne 0) {
        Write-Host 'La verificacion fallo. Revisa la salida de Maven.' -ForegroundColor Red
        exit $LASTEXITCODE
    }
    Write-Host 'Verificacion completada: pruebas en verde.' -ForegroundColor Green
} finally {
    Pop-Location
}
