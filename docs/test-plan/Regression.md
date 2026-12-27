# Regression checklist

- [ ] Record the revision, environment, Java version, browser version and target. Keep clean runs in separate result folders.
- [ ] Run smoke on Chrome and Firefox. Add Edge for Windows changes. Inspect skipped and failed configurations as well as test results.
- [ ] Verify L01–L13 with a fresh profile. Check typed password masking and ensure logs contain no password.
- [ ] Verify I01–I13 against the six fixtures. Check all four sort orders and the two equal-priced shirts.
- [ ] Verify C01–C16 with zero through six products, reload, navigation, and removal from details.
- [ ] Verify K01–K18 with missing and one-character data. Independently reconcile lines, tax and total. Retest [ST-001](../bug-reports/README.md) exactly as recorded.
- [ ] Verify N01–N08, especially the saved URL after logout and reset with a populated basket.
- [ ] Run E01–E05 and inspect the order review before accepting confirmation as a pass.
- [ ] Run the local regression independently. Investigate differences against the [fallback contract](../architecture/README.md).
- [ ] Test changes to isolation using two workers and an individual method run. Preserve the first failure before repeating.
- [ ] Update the matrix from the latest live run and the manual workbook only from manual observations.
- [ ] Check Allure attachments, timestamped logs, the build exit code and artifact retention. Record outstanding risks and link the summary to the evidence.
