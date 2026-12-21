# Inicia la aplicacion JavaFX desde la raiz del proyecto.
# Uso: ./scripts/ejecutar.ps1
$ErrorActionPreference = 'Stop'
$raizProyecto = Split-Path -Parent $PSScriptRoot

Push-Location $raizProyecto
try {
    & mvn -q javafx:run
    exit $LASTEXITCODE
} finally {
    Pop-Location
}
