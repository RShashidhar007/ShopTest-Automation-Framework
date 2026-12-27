[CmdletBinding()]
param(
    [string]$Results = 'target/allure-results',
    [string]$Output = 'reports/latest'
)
$ErrorActionPreference = 'Stop'
$files = @(Get-ChildItem -LiteralPath $Results -Filter '*-result.json')
if ($files.Count -eq 0) { throw "No Allure cases in $Results" }
$rows = foreach ($file in $files) {
    $test = Get-Content -LiteralPath $file.FullName -Raw -Encoding UTF8 | ConvertFrom-Json
    $labels = @{}
    foreach ($label in $test.labels) { $labels[$label.name] = $label.value }
    $parameters = @{}
    foreach ($param in $test.parameters) { $parameters[$param.name] = $param.value }
    [PSCustomObject]@{
        Case = $labels['caseId']
        Module = $labels['feature'] -replace 'Tests$', ''
        Scenario = $test.name -replace '^[A-Z][0-9]{2} ', ''
        Target = $parameters['Target']
        Browser = $parameters['Browser']
        Status = $test.status
        DurationMs = $test.stop - $test.start
        Steps = @($test.steps).Count
        Screenshots = @($test.attachments | Where-Object { $_.type -eq 'image/png' }).Count
        Reason = ($test.statusDetails.message -split '[\r\n]')[0]
    }
}
$rows = @($rows | Sort-Object Case)
$repeated = $rows | Group-Object Case | Where-Object { $_.Count -gt 1 }
if ($repeated) { throw 'Multiple results for the same case. Use clean test for one run per directory.' }
New-Item -ItemType Directory -Force -Path $Output | Out-Null
$rows | Export-Csv -NoTypeInformation -Encoding UTF8 -LiteralPath (Join-Path $Output 'cases.csv')
$lines = @(
    '# ShopTest execution'
    ''
    "The run contains $($rows.Count) results for $($rows[0].Target) on $($rows[0].Browser)."
    ''
    '| Module | Passed | Failed | Broken | Skipped | Other | Total |'
    '|---|---:|---:|---:|---:|---:|---:|'
)
foreach ($group in @($rows | Group-Object Module) + @([PSCustomObject]@{ Name = 'Total'; Group = $rows })) {
    $counts = foreach ($state in 'passed','failed','broken','skipped') {
        @($group.Group | Where-Object { $_.Status -eq $state }).Count
    }
    $other = $group.Group.Count - ($counts | Measure-Object -Sum).Sum
    $lines += "| $($group.Name) | $($counts -join ' | ') | $other | $($group.Group.Count) |"
}
$lines += ''
$lines += '[Case details and failure messages](cases.csv)'
$lines | Set-Content -LiteralPath (Join-Path $Output 'execution.md') -Encoding UTF8
$lines
