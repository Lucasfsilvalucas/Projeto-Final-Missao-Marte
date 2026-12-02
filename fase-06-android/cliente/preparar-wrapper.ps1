$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$destino = Join-Path $PSScriptRoot 'gradle\wrapper\gradle-wrapper.jar'
if (!(Test-Path $destino)) {
    Invoke-WebRequest -Uri 'https://raw.githubusercontent.com/gradle/gradle/v8.7.0/gradle/wrapper/gradle-wrapper.jar' -OutFile $destino
}
Write-Host 'Wrapper preparado. Abra a pasta cliente no Android Studio.'
