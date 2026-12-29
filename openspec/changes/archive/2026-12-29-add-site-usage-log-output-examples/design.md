# Design
## Context
See proposal.md — Why. The site is static files under `site/` (no build step). The Usage section is one `<section class="section section-alt" id="usage">`: a leading `<pre class="code-block">` with the main key/value sample, then a `.feature-rows` block of three `.feature-row`s (Exceptions, Your own objects, Mandatory context), each with a paragraph and its own `<pre class="code-block">`. The `.code-block` is the site's one snippet style — mono, `--surface-strong` ground, hairline border. The Overview section already prints a rendered log line as a `.code-block` (`Processed flight records recordCount="23" …`), and the README's Usage section prints the log line after every sample — the site mirrors that content.

The library's emission order, which the output text must follow, comes from `SLogger.log`: parameters are walked in order, an `IToLog` object expands to its own pairs, a `Throwable` contributes an `errorMessage` pair (the root cause's message) at the position it appears, and the mandatory context supplier's pairs are appended last.

## Goals / Non-Goals
**Goals:**

- Four output blocks that a visitor can read against the sample above them, with the output derived from the library's real emission rather than invented.
- One new CSS rule, no new asset, no new script, no new external request.

**Non-Goals:**

- No JSON or YAML rendering of the outputs, no copy control on them, no change to the other four sections, no README change (the README already prints these outputs).
- No interactive "run this code" feature, no generated output — the text is authored, like every other snippet on the site.

## Decisions
### D1 — The output is rendered as plain text, the way Logback renders it
The blocks show the message first and the pairs after it, values in double quotes (`user="johndoe@gmail.com"`) — the `%msg %kvp` form the Overview section already prints and the README uses. The pairs are native event data on Logback, so the rendering is the runtime's, not the library's; the site states it as the Logback rendering, exactly as the Overview sample does.

*Alternative considered:* JSON per entry. Rejected — the Overview sample and the README already set the plain-text expectation, and a second rendering style on one page would read as a different feature.

### D2 — The caption is a small mono label above a reused `.code-block`
Each block is a `<p class="output-label">Log output:</p>` followed by the existing `<pre class="code-block">`. The caption rule is built from the site's tokens (mono, 13px, `--ink-muted`), the way `.section-count-bar` treats the mono label. The caption is a `<p>` because that is what a caption is; its selector is `p.output-label` so it beats `.feature-row p` (equal specificity, later in the file) inside the feature rows — otherwise the three captions would render at body size while the fourth renders small.

*Alternative considered:* a distinct "output" variant of `.code-block` (different ground or border). Rejected — the output is the same kind of monospaced text as the input above it, and a second snippet style would cost a second set of rules for no gain.

*Alternative considered:* no new class, the caption as plain `<p>`. Rejected — the caption would inherit body size (17px serif-free sans) in the main sample and 15px muted inside the feature rows, so the four captions would not match each other.

### D3 — The output text follows the library's emission order
The pairs appear in the order the code passes them; the exception's `errorMessage` sits where the exception sits in the parameter list (last, in the Exceptions sample); the mandatory context pairs come last. The values are the ones the README already uses (`johndoe@gmail.com`, `SOME_TENANT_ID`, `ORA-14094: Oracle Hates You`, `DEV_SERVER1`, `MyService`), so the site and the README describe the same entries.

The "Your own objects" output prints `userName=` — the key the sample's `toLog()` actually returns — while the README's IToLog paragraph prints `user=`. The site follows the code; the README's line is left as it is (out of scope) and is reported to the maintainer.

### D4 — The Mandatory context output reuses the main sample's call
That sample only registers the supplier, so it has no log call of its own. Its output block shows the main sample's `log.info("Starting processing", …)` entry with the mandatory pairs appended — the entry the supplier changes. The block therefore shows what the supplier does to an entry, which is the point of the sample.

*Alternative considered:* a fresh, generic `log.info("Something happened")` entry. Rejected — it introduces a call that appears nowhere on the page, and the visitor has to work out where it came from.

