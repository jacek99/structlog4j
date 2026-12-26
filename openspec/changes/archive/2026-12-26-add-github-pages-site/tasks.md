# Tasks

## 1. Reference material

- [x] 1.1 Download the Anthropic design document from `https://github.com/VoltAgent/awesome-design-md/blob/main/design-md/anthropic/DESIGN.md` to `docs/anthropic-DESIGN.md`, keeping its third-party-analysis notice and license lines intact, and verify the file exists and starts with that notice (`head -3 docs/anthropic-DESIGN.md`)

## 2. Site source

- [x] 2.1 Create `site/style.css` by copying the `:root` token block and the layout rules from the sibling repository's `site/style.css` (`~/src/opencode-openspec-plugin/site/style.css`), keeping the Anthropic palette, the 8px spacing scale, the radius scale and the font substitutes, and verify the file defines `--canvas #faf9f5`, `--hairline #dedcd1`, `--gutter 80px` and contains no `box-shadow` (`grep -c box-shadow site/style.css` returns 0)
- [x] 2.2 Create `site/site.js` by copying the sibling site's progressive-enhancement script, adapted to this site's element ids, and verify it only adds the `js` class, toggles `menu-open` on the header, mirrors the state into `aria-expanded` and closes the menu on pill click (`grep -n "innerHTML\|eval\|fetch(" site/site.js` returns nothing)
- [x] 2.3 Create `site/index.html` with the sibling's structure: a `nav-bar` header holding the `structlog4j` wordmark, a `☰ Menu` toggle and six `nav-item` pills (Overview, Usage, Formats, Migration, GitHub ↗, LinkedIn ↗) each with a `nav-item-sub` subtitle; a hero statement with a "Show on GitHub" button; sections `#overview`, `#usage`, `#formats` and `#migration`; and a footer — verify every in-page `href="#…"` has a matching `id="…"`
- [x] 2.4 Fill the four sections with curated prose and the code snippets that matter per section, plus a link to the full README on GitHub, and verify each section is shorter than the corresponding README section rather than a verbatim copy

## 3. Local preview

- [x] 3.1 Add an `[tasks.open-site]` task to `mise.toml` that removes and recreates `/tmp/opencode/dist`, copies `site/*` into it, and opens `index.html` with `xdg-open`, and verify `mise tasks` lists `open-site` and the task leaves `/tmp/opencode/dist/index.html` in place (the trailing `xdg-open` line may fail on a headless machine — verify the assembled files instead)

## 4. Publication

- [x] 4.1 Create `.github/workflows/pages.yml` that runs on `push` to `develop` filtered by the path `site/**` plus `workflow_dispatch`, with `permissions: contents: read, pages: write, id-token: write`, the `github-pages` environment, and `actions/checkout@v4` → `actions/configure-pages@v5` → assemble (`site/*` into `dist/`) → `actions/upload-pages-artifact@v3` → `actions/deploy-pages@v4`, and verify the file parses as YAML and every `uses:` is pinned to a major version (`python3 -c "import yaml;yaml.safe_load(open('.github/workflows/pages.yml'))"`)
- [x] 4.2 Enable GitHub Pages for the repository with source *GitHub Actions* (repository setting, admin rights — `gh api repos/jacek99/structlog4j/pages` must return a site with `"build_type": "workflow"`)
- [x] 4.3 Trigger the publication workflow manually (`gh workflow run pages.yml --ref develop`) and verify the run succeeds and reports a deployment URL (`gh run list --workflow pages.yml`)

## 5. Verification

- [x] 5.1 Fetch the published site over HTTP and verify the wordmark and the four section anchors are served (`curl -sS "$URL" | grep -c 'structlog4j'` and `curl -sS "$URL" | grep -c 'id="overview"\|id="usage"\|id="formats"\|id="migration"'` returns 4)
- [x] 5.2 Verify the site loads no third-party JavaScript, analytics or cookies — the only external request is the Google Fonts stylesheet (`grep -o 'src="http[^"]*"' site/index.html` returns nothing and `grep -ci 'gtag\|analytics\|cookie' site/index.html site/site.js` returns 0)
- [x] 5.3 Refresh the code knowledge graph for the finished change (`code-review-graph update`), as required by the repository's agent rules

## 6. Security gate

- [x] 6.1 Run the full security-audit workflow (shared security-audit skill: OWASP secure-agent-playbook + Cloudflare security-audit-skill) over this change's completed diff; unresolved findings block completion

## Workflow follow-up

- Archive the change after the project's review requirements are satisfied, then verify the archived result.
