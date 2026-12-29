# Design

## Context

See proposal.md — Why. The site is static files under `site/` (no build step, per the archived site change's D1); every existing section is a `<section class="section[.section-alt]">` block with a `section-count-bar` label, a title, and code in `.code-block` pre elements. The nav bar carries one pill per anchored section plus GitHub and LinkedIn.

## Goals / Non-Goals

**Goals:**

- A fifth section that reads like the existing four, placed between the hero's "Show on GitHub" strip and Overview, and a copy control on each dependency snippet that needs no change to `pages.yml` and no new asset.

**Non-Goals:**

- No snapshot-repository instructions, no build-tool tabs/switcher, no version selector — the README's "Getting the library" section carries none of these and the site mirrors it.
- No change to the hero's button or statement.

## Decisions

### D1 — The new section takes the card surface, keeping the canvas/card alternation

The page alternates backgrounds: hero (canvas) → Overview (canvas) → Usage (card) → Formats (canvas) → Migration (card), and every seam between two same-canvas blocks is avoided by that flip. Inserting a section therefore flips parity for the rest of the page unless it takes `class="section section-alt"`: hero (canvas) → **Getting the library (card)** → Overview (canvas) → Usage (card) → … — alternation preserved, no CSS change. The existing rule `.hero-statement + .section { padding-top: 0 }` still applies to the new section (it is now the hero's adjacent sibling), so the hero-to-content rhythm stays 96px and Overview, no longer adjacent to the hero, correctly regains its own top padding.

*Alternative considered:* a plain canvas `.section`. Rejected — it leaves two adjacent canvas sections and a 192px seam between the new section and Overview.

### D2 — Id `get-the-library`, count-bar label `GETTING THE LIBRARY`, pill "Get the library" placed before Overview

Existing ids are the section names (`overview`, `usage`, `formats`, `migration`); the label mirrors the README heading "Getting the library" and the pill takes the maintainer-confirmed seventh slot ahead of Overview. Pill subtitle: `Maven / Central`.

### D3 — The version is hardcoded, exactly as the README hardcodes it

`2.0.0` appears literally in both snippets (README parity, `gradle.properties` is the source of truth). *Alternative considered:* injecting the version during the Pages workflow's assemble step. Rejected — it adds build logic to a deliberately build-free site and lets the deployed page drift from what a contributor previews locally. The delta spec's "Version stays current" scenario owns the bump-on-release discipline.

### D4 — The page stays free of forms, third-party requests and new assets

No form is added and no asset is fetched: the Maven Central link uses the site's existing external-link pattern (`target="_blank" rel="noopener"`), so it leaks no opener handle, and the Google Fonts stylesheet stays the only external request. The copy control does add script to the existing `site/site.js` (D5–D7), but no new network call, asset or inline event-handler attribute.

### D5 — The copy control is a button overlaid on the snippet, with an inline SVG icon

Each dependency snippet sits in a `position: relative` wrapper carrying a `<button class="copy-button">` pinned to the snippet's top-right corner. The icon is an inline SVG (a copy glyph plus a check glyph), so the page gains no asset and no request; the wrapper's own margin replaces the code block's, so the button lands on the snippet's corner rather than above it. The button is a real `<button type="button">` with an `aria-label`, so it is focusable and operable by keyboard, and the copied state is shown by swapping the glyph through a CSS class.

*Alternative considered:* a copy button that only appears on hover. Rejected — a hover-only control is unreachable by keyboard and by touch.

### D6 — One listener per button in the existing `site/site.js`

The script keeps its single-file, no-framework shape: one `click` listener per copy button, like the nav pills above it, and the snippet read with `textContent` (so the escaped entities come back as the real `<dependency>` markup a build file needs). The copy uses `navigator.clipboard.writeText` where the page is a secure context, and falls back to a temporary `<textarea>` plus `document.execCommand("copy")` for the local `file://` preview, where the Clipboard API is unavailable. The control confirms for two seconds and then returns to its idle state.

*Alternative considered:* a clipboard library. Rejected — the browser API plus one small fallback is enough for two buttons.

### D7 — Nothing user-controlled reaches the clipboard

The copied text is the snippet's own authored content; the page has no input, no query parameter and no storage, so no less-trusted party's data can reach the clipboard. The write happens inside the click handler, so it carries the user activation the Clipboard API requires; the fallback's temporary textarea holds the same authored text and is removed in the same handler.

## Risks / Trade-offs

- **[Site version drifts from the released version]** → Mitigation: the delta spec requires the snippets to carry the released version; the README bump (already part of the release procedure) is the cue — the task list pairs the two files.
- **[Seventh pill crowds the nav bar on narrow viewports]** → Mitigation: the bar already wraps by design and collapses behind the `☰ Menu` control under 900px; one more item changes nothing structurally.
- **[The Clipboard API is unavailable outside secure contexts]** → Mitigation: the `execCommand` fallback covers the local `file://` preview, and the published site is HTTPS. A failed copy shows no confirmation rather than a false one.

## Migration Plan

Merge to `develop` → the existing Pages workflow republishes (`site/**` path filter). Rollback: revert the merge.

## Open Questions

None.
