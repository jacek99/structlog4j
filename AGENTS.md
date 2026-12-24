<!-- code-review-graph MCP tools -->
# StructLog4J

Structured logging for Java, built on the SLF4J API. Log entries are easily parsable
key/value pairs, JSON, or YAML — designed for consumption by log-aggregation services
such as Logstash, Splunk, and ElasticSearch. Any application already using SLF4J can
adopt it with no changes to its existing logging configuration.

## Modules

- `structlog4j-api` — core `ILogger` / `SLoggerFactory` API and default key/value formatting
- `structlog4j-json` — optional JSON formatter
- `structlog4j-yaml` — optional YAML formatter
- `structlog4j-test` — SLF4J test harness (`TestLoggerFactory`) used by the other modules' tests

## Core Technologies

- Java 21
- Gradle 9.9.4 (multi-project build, Kotlin DSL, managed by mise)
- SLF4J 2.x (logging API)
- Lombok (compile-only)
- Jakarta JSON / Parsson (JSON formatter)
- SnakeYAML (YAML formatter)
- SpotBugs with FindSecBugs (static analysis)

## Building & Testing

Run `mise install` once and activate mise, then use the pinned Gradle directly:

    gradle build   # compiles and runs check: SpotBugs + FindSecBugs + tests
    gradle test

## CI

GitHub Actions workflow `.github/workflows/ci.yml` verifies every change on the server:

- **Triggers**: pull requests targeting `develop` (opened, pushed, reopened, marked
  ready for review) and pushes to `develop` after a merge.
- **Build**: `mise exec -- gradle clean build` on the same mise-pinned toolchain
  (Gradle 9.9.4, Java 21) used locally — compile, SpotBugs + FindSecBugs, tests.
- **Test results**: the run summary lists every JUnit test case with its outcome
  (Gradle's JUnit XML rendered by `dorny/test-reporter`); the run fails when the
  build produced no test results at all.

## AI Tooling

- **OpenCode — recommended default development environment.** Terminal-based coding
  agent (TUI/CLI, plus server, web and desktop clients). Project config:
  `opencode.jsonc` (registers the `code-review-graph` MCP server) and `.opencode/`
  (project skills: `grill-me`, `openspec-explore`, `openspec-propose`; agents,
  commands, plugins). Global config (providers, models, themes) lives in
  `~/.config/opencode/`.
- **code-review-graph** — MCP server exposing a knowledge graph of this repo
  (Tree-sitter AST + call/import/test edges). Query it before scanning files;
  full tool guide in "MCP Tools: code-review-graph" below. Keep it current per
  Hard Rule 3.
- **tokenade** — token-efficient CLI for exploring code and fetching docs when you
  don't yet know where things live; cheaper than reading whole files. Takes many
  targets per call — batch in one turn:
  - `tokenade map` / `map <path>` — repo or subtree structure
  - `tokenade skeleton <file…>` / `query <symbol…>` / `impact <file…>` — signatures, symbol lookup, dependents
  - `tokenade semantic "<query>"` — search by meaning
  - `tokenade read <file> --prompt "q1, q2"` — answer questions from a big document in one call
  - `tokenade web <url…>` / `search "<q>"…` — concurrent fetches/searches, one round-trip
  - `tokenade exec --lang python --script '<code>'` — capped one-shot compute over data (pipe stdin)
  - `tokenade health` — reports whether hooks are installed; if not, wrap commands: `tokenade wrap '<cmd>'`
- **OpenSpec** — spec-driven change management; specs and active changes live in
  `openspec/`. Per Hard Rule 2, non-trivial work happens as OpenSpec changes
  (`openspec new change`, then implement via its `tasks.md`). In OpenCode, drive
  the workflow with the `openspec-*` skills (`openspec-new-change`,
  `openspec-apply-change`, `openspec-verify-change`, `openspec-archive-change`, …).
- **apm (Agent Package Manager)** — installs and updates the agent skills used in
  this project. Dependencies are declared in `apm.yml` (currently
  `mattpocock/skills`, `DietrichGebert/ponytail`, `OWASP/secure-agent-playbook`,
  `cloudflare/security-audit-skill`), pinned in `apm.lock.yaml`, and deployed to
  the shared `.agents/skills/` directory. To update skills to the latest version:

        apm outdated            # see what has drifted from upstream
        apm update              # refresh refs, rewrite lockfile, redeploy
        apm update --dry-run    # preview the update plan only
        apm update -g           # update user-home skills instead of this project
        apm self-update         # update the apm CLI binary itself

## Hard Rules for Agents

1. **Never commit on your own.** The agent must never run `git commit`, `git push`,
   `git merge`, or `git tag` unless the user explicitly asks for that specific
   action in the current request. Never commit as a side effect of another task,
   never stage-and-commit to "finish up", and never infer permission from an
   earlier request or from a workflow's default steps. When a request does not
   explicitly ask for the commit, decline and remind the user that only the
   developer performs commits.
2. **OpenSpec-first development.** Any change beyond a trivial one must be made as an
   OpenSpec proposal (`openspec new change`, then implement via its `tasks.md`).
   OpenSpec is the primary mechanism for developing new features in this repo.
   Trivial = typo fixes, comment tweaks, whitespace/formatting, and small corrections
   to existing docs content in a single file. When unsure whether a change is trivial,
   make a proposal.
3. **Keep the code graph up to date.** Always run `code-review-graph update` at the
   end of every OpenSpec `tasks.md` implementation and before starting any OpenSpec
   explore or propose workflow.

---

## MCP Tools: code-review-graph

**This project has a knowledge graph. Start with the code-review-graph
MCP tools to narrow scope, then read the source.** The graph is cheaper than scanning files and
gives you structural context (callers, dependents, test coverage) that file search cannot.

### When to use graph tools FIRST

- **Exploring code**: `semantic_search_nodes_tool(include_source=True, expand_neighbors=True)`
- **Understanding impact**: `get_impact_radius_tool` instead of manually tracing imports
- **Code review**: `detect_changes_tool` + `get_review_context_tool` instead of reading entire files
- **Finding relationships**: `query_graph_tool` with callers_of/callees_of/imports_of/tests_for
- **Architecture questions**: `get_architecture_overview_tool` + `list_communities_tool`

### Verify in the source

- Answer from `include_source=True, expand_neighbors=True`; read a file only if truncated.
- Do not change code from graph output alone: for any non-trivial change,
  read the implementation and the relevant tests before concluding.
- Verify the exact source when touching behavior, database logic, migrations, retries, fallbacks,
  recovery, or compatibility code.
- When the graph and the source disagree, the source wins. The graph may be stale.
- An empty graph result can mean "not indexed" or "not statically visible", not "does not exist".

### Key Tools

| Tool | Use when |
| ------ | ---------- |
| `detect_changes_tool` | Reviewing code changes — gives risk-scored analysis |
| `get_review_context_tool` | Need source snippets for review — token-efficient |
| `get_impact_radius_tool` | Understanding blast radius of a change |
| `get_affected_flows_tool` | Finding which execution paths are impacted |
| `query_graph_tool` | Tracing callers, callees, imports, tests, dependencies |
| `semantic_search_nodes_tool` | Finding functions/classes by name or keyword |
| `get_architecture_overview_tool` | Understanding high-level codebase structure |
| `refactor_tool` | Planning renames, finding dead code |

### Workflow

1. The graph auto-updates on file changes (via hooks).
2. Use `detect_changes_tool` for code review.
3. Use `get_affected_flows_tool` to understand impact.
4. Use `query_graph_tool` pattern="tests_for" to check coverage.
<!-- /code-review-graph MCP tools -->
