# Tasks

## 1. Site section and navigation

- [x] 1.1 In `site/index.html`, insert a seventh `nav-item` pill `Get the library` (subtitle `Maven<br>Central`) ahead of the Overview item, and verify every in-page `href="#…"` still has a matching `id="…"` in the file
- [x] 1.2 In `site/index.html`, insert `<section class="section section-alt" id="get-the-library">` between the `hero-statement` and the `#overview` section, with the `section-count-bar` label `GETTING THE LIBRARY`, a `section-title`, a `section-intro` linking Maven Central (`target="_blank" rel="noopener"`), and `.code-block` Maven XML and Gradle Kotlin snippets — reusing only existing classes, no `style.css` / `site.js` change — and verify the coordinates and version match the README's "Getting the library" section and `gradle.properties` (`io.github.jacek99.structlog4j:structlog4j-api:2.0.0`), and that in document order the section sits after the "Show on GitHub" button and before Overview
- [x] 1.3 Verify the rendered page with the existing preview task (`mise run open-site`, or inspect the files it assembles under `/tmp/opencode/dist` when `xdg-open` is unavailable): the new section shows the card surface between the canvas hero and the canvas Overview, the new pill scrolls to it, and each dependency snippet carries its copy control

## 2. Copy control

- [x] 2.1 In `site/index.html`, wrap each of the two dependency snippets in `<div class="code-wrap">` and add a `<button class="copy-button" type="button" aria-label="…">` holding an inline SVG copy glyph plus a check glyph, and verify the snippet text is unchanged (the pasted text is the real `<dependency>` markup) and that both buttons carry an accessible label
- [x] 2.2 In `site/style.css`, add the `.code-wrap` positioning and the `.copy-button` rules built from the existing design tokens (hairline border, no shadow, `--surface-card` background, glyph swap for the copied state), and verify `grep -c box-shadow site/style.css` returns 0
- [x] 2.3 In `site/site.js`, add a `click` listener per copy button that copies the snippet's `textContent` (`navigator.clipboard.writeText`, with a `document.execCommand("copy")` fallback for insecure contexts) and confirms the copy for two seconds, and verify `grep -n "innerHTML\|eval\|fetch(" site/site.js` returns nothing

## 3. Verification

- [x] 3.1 Verify no new external request or script was introduced beyond the Maven Central anchor: `grep -o 'src="http[^"]*"' site/index.html` returns nothing and `grep -ci 'gtag\|analytics\|cookie' site/index.html site/site.js` returns 0
- [x] 3.2 Refresh the code knowledge graph for the finished change (`code-review-graph update`), as required by the repository's agent rules

## 4. Security gate

- [x] 4.1 Run the full security-audit workflow (shared security-audit skill: OWASP secure-agent-playbook + Cloudflare security-audit-skill) over this change's completed diff; unresolved findings block completion

## Workflow follow-up

- Merge to `develop` lets the existing Pages workflow (`site/**` path filter) publish the section; verify the live page serves `id="get-the-library"` (`curl -sS "$URL" | grep -c 'get-the-library'`).
- Archive the change after the project's review requirements are satisfied, then verify the archived result.
