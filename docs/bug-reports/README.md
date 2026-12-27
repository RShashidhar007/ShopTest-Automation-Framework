# ST-001 | Checkout shows excess decimal places

**Open** · Minor severity · Medium priority · SauceDemo · Windows 11 · Chrome 159 headless

1. Sign in as the public standard user with an empty cart.
2. Add Sauce Labs Fleece Jacket ($49.99) and Sauce Labs Onesie ($7.99).
3. Open the cart, select Checkout, and enter Mae, Tester and 00123.
4. Continue and read Item total on Checkout: Overview.

The expected USD subtotal is **$57.98**. The display shows **$57.980000000000004**. The displayed tax ($4.64) and total ($62.62) are correct. This finding concerns the presentation of the subtotal. There is no evidence of an incorrect charge. The cause has not been established.

![Unmodified failure capture from K11](ST-001.png)

Run `./mvnw clean test "-Dtest=CheckoutTests#grandTotal"` to isolate K11. Preserve both decimal formatting and total arithmetic during retest. The manual procedure M-K11 remains unexecuted.

[Defect register](DefectRegister.xlsx) · [Jira headers](jira-template.csv) · [Observed issue for import](jira-observed.csv)

Select the destination project in Jira and map Summary, Description, Issue Type, Priority, Environment and Labels. Confirm the project's required fields and priority names before importing. Attach the PNG separately. No ticket has been submitted.
