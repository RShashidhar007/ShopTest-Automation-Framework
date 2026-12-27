# ShopTest interview preparation

## A simple explanation

ShopTest is a Java project that acts like a shopper in a real browser. It checks what happens after each important action and saves the details when something goes wrong.

## 30-second introduction

“I built ShopTest to practice testing an online shopping journey. I used Java 21, Selenium and TestNG to automate 73 cases across login, inventory, cart, checkout, navigation and end-to-end flows. I verified smoke tests in three browsers. One useful finding was a checkout subtotal that showed too many decimal places. I captured the screenshot and linked the test to a defect report.”

## Two-minute walkthrough

“I started with SauceDemo because it provides public accounts and a simulated checkout. I signed in and inspected the actual form errors, catalog controls and checkout pages. I recorded the six products in Excel and used synthetic delivery information. I kept features I could not verify in an exploratory checklist.

“I used one Java page object per page or menu. A test can say which product to add and what amount to expect. The page knows where the button is. Before every test, TestNG creates a fresh browser. If I run two methods together, each worker gets its own driver through ThreadLocal. A listener records the browser, case ID and target, then saves a screenshot on failure.

“For example, I added a $49.99 jacket and a $7.99 onesie. I expected the subtotal to display $57.98. The application showed many extra digits. I checked the tax and final amount separately, kept the failure visible and documented the issue with evidence.

“I also built a small local store so I could test the same workflows without contacting SauceDemo. I report these runs separately. GitHub Actions is configured to run smoke in Chrome and Firefox and retain reports on failure. The local browser runs and checked-in execution records are what I can demonstrate today.”

## Architecture in one minute

The Maven Wrapper starts Surefire. TestNG picks a suite and asks a provider for data where needed. BaseTest starts a browser through the driver and browser factories. Tests call page objects, which use Selenium waits to act and read values. Tests compare expected and actual results. The listener captures evidence before cleanup. A [sequence diagram](architecture/README.md) shows the order.

## Challenges worth demonstrating

| Challenge | What to show |
|---|---|
| Clicking an animated menu | The bounded wait for an intercepted click in Waits.java |
| Data with blanks or leading zeros | CheckoutData.xlsx and the row for K06 |
| A long subtotal with a correct total | [ST-001](bug-reports/README.md), the Money reader and case K11 |
| Keeping two runs separate | The target parameter, fresh drivers and [execution summary](test-summary/README.md) |

## 40 project questions

### 1. What problem does ShopTest solve?

It checks whether a shopper can select the right products and finish checkout after a change. It also keeps evidence when a check fails.

### 2. Why did you choose SauceDemo?

It has public test accounts, a small catalog and a checkout that does not charge a real card. I could inspect each state before choosing an assertion.

### 3. How do you know the catalog baseline?

I inspected the standard account. I recorded the six product names, prices and distinctive description fragments in ProductData.xlsx.

### 4. What did you leave out?

I did not see registration or search in the standard flow. I excluded them and kept uncertain behavior in the exploratory checklist.

### 5. Why Selenium?

It drives actual browsers through WebDriver. I used the same page actions in Chrome, Edge and Firefox.

### 6. Why TestNG?

Its groups select suites, its providers expand data rows and its lifecycle methods give each test a fresh browser.

### 7. Why Maven and its wrapper?

Maven resolves libraries and runs Surefire. The wrapper downloads the chosen Maven release so the team can use the same build command.

### 8. What is the Page Object Model?

Each page exposes a small set of actions and state readers. When the checkout button changes, I update the cart page in one place.

### 9. What belongs in BasePage?

Selectors shared by pages, reading text, typing, clicking and waiting for a page marker. The expected order amount belongs in a test.

### 10. What does BaseTest own?

It opens and closes the browser for every invocation and offers reusable journeys like starting checkout with selected items.

### 11. Why separate BrowserFactory from DriverFactory?

One chooses browser options and creates a driver. The other holds that driver for the current worker and cleans it up.

### 12. Why use an explicit wait?

The menu can be visible before the animation finishes. A condition waits only as long as needed for the control to be usable.

### 13. How did you choose locators?

I inspected the live controls. I use data-test for product, checkout and cart controls and IDs for the menu buttons.

### 14. What is a smoke test here?

A small critical path such as signing in, opening the cart or completing a backpack purchase. The smoke XML selects seven checks.

### 15. How does sanity differ from regression?

Sanity checks a focused set after a fix. Regression covers all six modules, including less common flows and negative cases.

### 16. Give a negative test example.

L08 submits the locked public account. It checks the exact rejection text and confirms the browser stays at login.

### 17. How do you apply equivalence partitioning?

I group credentials into accepted, unknown, wrong password, locked and missing values. Each represents a different input condition.

### 18. Where is boundary value analysis useful?

K02 through K05 omit required inputs. K06 supplies a single character in each. The cart also has zero, one and six-product checks.

### 19. How does the Excel reader handle blanks?

It reads the expected columns by position with POI DataFormatter. A missing cell becomes an empty string and later fields stay in their columns.

### 20. Why store postal codes as text?

A numeric cell can discard the two leading zeros in 00123. The workbook stores that value as text.