### D5 — The stack trace is trimmed to an ellipsis
The Exceptions output block shows the entry line, then the exception's first line, then `...` on its own line. The site promises "the root cause message and the full stack trace are logged with it"; the block shows the entry and the exception's first line and marks the rest as trimmed, rather than pasting a stack trace nobody can read on a landing page.

*Alternative considered:* the exception's first line only, with no ellipsis. Rejected — the ellipsis is what tells the visitor that the stack trace follows, which is the behaviour the paragraph above promises.

### D6 — The blocks are static content, like every other snippet
The four blocks are authored HTML — no script, no asset, no request, no copy control. The page's only external request stays the Google Fonts stylesheet; the output text carries no character that needs escaping in a `<pre>` text node beyond the double quotes it deliberately shows. The output blocks are not copyable: the copy control exists for snippets a visitor pastes into a build file, and a log line is not that.

### D7 — The output blocks wrap, and the feature-row column cannot stretch
A log entry is one long line; in the site's monospace grid it is longer than the sample's column, so an unwrapped entry widened the whole feature row and pushed the page past the browser edge. The output blocks therefore get their own class (`.output-block`) that sets `white-space: pre-wrap` and `overflow-wrap: break-word`: the entry wraps at the column width, keeps its newlines, and never makes the row wider than the code sample above it. The `.feature-row` grid track changed from `1fr` to `minmax(0, 1fr)` (and the same in the narrow-viewport media query) so no long line in that column can size the grid past the container again. The rule sits after `.code-block` in the stylesheet because it has the same specificity.

*Alternative considered:* widen the page or the column so the entry fits on one line. Rejected — the entry is longer than the page can usefully be, and the visitor's window is not the site's to decide.

### D8 — The Usage section's three blocks stack, like the section's main sample
Exceptions, Your own objects and Mandatory context used the site's two-column feature-row layout: a 340px column holding the heading, and a wide column holding the text and the samples. The heading column was mostly empty and the pair of columns read as a table row. The Usage section's `.feature-rows` container now carries `.feature-rows-stacked`, which turns each of its rows into a single column — the heading on top, then the text, the code sample and the output block below it, the order the section's main sample already uses. The hairline rules that separate the three blocks stay. The prose keeps the measure it had (`max-width: 50em`), so widening the column does not stretch the line length. The other sections' feature rows keep their two-column layout; only the Usage section changed.

*Alternative considered:* rewriting the three blocks as plain markup outside the grid. Rejected — the rows already carry the rule, the padding and the separators; one class on the container and two rules are enough.

## Risks / Trade-offs
- **[The output drifts from what the library actually emits]** → Mitigation: the output is derived from `SLogger`'s emission order (D3) and checked against the tests that pin the rendering (`LogbackKeyValuePairsTests` pins the double-quoted `%kvp` form, `ErrorKeyValuePairTests` pins `errorMessage="…"`); the implementation task re-reads `SLogger.log` against each block before the change lands.
- **[The README and the site print different keys for the IToLog sample]** → Mitigation: the site prints the key the code produces; the README's line is flagged to the maintainer and left untouched (out of scope).
- **[The caption's style drifts between the main sample and the feature rows]** → Mitigation: one class with a `p.output-label` selector that wins over `.feature-row p` in all four places (D2).
- **[The page grows taller and pushes the Formats section down]** → Mitigation: accepted — four short blocks (two lines each, three for the exception) in a section whose samples already occupy a screen.
- **[An output entry is longer than the column and stretches the page]** → Mitigation: the output blocks wrap (D7) and the feature-row track cannot size past the container; verified in headless Chrome at 1440px and 375px — the document's scroll width equals the viewport width and each output block is exactly as wide as the code sample above it.

## Migration Plan
Merge to `develop` → the existing Pages workflow republishes (`site/**` path filter). Rollback: revert the merge.

## Open Questions
None.
