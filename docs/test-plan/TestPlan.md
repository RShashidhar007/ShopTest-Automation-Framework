# ShopTest test plan

**Owner** R. Shashidhar

**Product** [SauceDemo](https://www.saucedemo.com/) standard catalog

**Baseline** 27 December 2026, Windows 11, JDK 21

## Objective

A shopper must be able to sign in, choose the intended products and complete a simulated order with understandable prices. The main risks are unauthorized access to inventory, a lost selection, an incorrect item at review and a misleading total. This portfolio project checks the public demonstration UI. Its acceptance criteria are documented observations and project expectations, not an official Sauce Labs specification.

## Scope

| Area | What we verify | How |
|---|---|---|
| Login | Valid, invalid, empty and locked inputs, masking, recovery, Enter | Excel partitions and direct UI checks |
| Inventory | Six products, prices, descriptions, decoded images and correct detail links | Compare against [ProductData](../../src/test/resources/testdata/ProductData.xlsx) and independent sorted lists |
| Basket | Add and remove from different views, one line per product, badge and persistence | Compare exact names, quantities and prices at each handoff |
| Checkout | Required fields, cancellation, totals, confirmation and clearing | Check the selected items, calculate with decimal arithmetic and verify format |
| Session | Menu, logout, direct URL, reset and refresh | Fresh profiles, saved URL and same-tab navigation |
| Journeys | Single, multi-item, removal, sort and logout flows | Verify critical intermediate values before completing the simulated order |

No real payment, shipping, backend, performance, load, penetration or destructive tests. Search and registration are absent from the inspected standard catalog. The fallback deliberately follows that same scope. Dynamic catalogs, PDF contents, external links, mobile devices, accessibility certification and intentionally faulty persona behavior require separate charters.

## Strategy

- Run seven smoke cases after changes. Use sanity for affected business paths and the module suites for focused diagnosis. All 73 case IDs belong to regression.
- Partition credentials into valid, mismatched, missing and locked combinations. For required fields, compare zero characters against one and a typical value. For quantities, check empty, one, several and the six available SKUs. Six is catalog size, not a documented basket cap.
- Check name and price ordering across the whole list. Equal-price products must survive sorting. No tie-break order is assumed.
- The live observations $29.99 plus $2.40 and $39.98 plus $3.20 support an 8% basket tax rounded to cents for these examples. This is a demo regression baseline. There is no claim about tax law or other regions. Preserve the displayed subtotal before comparing it. A long decimal expansion is a display failure even with a correct final total.
- Cross-check smoke in Chrome, Firefox and Edge. Isolate each method and data row in its own browser session. Keep public runs small and sequential by default. Use limited concurrency for independent checks.
- Execute the [manual cases](../test-cases/ManualTestCases.xlsx) separately. Record the exact browser, date, result and evidence. The [matrix](../rtm/Traceability.xlsx) reports automated execution for linked rows only. Manual-only rows remain unexecuted until a tester records an observation.

## Environments and data

The Windows baseline uses Chrome 159, Edge 159 and Firefox 162 in headless mode. CI targets hosted Ubuntu with Java 21, Chrome and Firefox. A JDK loopback server on an assigned port provides a separate store with synthetic products and session storage. Its results must never certify the external site. Use the shared public demo password shown on SauceDemo and synthetic delivery information only.

## Entry and exit

**Entry** requires a working Java 21 wrapper build, a selected target, a compatible browser and driver, readable data files and a stable six-item standard catalog. If an external dependency is unavailable, record the blocker and run the local suite separately.

**Exit** requires execution records for every planned automated ID, browser-specific smoke evidence, classification of every failure, and no unresolved critical issue affecting the purchase flow. A failed check still fails the build, including a lower-severity defect. Any open defect, missing manual run or untested platform must appear in the summary. Manual sign-off requires completing the manual cases.

## Risks and response

| Risk | Response |
|---|---|
| Catalog changes | Compare the UI to the workbook with the standard account. Update the baseline only after reviewing the change. |
| Unavailable website or driver | Preserve the diagnostic, rerun the local target separately, and provision cached drivers before offline use. |
| Order-dependent tests | Start a new browser for each invocation, then rerun the suspect case alone. |
| UI transition | Wait for a page-specific marker or control state. Never retry an entire failed test to get green. |
| Memory pressure | Start with one worker. Reduce concurrency before increasing wait time. |
| Misleading evidence | Retain the original PNG, expected and actual results, steps, browser and case ID. Separate fixture issues from product defects. |

## Deliverables

Use the [architecture](../architecture/README.md), [exploration charters](Exploratory.md), [regression checklist](Regression.md), [defect register](../bug-reports/DefectRegister.xlsx), [Jira import files](../bug-reports/README.md), [test summary](../test-summary/README.md) and [interview guide](../INTERVIEW_PREPARATION.md).
