# ShopTest

[![ShopTest CI](https://github.com/RShashidhar007/ShopTest-Automation-Framework/actions/workflows/automation-tests.yml/badge.svg?branch=main)](https://github.com/RShashidhar007/ShopTest-Automation-Framework/actions/workflows/automation-tests.yml)
![Java 21](https://img.shields.io/badge/Java-21-165F67)
![Selenium 4](https://img.shields.io/badge/Selenium-4-218748)
![TestNG 7](https://img.shields.io/badge/TestNG-7-394E85)
![Maven Wrapper](https://img.shields.io/badge/Maven-Wrapper-9B3246)
![Allure 2](https://img.shields.io/badge/Allure-2-7255A8)

ShopTest follows a shopper from sign-in to order confirmation on [SauceDemo](https://www.saucedemo.com/). It checks the products, prices and session state along the way. A second, local application makes the same scenarios available when the public demo is unreachable.

**Start with the seven smoke checks.** They passed on Windows 11 in Chrome, Edge and Firefox. The full live Chrome run exposed [ST-001](docs/bug-reports/README.md), a subtotal with excess decimal places. K11 intentionally keeps the currency check strict. See the [execution evidence](docs/test-summary/README.md) for scope and results.

[Quick start](#quick-start) · [Coverage](#coverage) · [CI results](#verified-github-actions-results) · [Test plan](docs/test-plan/TestPlan.md) · [Interview preparation](docs/INTERVIEW_PREPARATION.md) · [Final report](FINAL_REPORT.md)

## Verified GitHub Actions results

On 27 December 2026, **all 24 test executions passed** on GitHub-hosted Ubuntu runners with Java 21. The two runs below tested commit [`d770b8c`](https://github.com/RShashidhar007/ShopTest-Automation-Framework/commit/d770b8ce2e7553dafea1e44c2d1e3137815e892c) with zero failures, errors or skips.

| Workflow run | Target and suite | Chrome | Firefox |
|---|---|---:|---:|
| [Push #3](https://github.com/RShashidhar007/ShopTest-Automation-Framework/actions/runs/52116624134) | SauceDemo smoke | 7/7 passed | 7/7 passed |
| [Manual #4](https://github.com/RShashidhar007/ShopTest-Automation-Framework/actions/runs/52116667061) | Local store end-to-end | 5/5 passed | 5/5 passed |

Each browser job uploaded its Allure report, test results, screenshots and log. See the [verification details](FINAL_REPORT.md#github-actions-results) for the case IDs and artifact checks. The 73-case regression includes additional tests such as K11, which reproduces [ST-001](docs/bug-reports/README.md).

## Quick start

Install **JDK 21** and a supported browser. Set `JAVA_HOME` to the JDK root and put its bin directory on PATH. The wrapper fetches Maven 3.9.11. Selenium Manager obtains drivers when needed. Allow network access for initial provisioning. Maven and Allure CLI do not need separate installations.

Extract the source ZIP and open its root folder, or clone the repository with Git.

```shell
git clone https://github.com/RShashidhar007/ShopTest-Automation-Framework.git
cd ShopTest-Automation-Framework
```

### Windows PowerShell

```powershell
java -version
.\mvnw.cmd --version
.\mvnw.cmd clean test "-Dsuite=src/test/resources/suites/smoke.xml"
.\mvnw.cmd allure:report
```

To select JDK 21 for the current window when several JDKs are installed, set `$env:JAVA_HOME` to your JDK 21 folder and run `$env:Path = "$env:JAVA_HOME\bin;$env:Path"`. Confirm the Maven version output also reports Java 21.

The optional [PowerShell runner](scripts/run.ps1) runs tests, builds a report when results exist and returns the failure code. Run each example independently. A clean build replaces the previous target directory.

```powershell
.\scripts\run.ps1 -Suite smoke -Browser edge -Evidence
.\scripts\run.ps1 -Suite sanity -Browser firefox -Headed
.\scripts\run.ps1 -Suite regression -Target local -Threads 2
```

### Linux

```bash
chmod +x mvnw
./mvnw --version
./mvnw clean test -Dsuite=src/test/resources/suites/smoke.xml -Dbrowser=firefox
./mvnw allure:report
```

### IntelliJ IDEA

1. Open the root `pom.xml` as a project and load Maven changes. Select the Maven Wrapper and JDK 21 for the project, importer and Maven runner.
2. Ensure the TestNG plugin is enabled and wait for indexing. Maven supplies the source roots, resources and dependencies.
3. Run a suite XML or test method, or use the Maven tool window with `clean test -Dsuite=src/test/resources/suites/smoke.xml`. For IDE TestNG runs, use the repository root as the working directory and add `-Denv=local` in VM options when needed.
4. Use Maven for a reproducible report. Surefire writes Allure results under `target`. The suite listener also runs from the test classpath for direct TestNG execution.

## Execution choices

| Goal | Command in PowerShell |
|---|---|
| All tests, live by default | `.\mvnw.cmd clean test` |
| Live regression with two workers | `.\mvnw.cmd clean test "-Dsuite=src/test/resources/suites/regression.xml" "-Denv=sauce" "-Dthreads=2"` |
| Local regression only | `.\mvnw.cmd clean test "-Dsuite=src/test/resources/suites/local.xml"` |
| Local smoke | `.\mvnw.cmd clean test "-Dsuite=src/test/resources/suites/smoke.xml" "-Denv=local"` |
| Sanity | `.\mvnw.cmd clean test "-Dsuite=src/test/resources/suites/sanity.xml"` |
| Firefox smoke | `.\mvnw.cmd clean test "-Dsuite=src/test/resources/suites/smoke.xml" "-Dbrowser=firefox"` |
| Edge smoke | `.\mvnw.cmd clean test "-Dsuite=src/test/resources/suites/smoke.xml" "-Dbrowser=edge"` |
| Observe a cart check | `.\mvnw.cmd clean test "-Dtest=CartTests#cartRefresh" "-Dheadless=false"` |
| Reproduce ST-001 | `.\mvnw.cmd clean test "-Dtest=CheckoutTests#grandTotal" "-Denv=sauce"` |

Replace the filename with any [suite](src/test/resources/suites). The default [testng.xml](testng.xml) includes all modules. The local and sauce XML files pin their target. Other suites resolve configuration in this order.

1. Java system property, such as `-Dbrowser=edge`
2. Environment variable, such as `SHOPTEST_BROWSER=edge`
3. [config.properties](src/test/resources/config/config.properties)

| Property | Environment variable | Default | Purpose |
|---|---|---|---|
| env | SHOPTEST_ENV | sauce | sauce or local |
| browser | SHOPTEST_BROWSER | chrome | chrome, firefox or edge |
| binary | SHOPTEST_BINARY | empty | Optional browser executable path |
| headless | SHOPTEST_HEADLESS | true | Set false to see the browser |
| threads | SHOPTEST_THREADS | 1 | TestNG workers. Keep public runs small. |
| timeout | SHOPTEST_TIMEOUT | 10 | Explicit wait in seconds |
| evidence | SHOPTEST_EVIDENCE | false | Also save end-of-test PNGs on success |

**Offline use.** First run the wrapper and selected browser online. With the matching artifacts and driver cached, run the following from PowerShell. This block scopes offline driver resolution to the command. The [local app](src/test/resources/demo/index.html) uses embedded artwork and a temporary loopback port. No live failure can trigger it automatically.

```powershell
$prior = $env:SE_OFFLINE
try {
    $env:SE_OFFLINE = 'true'
    .\mvnw.cmd -o clean test "-Dsuite=src/test/resources/suites/local.xml"
} finally {
    $env:SE_OFFLINE = $prior
}
```

### Explore the local store manually

Use JDK 21 directly from the repository root, even before downloading Maven dependencies.

```powershell
java -cp src/test/resources src/test/java/com/shoptest/demo/DemoServer.java
```

Open the loopback URL printed in the console. The form lists the demo credentials. Press Enter in the console to stop the server.

## Coverage

| Module | IDs | Cases | Focus |
|---|---|---:|---|
| [Login](src/test/java/com/shoptest/tests/LoginTests.java) | L01–L13 | 13 | Public accounts, errors and recovery |
| [Inventory](src/test/java/com/shoptest/tests/InventoryTests.java) | I01–I13 | 13 | Catalog, images, details, sorting and ties |
| [Cart](src/test/java/com/shoptest/tests/CartTests.java) | C01–C16 | 16 | Quantities, selection state, prices and persistence |
| [Checkout](src/test/java/com/shoptest/tests/CheckoutTests.java) | K01–K18 | 18 | Input boundaries, cancellation, money and confirmation |
| [Navigation](src/test/java/com/shoptest/tests/NavigationTests.java) | N01–N08 | 8 | Menu, reset, logout and route access |
| [End to end](src/test/java/com/shoptest/tests/E2ETests.java) | E01–E05 | 5 | Complete purchase journeys |
| **Total** | **63 Java test methods** | **73** | Three provider methods expand into 13 invocations |

Every case belongs to regression and its module. Additional tags include smoke, sanity, functional, integration, positive, negative, boundary, equivalence and data-driven. Browser and target reruns do not increase the number of distinct cases.

### Data and manual QA

[LoginData](src/test/resources/testdata/LoginData.xlsx), [CheckoutData](src/test/resources/testdata/CheckoutData.xlsx) and [ProductData](src/test/resources/testdata/ProductData.xlsx) are POI workbooks. Use synthetic values and the public demo credentials only. Keep postal codes as text. To restore the checked-in fixture design, run the generator below. **It overwrites the three test data workbooks.**

```powershell
.\mvnw.cmd test-compile exec:java "-Dexec.mainClass=com.shoptest.tools.GenerateData" "-Dexec.classpathScope=test"
```

- [81 manual cases](docs/test-cases/ManualTestCases.xlsx) and [requirement traceability](docs/rtm/Traceability.xlsx)
- [Exploratory charters](docs/test-plan/Exploratory.md) and [regression checklist](docs/test-plan/Regression.md)
- [Defect evidence and Jira import](docs/bug-reports/README.md)

## Architecture

```mermaid
flowchart TD
    A[Maven Wrapper] --> B[Surefire and TestNG suites]
    B --> C[BaseTest and tests]
    X[Excel workbooks] --> D[POI reader and data providers]
    D --> C
    C --> E[Page objects and explicit waits]
    C --> F[ThreadLocal DriverFactory]
    F --> G[BrowserFactory and Selenium Manager]
    E --> H[WebDriver session]
    G --> H
    H --> I{Selected target}
    I --> J[SauceDemo]
    I --> K[Loopback store]
    B --> L[TestNG listener]
    L --> M[Allure results and screenshots]
    E --> N[SLF4J and Logback]
```

[Read the execution sequence and local contract](docs/architecture/README.md).

```text
.github/workflows/           GitHub Actions
.mvn/wrapper/                Maven distribution settings
src/main/java/com/shoptest/  Pages, drivers, waits, configuration and reporting
src/test/java/com/shoptest/  Tests, listener, providers, demo server and data generator
src/test/resources/          XML suites, Excel fixtures, demo UI and logging config
docs/                        QA workbooks, plans, run evidence and interview guide
scripts/                     PowerShell runner and result summary
reports/logs/                Timestamped execution logs
screenshots/                 Unique PNG files
target/                      Build, Surefire and Allure output
```

## Reports and CI

After any run, including a failing run, generate the report **before the next clean**.

```powershell
.\mvnw.cmd allure:report
.\scripts\summarize.ps1
.\mvnw.cmd allure:serve
```

- HTML lives in `target/site/allure-maven-plugin`. Serve it over HTTP using the last command and stop with Ctrl+C.
- Raw results are in `target/allure-results` and `target/surefire-reports`. The [summary script](scripts/summarize.ps1) produces Markdown and CSV in `reports/latest` and flags duplicate case IDs.
- Failure PNGs are attached before the browser closes. Inspect `reports/logs` for timestamped case and action logs. A driver startup failure can leave no screenshot.
- [GitHub Actions](.github/workflows/automation-tests.yml) runs Chrome and Firefox headless smoke on pushes and pull requests. Manual runs allow a target and suite. Both jobs keep logs, screenshots, results and generated HTML for 14 days. A failed test keeps its job red. Each browser finishes independently.

### Captured during live Chrome execution

![Allure live regression overview showing one failure and 72 passes](docs/test-summary/allure.png)

| Catalog after sign-in | Confirmed simulated order |
|---|---|
| ![Products from case I01](docs/test-summary/inventory.png) | ![Confirmation from case K12](docs/test-summary/confirmation.png) |

## Limits and next work

The external catalog and its wording can change. Search and registration were absent from the inspected flow. The local store models the tested subset. The [Windows summary](docs/test-summary/README.md) covers full regression. [GitHub Actions](https://github.com/RShashidhar007/ShopTest-Automation-Framework/actions/workflows/automation-tests.yml) lists the suites run on Linux. Further work could add keyboard accessibility checks, separate dynamic-catalog fixtures and additional confirmed tax examples.

**R. Shashidhar** · [GitHub](https://github.com/RShashidhar007) · [MIT license](LICENSE)
