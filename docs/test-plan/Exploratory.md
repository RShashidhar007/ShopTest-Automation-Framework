# Exploratory testing checklist

These are unanswered questions. Use a fresh profile per charter, timebox each to 10–15 minutes and record observations, screenshots and open questions. Use only the public demo. Do not infer acceptance rules from a single observation.

- [ ] **Address input**. Compare a space, accented names, hyphens and leading zeros with the empty and one-character cases. Which values are normalized? Is there a published format?
- [ ] **Cart boundaries**. Observe how an empty cart behaves at checkout. Ask whether a checkout gate is intended before raising a defect.
- [ ] **Reset**. Compare card buttons, badge, sort order and basket before and after Reset App State, then reload. Document any disagreement between views.
- [ ] **Session history**. After logout, use browser Back and Forward. Record the URL, message and whether protected content becomes usable. Keep this to ordinary UI navigation.
- [ ] **Sort ties**. Switch price direction with both shirts selected. Does their relative order change? Is a stable tie-break required?
- [ ] **Catalog modes**. Inspect the dynamic catalog entry separately from the standard fixture. Determine whether prices and product IDs have a reliable baseline.
- [ ] **Confirmation**. Explore the PDF option using synthetic inputs in a clean test profile. Compare totals and item names if a document is produced. Do not upload or share the file.
- [ ] **Keyboard and zoom**. Trace focus through the drawer, cart and required-field errors at 100% and 200%. Record unreachable controls, clipping and focus loss.
- [ ] **Presentation of money**. Compare the ST-001 basket against single-item and alternate two-item baskets. Capture raw labels and independently calculated cents.

For every finding, record charter, time, environment, data, action sequence, observation, confidence, evidence path and next question. Promote a finding to a regression assertion only after confirming the expected behavior.