### 21. What is a DataProvider?

A method returns a set of argument rows. TestNG invokes the same test once for each row and reports each outcome.

### 22. Why are there more case IDs than Java test methods?

There are 63 test methods. Three methods expand into seven, four and two data rows. That adds ten invocations, giving 73 case IDs.

### 23. How are the tests independent?

Every invocation signs in or starts anonymously as needed. Tests do not depend on a prior cart or a particular running order.

### 24. How do you run tests in parallel?

Set threads to two. The suite listener selects method-level parallel execution and TestNG schedules work on separate threads.

### 25. How do you test sorting?

I build expected lists from workbook values, sort them in Java and compare all six positions. For prices I compare numbers.

### 26. Why check both shirts?

They cost the same. A sort could lose one row while still showing an ordered list. I check their names and descriptions separately.

### 27. How do you verify an image?

I wait for the image to be displayed and its natural width to be positive. I check six distinct sources. A human can still check the image content.

### 28. How do you check the cart badge?

I check its count after adds and removals. When the last item is removed, I check that the badge itself disappears.

### 29. What is an integration check?

C07 takes the jacket price from the product list and compares it with the cart. This tests the handoff between views.

### 30. How did you validate tax?

I observed $2.40 on $29.99 and $3.20 on $39.98. K10 multiplies the basket subtotal by 0.08 and rounds once to two decimal places.

### 31. What defect did you find?

For the jacket and onesie the subtotal displayed as $57.980000000000004. The expected display was $57.98. The visible grand total remained $62.62.

### 32. How did you investigate that failure?

I compared the line amounts, checked the raw label in the screenshot and separated the formatting issue from the final amount. I kept the failing check.

### 33. How do you test logout?

I check that the form is clean. In another case I save the inventory path, log out and revisit it to verify the login warning.

### 34. How is a failure screenshot captured?

The invocation listener asks the current driver for PNG bytes before teardown, saves a uniquely named file and attaches the bytes to Allure.

### 35. What is in an Allure result?

It contains the ID, case title, description, timing, status, browser, target and action steps. Failures also include the failure details and available evidence.

### 36. What do logs add?

They show the timeline and worker name for each case. That helps trace steps when multiple browsers run at once.

### 37. How do you change the browser?

I pass -Dbrowser=firefox or -Dbrowser=edge. A system property overrides the SHOPTEST_BROWSER variable and the properties file.

### 38. What happens when the website is unavailable?

The live run records its failure. I run the local suite separately against a loopback store. Its results describe only that implementation.

### 39. What does GitHub Actions do?

A push or pull request starts Chrome and Firefox smoke jobs. A manual run selects a target and suite. Evidence is uploaded even after a test failure.

### 40. How would you decide whether to release?

I would review open defects, the failed and skipped checks, business impact and missing manual coverage. In this project the live regression still has an open defect.

## 15 technical follow-up questions

### 1. Why remove the ThreadLocal value after quit?

TestNG may reuse the same thread. A leftover reference could point to a closed browser or prevent a new session from starting.

### 2. Does ThreadLocal isolate server data?

No. It isolates driver references. A real backend might also need different accounts and order IDs per worker.

### 3. Why not share a static WebDriver?

Two tests could navigate the same browser or quit each other’s session. A static holder containing thread-specific values avoids that race.

### 4. Why avoid fixed sleeps?

A fixed delay wastes time on a fast page and may still be too short on a slow one. An explicit condition gives a useful timeout.

### 5. Can elementToBeClickable still fail on click?

Yes. Another element can move over the target. Waits handles intercepted clicks within a bounded wait. It never repeats a successful transaction.

### 6. How do you avoid stale elements?

I save names, amounts or locators across navigation. I find the element again after the page changes. The wait also tolerates stale references during polling.

### 7. Why use BigDecimal for prices?

It represents decimal text exactly. I create it from a string and specify the rounding rule for tax. A double can contain small representation errors.

### 8. Why not round the actual subtotal first?

That would conceal ST-001. I validate how many decimals the shopper sees before doing any arithmetic on that label.

### 9. How do you know that 8% is a universal rule?

I do not. It is a baseline for the observed demo baskets. A commercial checkout would need approved rules for region, discounts and rounding.

### 10. Why does a missing header stop the provider?

A renamed or moved column can feed the wrong values to every case. The reader identifies the workbook and expected column early.

### 11. How do you keep the password out of Allure parameters?

The data record prints only its case ID and the step says that credentials were entered. The project uses only public sandbox credentials.

### 12. What if the driver fails to start?

A setup failure appears in the test output. No browser screenshot is possible before a session exists. I check the installed binary and driver cache first.

### 13. What is the difference between failed and broken in Allure?

A failed assertion means an expectation was not met. A runtime exception can appear as broken. I check both, since either can fail the build.

### 14. How does CI retain evidence without hiding failure?

Report and upload steps have always conditions. The Maven test step still returns its original nonzero result, so the job stays red.

### 15. How would you add a new sort option?

First confirm the option and its expected rule in the application. Use the existing sort action, compute an independent expected order, add an ID and update the matrix.
