# Proposal

## Why

StructLog4J has no web presence: the GitHub README is the only place the project is explained, so the product's value is invisible to anyone who lands on the repository from a search engine rather than from the README link. A small static site published through GitHub Pages gives the project an addressable front door, and the Anthropic design language plus the navigation pattern already proven in the sibling `opencode-openspec-plugin` site make that site cheap to build.

## What Changes

- Add a static website under `site/` (`index.html`, `style.css`, `site.js`) — no build step, no bundler, no server-side component.
- Apply the Anthropic design language captured in `docs/anthropic-DESIGN.md`: ivory canvas, oat surfaces, hairline rules instead of shadows, an 8px spacing base, and the sanctioned Inter / Source Serif 4 / JetBrains Mono font substitutes.
- Reproduce the sibling repository's navigation pattern: a sticky header with the project wordmark, pill items each carrying a two-line subtitle, and a `☰ Menu` toggle that collapses the bar on narrow viewports.
- The main page shows the hero statement, a "Show on GitHub" call to action (the artifacts are not published to a Maven repository yet, so there is no install snippet to show), and four anchored sections: Overview, Usage, Logging Formats, Migrating to 2.0.
- Keep a reference copy of the Anthropic design document in the repository at `docs/anthropic-DESIGN.md`.
- Add `.github/workflows/pages.yml`: assembles `site/` into the deployed artifact, publishing on pushes to `develop` that change `site/**`, plus a manual `workflow_dispatch`.
- Add a `mise` task `open-site` that assembles the site into `/tmp/opencode/dist` and opens the main page from the file system (no server, no port).
- No change to `README.md`, to the Java/Gradle build, or to the existing `ci.yml` verification workflow.

## Capabilities

### New Capabilities

- `project-site`: The project publishes a static, design-consistent website through GitHub Pages, exposing a defined navigation and main-page content, an offline local preview command, and a repeatable deployment workflow.

### Modified Capabilities

None. The existing `ci-workflow` capability covers verification runs and test-result publication only; shipping a website is a separate concern with its own triggers and permissions.

## Impact

- New files: `site/index.html`, `site/style.css`, `site/site.js`, `docs/anthropic-DESIGN.md`, `.github/workflows/pages.yml`.
- Modified file: `mise.toml` (new `open-site` task).
- Unaffected: the Java sources, the Gradle build, `README.md`, `.github/workflows/ci.yml`, the existing OpenSpec specs.
- Repository setting (one-time, needs admin): Settings → Pages → Source = GitHub Actions. GitHub Pages is enabled with source *GitHub Actions* and publishes at `https://jacek99.github.io/structlog4j/`.
- External dependency: the site loads Inter, Source Serif 4 and JetBrains Mono from Google Fonts — the same choice the sibling repository's site makes.
