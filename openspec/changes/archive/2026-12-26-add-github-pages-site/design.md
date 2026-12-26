# Design

## Context

- StructLog4J has no website of its own (at planning time the GitHub API reported no Pages site for `jacek99/structlog4j`), so the repository's README is the only description of the project.
- The artifacts are **not** published to a Maven repository (see "Building from source" in the README), so the page cannot advertise a `dependency` snippet — the hero carries a "Show on GitHub" call to action instead.
- A finished, proven implementation of the same visual language already exists in the sibling repository `jacek99/opencode-openspec-plugin`: `site/index.html`, `site/style.css`, `site/site.js`, `.github/workflows/pages.yml` and the `open-site` mise task. That site's `style.css` is itself a direct transcription of the Anthropic design tokens, so copying it is copying the design language, not copying a lookalike.
- The Anthropic design document is third-party analysis from `VoltAgent/awesome-design-md` (`design-md/anthropic/DESIGN.md`); it carries its own `analyzedBy` and license lines, which are kept verbatim in the copy stored in this repository.

## Goals / Non-Goals

**Goals:**

- A static site that GitHub Pages can serve as-is — no bundler, no build step, no server-side component.
- A navigation bar with the same structure and behaviour as the sibling site's: wordmark, pill items with two-line subtitles, `☰ Menu` collapse on narrow viewports.
- Every colour, spacing and type value traceable to the Anthropic design document kept in `docs/anthropic-DESIGN.md`.
- One command that assembles and opens the site locally, with no server and no port.
- A publication workflow that runs only when the site actually changes.

**Non-Goals:**

- No `README.md` change (the site is reachable from the repository's Pages address and GitHub's repository sidebar).
- No Maven publication, no search indexing, no analytics, no cookie/consent banner, no dark mode, no JS framework, no extra page split (`screenshots.html` equivalent) — StructLog4J has no screenshot gallery to show.
- No site-wide search, no i18n, no sitemap or robots tuning.

## Decisions

### D1 — The site is static files under `site/`

`site/index.html`, `site/style.css`, `site/site.js`. Nothing to compile, so the workflow's "assemble" step is a copy and the site cannot drift from what a contributor sees locally.

*Alternative considered:* a static-site generator (MkDocs/Jekyll/Astro). Rejected — a generator adds a dependency, a lockfile and a build step to a Java repository whose entire toolchain is mise + Gradle, for four sections of content.

### D2 — Design tokens are copied from the sibling site, the design document is the reference

The `:root` block of the sibling's `style.css` already carries every Anthropic value (`--canvas #faf9f5`, `--surface-card #f5f4ed`, `--surface-strong #e8e6dc`, `--surface-dark #141413`, `--hairline #dedcd1`, `--hairline-strong #c2c0b6`, `--hairline-dark #3d3d3a`, `--ink #141413`, `--ink-muted #5e5d59`, `--ink-subtle #87867f`, `--ink-faint #b0aea5`, `--control-dark #262624`, `--charcoal #30302e`, the 8px spacing scale up to `--gutter 80px` / `--section 96px`, the radius scale 4/8/10/12/16/9999px, and the `--sans`/`--serif`/`--mono` stacks) and the "no shadows, depth from tone steps" rule. That block is copied verbatim, with the comment block naming `docs/anthropic-DESIGN.md` as its source.

*Alternative considered:* re-deriving the tokens from the YAML block inside the design document. Same values, more transcription risk — the document stays the human-readable reference, the CSS stays the machine-readable one.

### D3 — Navigation markup and progressive enhancement mirror the sibling

```html
<header class="nav-bar">
  <div class="container nav-bar-inner">
    <a class="wordmark" href="index.html">structlog4j</a>
    <button class="nav-pill nav-menu-toggle" aria-expanded="false" aria-controls="nav-pills">☰ Menu</button>
    <nav class="nav-pills" id="nav-pills">
      <div class="nav-item">
        <a class="nav-pill" href="#overview">Overview</a>
        <div class="nav-item-sub">Structured<br>Logging</div>
      </div>
      ...
    </nav>
  </div>
</header>
```

`site.js` adds the `js` class to `<html>` on load, so the CSS collapse (`html.js .nav-bar .nav-pills { display: none }`) applies **only** once the script has run; a JS-disabled phone keeps the wrapped, always-visible pills. The script toggles `menu-open` on the header, mirrors the state into `aria-expanded`, and removes `menu-open` when any pill is chosen.

*Alternative considered:* a CSS-only collapse (checkbox hack / `:target`). Rejected — it needs no script but has no accessible expanded state and breaks the "close after a destination is chosen" behaviour without extra CSS gymnastics.

### D4 — Six navigation pills, one per content area plus the two external links

