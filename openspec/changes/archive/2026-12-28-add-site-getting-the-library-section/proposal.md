# Proposal

## Why

The library is now published to Maven Central (`io.github.jacek99.structlog4j:structlog4j-api`), but the site still offers only a "Show on GitHub" button — a visitor cannot add the dependency without hunting through the README. The site's original design chose that call to action precisely because nothing was published yet; that premise is obsolete. The README's "Getting the library" section now needs a mirrored section on the site.

## What Changes

- `site/index.html` gains a fifth content section, **Getting the library** (anchor `#get-the-library`), placed between the hero statement (which ends with the "Show on GitHub" button) and the Overview section. It mirrors the README section: a link to Maven Central, the Maven `<dependency>` snippet and the Gradle Kotlin DSL snippet, at the current released version.
- The top navigation gains a seventh pill, "Get the library", ahead of Overview — the project-site spec requires every anchored section to have a navigation item, and the maintainer confirmed the pill.
- Each dependency snippet carries a copy control in its top-right corner: activating it puts the exact snippet on the clipboard and confirms it in place, so a visitor can paste it straight into their build file.
- The new section uses the existing `.section .section-alt` (card surface) so the canvas/card rhythm continues unchanged: hero (canvas) → Getting the library (card) → Overview (canvas) → Usage (card) → …

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `project-site`: the main page's named sections grow from four to five — "Getting the library" comes first, before Overview — and the page states the published coordinates with Maven and Gradle dependency snippets at the current released version, linked to Maven Central. The top-navigation requirement correspondingly covers the new section's item, and the dependency snippets carry a copy control that puts the snippet on the clipboard.

## Impact

- **Files**: `site/index.html` (nav pill, new section, copy controls), `site/style.css` (the copy control's rules) and `site/site.js` (the copy behaviour). `.github/workflows/pages.yml` is untouched — the workflow's `site/**` path filter already publishes them.
- **Dependencies**: none. The clipboard comes from the browser's own API; no library is added, and no new asset, external request or script is introduced — the copy control is an inline SVG inside the existing page.
- **Content drift**: the version in the snippets (`2.0.0`) is hardcoded, exactly as the README's is — both must be bumped on each release. Recorded as a maintenance requirement in the delta spec.
- **Publication**: live on the next merge to `develop` through the existing Pages workflow; no repository setting changes.
- **Unaffected**: `maven-central-publishing` (its README documentation requirement already covers the coordinates; the site addition does not change it), the published artifact, the build and the public `ILogger` / `SLoggerFactory` API.
