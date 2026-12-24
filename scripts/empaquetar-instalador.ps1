# Construye el instalador de Windows de Cosecha al Límite.
# Requiere JDK 21 con jpackage/jlink, Maven y WiX Toolset 3.x disponible.
# Uso: ./scripts/empaquetar-instalador.ps1
$ErrorActionPreference = 'Stop'
$raizProyecto = Split-Path -Parent $PSScriptRoot
Push-Location $raizProyecto
try {
    foreach ($herramienta in @('mvn', 'jpackage', 'candle', 'light')) {
        if (-not (Get-Command $herramienta -ErrorAction SilentlyContinue)) {
            throw "No se encontro '$herramienta' en PATH. Se necesita JDK 21, Maven y WiX Toolset 3.x."
        }
    }

    [xml]$pom = Get-Content -LiteralPath 'pom.xml' -Raw
    $version = [string]$pom.project.version
    $nombreJar = "cosecha-al-limite-$version.jar"
    $nombreProducto = 'Cosecha al Limite'
    $stage = Join-Path $raizProyecto 'target\jpackage-input'
    $salidaInstalador = Join-Path $raizProyecto 'target\instalador'
    $publicacion = Join-Path $raizProyecto 'target\publicacion'

    Write-Host "1/3 Compilando y empaquetando JAR autocontenido v$version..." -ForegroundColor DarkGreen
    & mvn -q clean package
    if ($LASTEXITCODE -ne 0) { throw 'Fallo la compilacion o las pruebas.' }

    $jar = Join-Path $raizProyecto "target\$nombreJar"
    if (-not (Test-Path -LiteralPath $jar)) { throw "No se genero el JAR esperado: $jar" }

    foreach ($carpeta in @($stage, $salidaInstalador, $publicacion)) {
        if (Test-Path -LiteralPath $carpeta) { Remove-Item -LiteralPath $carpeta -Recurse -Force }
        New-Item -Path $carpeta -ItemType Directory -Force | Out-Null
    }
    Copy-Item -LiteralPath $jar -Destination $stage

    Write-Host '2/3 Generando instalador Windows con jpackage...' -ForegroundColor DarkGreen
    & jpackage `
        --type exe `
        --name $nombreProducto `
        --app-version $version `
        --vendor 'Marcos Moreira' `
        --copyright 'Copyright (c) 2026 Marcos Moreira' `
        --description 'Juego de reflejos para cosechar manzanas antes de que caigan' `
        --win-dir-chooser `
        --win-menu `
        --win-menu-group 'Cosecha al Limite' `
        --win-shortcut `
        --win-per-user-install `
        --win-upgrade-uuid '9e7ab249-3f76-4fbc-bb45-b68e33a7eb08' `
        --icon (Join-Path $raizProyecto 'docs\assets\icono-cosecha-al-limite.ico') `
        --input $stage `
        --main-jar $nombreJar `
        --main-class 'com.mmdev.cosecha.LanzadorEscritorio' `
        --dest $salidaInstalador `
        --add-modules 'java.base,java.desktop,java.logging,java.prefs,java.xml,jdk.unsupported' `
        --java-options '-Dfile.encoding=UTF-8'
    if ($LASTEXITCODE -ne 0) { throw 'jpackage no pudo generar el instalador.' }

    Write-Host '3/3 Preparando artefacto de publicacion y huella SHA-256...' -ForegroundColor DarkGreen
    $generado = Join-Path $salidaInstalador "$nombreProducto-$version.exe"
    if (-not (Test-Path -LiteralPath $generado)) { throw "No se encontro el instalador generado: $generado" }
    $destino = Join-Path $publicacion "CosechaAlLimite-Setup-$version.exe"
    Copy-Item -LiteralPath $generado -Destination $destino
    $hash = (Get-FileHash -LiteralPath $destino -Algorithm SHA256).Hash.ToLowerInvariant()
    "SHA256 (CosechaAlLimite-Setup-$version.exe) = $hash" | Set-Content -LiteralPath (Join-Path $publicacion 'SHA256SUMS.txt') -Encoding ascii

    Write-Host "Instalador listo: $destino" -ForegroundColor Green
    Write-Host "SHA-256: $hash"
} finally {
    Pop-Location
}
