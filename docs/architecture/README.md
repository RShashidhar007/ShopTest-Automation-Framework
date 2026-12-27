# ShopTest architecture

## How one invocation runs

1. The Maven Wrapper resolves Maven 3.9.11. Surefire loads one XML suite. TestNG discovers the [execution listener](../../src/test/java/com/shoptest/listeners/ExecutionListener.java) from the test classpath.
2. The listener configures the number of workers and selects one target for the suite. Explicit local and sauce suite parameters pin the application. Other suites resolve the `env` property from the command, environment or file.
3. [TestData](../../src/test/java/com/shoptest/dataproviders/TestData.java) loads immutable Java records through POI. A provider expands a row into a distinct case. Login and address string representations expose only the ID.
4. [BaseTest](../../src/test/java/com/shoptest/base/BaseTest.java) starts a fresh session per invocation. [DriverFactory](../../src/main/java/com/shoptest/drivers/DriverFactory.java) holds exactly one driver per worker. No test class keeps mutable page fields.
5. Page constructors wait for identifying markers. Actions return the destination type. Shared store controls and item lists live in StorePage and ItemListPage. Test classes decide what the observed values mean.
6. The listener adds the case ID, target and browser to Allure. Page actions create steps. A failed invocation is captured while its driver is alive. Teardown quits in a finally-protected cleanup path. Suite finish stops the HTTP server.

```mermaid
sequenceDiagram
    participant T as TestNG
    participant L as ExecutionListener
    participant B as BaseTest
    participant P as Page objects
    participant D as WebDriver
    T->>L: Choose target and workers
    loop Each invocation
        T->>B: BeforeMethod
        B->>D: Start isolated browser
        T->>L: Set case metadata
        T->>P: Execute scenario
        P->>D: Wait, act and read
        P-->>T: Values for assertions
        T->>L: Capture evidence if needed
        T->>B: AfterMethod
        B->>D: Quit and remove thread state
    end
    T->>L: Stop local server if started
```

## Local application contract

The [self-contained store](../../src/test/resources/demo/index.html) runs on 127.0.0.1 at a random port. It provides standard and locked demo users, six independently defined items, four sorts, single-unit selections, session storage, protected routes, checkout validation, cancellation, a simulated order and logout. Prices use integer cents with 8% rounded tax on the basket. It renders its own SVG artwork and does not request live assets. Inputs are synthetic and the login is a UI simulation.

The same case IDs run against either target to reduce duplication. A suite uses one base URL and never switches targets after a failure. The live service remains the only source of live results. The fallback does not implement dynamic catalogs, intentionally faulty personas, social links, PDF downloads, remote services or the live formatting defect.

## Extending a test

Add a state reader or action to the owning page, then add a test with a unique ID, description and groups. Add a corresponding manual procedure and requirement link. For a new Excel row, keep a unique ID, the existing header order and text formatting for postal codes. Check the data row appears in the report and rerun both targets. Treat changes to expected values as a review decision.
