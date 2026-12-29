# Tasks
## 1. Usage section output blocks
- [x] 1.1 In `site/index.html`, add the main sample's output directly after the main sample's code block and before the `.feature-rows` block: a `<p class="output-label">Log output:</p>` caption followed by a `<pre class="code-block">` holding `Starting processing user="johndoe@gmail.com" tenantId="SOME_TENANT_ID"` — verify the pair order and values match the README's "Logging key value pairs" output and the sample's own parameters
- [x] 1.2 Add the Exceptions output after the `catch` block's code block: the caption, then the entry line `Error occurred during batch processing user="johndoe@gmail.com" tenantId="SOME_TENANT_ID" errorMessage="ORA-14094: Oracle Hates You"`, then the exception's first line, then `...` on its own line — verify the `errorMessage` pair sits where the exception sits in the parameter list, as `SLogger.log` emits it, and that the `errorMessage="…"` form matches `ErrorKeyValuePairTests`
- [x] 1.3 Add the "Your own objects" output after the `IToLog` sample's code block: the caption, then `Starting processing userName="johndoe@gmail.com" tenantId="SOME_TENANT_ID"` — verify the keys are the ones the sample's `toLog()` returns, not the `user` the README's paragraph prints
- [x] 1.4 Add the Mandatory context output after the supplier sample's code block: the caption, then the main sample's entry with the mandatory pairs appended — `Starting processing user="johndoe@gmail.com" tenantId="SOME_TENANT_ID" hostname="DEV_SERVER1" serviceName="MyService"` — verify the mandatory pairs come after the other pairs, as `SLogger.log` appends them last

## 2. Caption styling
- [x] 2.1 In `site/style.css`, add the `p.output-label` rule built from the site's tokens (mono, 13px, `--ink-muted`, the label's own spacing) placed after the `.feature-row p` rule so it wins in the feature rows — verify `grep -c box-shadow site/style.css` returns 0 and that the caption renders at the same size inside and outside the feature rows
- [x] 2.2 Verify the rendered page with the existing preview task (`mise run open-site`, or inspect the files it assembles under `/tmp/opencode/dist` when `xdg-open` is unavailable): each of the four samples is followed by its "Log output:" caption and output block, and the four captions look alike
- [x] 2.3 Make the output blocks wrap instead of stretching the page: give the four output blocks a `.output-block` class (`white-space: pre-wrap; overflow-wrap: break-word`) and change the `.feature-row` grid track from `1fr` to `minmax(0, 1fr)` (same in the narrow-viewport media query) — verify in headless Chrome that the document's scroll width equals the viewport width and each output block is exactly as wide as the code sample above it, at 1440px and 375px

- [x] 2.4 Stack the Usage section's three blocks in one column: add the `feature-rows-stacked` class to the Usage section's `.feature-rows` container in `site/index.html` and the matching rules in `site/style.css` (single-column track, `gap: var(--lg)`, prose capped at `50em`) — verify in headless Chrome at 1440px and 430px that each block reads heading → text → sample → output and that the other sections' feature rows keep their two-column layout

## 3. Verification
- [x] 3.1 Verify nothing new was introduced beyond the four blocks and the one rule: `git diff --stat site/site.js` is empty, `grep -o 'src="http[^"]*"' site/index.html` returns nothing and the output blocks carry no new script or asset
- [x] 3.2 Refresh the code knowledge graph for the finished change (`code-review-graph update`), as required by the repository's agent rules

## 4. Security gate
- [x] 4.1 Run the full security-audit workflow (shared security-audit skill: OWASP secure-agent-playbook + Cloudflare security-audit-skill) over this change's completed diff; unresolved findings block completion

## Workflow follow-up
- Merge to `develop` lets the existing Pages workflow (`site/**` path filter) publish the updated Usage section.
- Archive the change after the project's review requirements are satisfied, then verify the archived result.
