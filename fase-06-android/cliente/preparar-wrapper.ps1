$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$destino = Join-Path $PSScriptRoot 'gradle\wrapper\gradle-wrapper.jar'
if (!(Test-Path $destino)) {
    [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
    Invoke-WebRequest -UseBasicParsing -Uri 'https://raw.githubusercontent.com/gradle/gradle/v8.7.0/gradle/wrapper/gradle-wrapper.jar' -OutFile $destino
}
Write-Host 'Gradle Wrapper preparado.'
