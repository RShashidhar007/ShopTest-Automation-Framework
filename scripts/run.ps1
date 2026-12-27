[CmdletBinding()]
param(
    [ValidateSet('smoke','sanity','regression','login','inventory','cart','checkout','navigation','e2e')]
    [string]$Suite = 'smoke',
    [ValidateSet('sauce','local')][string]$Target = 'sauce',
    [ValidateSet('chrome','firefox','edge')][string]$Browser = 'chrome',
    [ValidateRange(1,64)][int]$Threads = 1,
    [switch]$Headed,
    [switch]$Evidence
)

$ErrorActionPreference = 'Stop'
Push-Location (Split-Path $PSScriptRoot -Parent)
try {
    $headless = (-not $Headed).ToString().ToLowerInvariant()
    $capture = $Evidence.IsPresent.ToString().ToLowerInvariant()
    & .\mvnw.cmd clean test "-Dsuite=src/test/resources/suites/$Suite.xml" "-Denv=$Target" `
        "-Dbrowser=$Browser" "-Dthreads=$Threads" "-Dheadless=$headless" "-Devidence=$capture"
    $result = $LASTEXITCODE
    if (Test-Path 'target/allure-results/*-result.json') {
        & .\mvnw.cmd allure:report
        if ($result -eq 0) { $result = $LASTEXITCODE }
    }
} finally {
    Pop-Location
}
exit $result