`Overview` (Structured / Logging), `Usage` (Key/Value / Pairs), `Formats` (JSON Encoding), `Migration` (Upgrading / to 2.0), `GitHub ↗` (Get the code), `LinkedIn ↗` (Author / Profile). Same pill-plus-subtitle rhythm and the same trailing external links as the sibling site; the bar wraps rather than truncating.

### D5 — One page, four anchored sections

`#overview`, `#usage`, `#formats`, `#migration`, each with the sibling's `section-count-bar` label, `section-title` and `section-intro` shape, so the page reads like the sibling's. Section links work as plain in-page anchors — no script needed.

### D6 — Curated landing content, not a README port

Hero statement + call to action ("Show on GitHub" button, the sibling's `.install-strip` / `.button-primary` shapes), then four condensed sections each carrying the code snippets that matter, and a link to the full README on GitHub. The page states the product's value; the README stays the authoritative reference.

*Alternative considered:* rendering every README section verbatim. Rejected — a documentation-shaped page that duplicates the README and drifts from it.

### D7 — Publication mirrors the sibling's `pages.yml`

`.github/workflows/pages.yml`: `push` to `develop` filtered by path `site/**`, plus `workflow_dispatch`; `permissions: contents: read, pages: write, id-token: write`; `concurrency: {group: pages, cancel-in-progress: false}`; `actions/checkout@v4` → `actions/configure-pages@v5` → assemble (`site/*` → `dist/`) → `actions/upload-pages-artifact@v3` → `actions/deploy-pages@v4`; `environment: github-pages`.

Publishing requires a **one-time repository setting** that only an admin can make: Settings → Pages → Source = *GitHub Actions*.

*Alternative considered:* publishing from a branch with the legacy Jekyll build. Rejected — it re-runs Jekyll over files that are already static, and Jekyll silently ignores paths beginning with `_`.

### D8 — Local preview is a mise task, not a server

`mise.toml` gains:

```toml
[tasks.open-site]
description = "Assemble the deployable site (site/ pages), then open it from the file system (no server, no port)"
run = """
rm -rf /tmp/opencode/dist
mkdir -p /tmp/opencode/dist
cp -r site/* /tmp/opencode/dist/
xdg-open /tmp/opencode/dist/index.html
"""
```

Same shape as the sibling's task. `xdg-open` is the Linux opener; on macOS the assembled directory is still browsable manually (`open /tmp/opencode/dist/index.html`).

### D9 — Security posture reviewed at source

- **No injection surface.** The site renders authored, in-repo content only; there is no form, no query-parameter handling, no user data. `site.js` only toggles a CSS class and sets an attribute — no `innerHTML`, no `eval`, no dynamic script loading.
- **Third-party assets.** The Google Fonts stylesheet is the only external request; it reveals visitor IPs to Google and is a supply-chain surface. Mitigation: no third-party JavaScript, no analytics and no cookies are loaded, so the site stays a single origin apart from the font request; the font stack declares local fallbacks so the page is fully readable when the request fails. The fonts are OFL-licensed, so self-hosting remains available later without a licensing question.
- **Workflow.** Least-privilege permissions, action versions pinned to major tags, no `pull_request_target`, no secrets, no `pull_request` trigger — the artifact is built only from `develop` content, and the deployment uses the Pages OIDC token rather than a long-lived token.
- **Publishing trust.** A merge to `develop` can publish content to the public site, so branch protection with review on `develop` is the control that matters here.
- **Supply chain.** No new runtime dependency is added to the repository — the site introduces none, and the build stays on the existing mise-pinned toolchain.

## Risks / Trade-offs

- **[Site copy drifts from the README]** → Mitigation: the page carries curated summaries and links to the README for the authoritative text; no section is a verbatim copy.
- **[Nothing is published until an admin enables Pages for the workflow]** → Mitigation: the deployment step lists it as a prerequisite, and the manual `workflow_dispatch` proves the wiring once it is set.
- **[Fonts fail to load]** → Mitigation: local fallbacks in every font stack; the page never depends on the download for layout.
- **[`xdg-open` does not exist on macOS]** → Mitigation: the task fails only at the last line, after the site is assembled; the printed dist path still works.

## Migration Plan

No existing behaviour changes. Rollout: merge the change to `develop` → the workflow assembles and publishes → the site is live at the repository's Pages address (by default `https://jacek99.github.io/structlog4j/`, subject to the Pages setup). Rollback: revert the merge on `develop` (the next run republishes the previous content) or disable the workflow; the Pages environment also keeps previous deployments that can be re-selected.

## Open Questions

- Whether to also point the repository's GitHub *About → homepage* field at the Pages address — a manual, admin-only step that changes no spec and no task ordering.
