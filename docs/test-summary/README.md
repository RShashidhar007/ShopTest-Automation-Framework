# ShopTest test summary

**27 December 2026** · Windows 11 x64 · Java 21.0.12 · Maven Wrapper 3.9.11 · Selenium 4.55.0 · TestNG 7.11.0

## Decision

**Keep ST-001 open.** SauceDemo displayed the wrong precision on the item subtotal. The visible tax and total were correct. The live regression failed, and the build returned a nonzero exit code. Review the recorded display issue before signing off. Manual sign-off is pending.

## Execution record

Each row describes a separate run. The same case can appear in more than one row. Suite seconds come from Surefire and include setup and teardown.

| Target | Browser | Suite | Passed | Failed | Skipped | Seconds |
|---|---|---|---:|---:|---:|---:|
| SauceDemo | Chrome 159.0.8154.113 | Login | 13 | 0 | 0 | 57.50 |
| SauceDemo | Chrome 159.0.8154.113 | Initial clean test | 72 | 1 | 0 | 317.96 |
| SauceDemo | Chrome 159.0.8154.113 | Smoke | 7 | 0 | 0 | 40.75 |
| SauceDemo | Edge 159.0.4402.78 | Smoke | 7 | 0 | 0 | 45.29 |
| SauceDemo | Firefox 162.0.2 | Smoke | 7 | 0 | 0 | 92.84 |
| Local store | Chrome 159.0.8154.113 | Smoke | 7 | 0 | 0 | 25.00 |
| Local store | Chrome 159.0.8154.113 | Regression | 73 | 0 | 0 | 222.28 |
| SauceDemo | Chrome 159.0.8154.113 | Regression | 72 | 1 | 0 | 438.99 |

[Live results by module](sauce/execution.md) · [Live case evidence](sauce/cases.csv) · [Local results by module](local/execution.md) · [Local case evidence](local/cases.csv) · [Smoke runs by browser](smoke.csv)

The linked module tables and CSVs are derived from the corresponding Allure JSON files. Case durations cover the individual test interval. Parallel intervals overlap, so their sum is not wall-clock time. Two browser workers ran the full suites. The Windows smoke checks used one worker per browser for the public demo.

## What changed after the first run

Surefire counted K11 as a failure. Allure initially marked the strict price parser exception as broken. The final implementation checks the total and tax separately and reports malformed USD text as an assertion failure. A fresh live run reproduced the same subtotal and attached a screenshot. No product assertion was relaxed and no automatic retries were used.

[ST-001 evidence](../bug-reports/README.md) records the basket, expected amount, observation and severity. The [traceability matrix](../rtm/Traceability.xlsx) shows the live Chrome status. The [manual workbook](../test-cases/ManualTestCases.xlsx) has 81 unexecuted procedures. Eight have no automation link. None of the automated results changes a manual status.

## Confidence and limits

All six modules ran against both targets in Chrome. Firefox and Edge covered smoke only. See [GitHub Actions](https://github.com/RShashidhar007/ShopTest-Automation-Framework/actions/workflows/automation-tests.yml) for hosted Ubuntu runs and downloadable artifacts. This is UI-level testing of a public demo and a small local implementation. It gives no assurance about real payment settlement, service performance or production security.
