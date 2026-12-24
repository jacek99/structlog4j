# Design

## Context

The repository currently has no CI and no `.github/` directory. See `proposal.md` — Why for the motivation; the constraints that shape this design are:

- The `build-system` capability already fixes the build contract: the mise-pinned toolchain (Gradle 9.9.4, JDK 21 from `mise.toml`), **no** Gradle wrapper in the tree, Kotlin DSL build scripts, and `gradle build` = compile + sources/javadoc jars + SpotBugs/FindSecBugs (effort=max, reportLevel=low) + the unit tests. CI must consume that contract, not re-define it.
- Tests are JUnit 4 (`junit:junit:4.13.2`) in `structlog4j-api`, `structlog4j-json` and `structlog4j-yaml`; `structlog4j-test` carries no tests of its own.
- Gradle's `Test` task writes standard JUnit XML per test class to `<module>/build/test-results/test/TEST-<Class>.xml` by default — no report plugin has to be added to get machine-readable results.
- The user pointed at `https://github.com/jacek99/opencode-openspec-plugin/blob/develop/.github/workflows/ci.yml` as the behavioural reference: mise-action for the toolchain, one build step, a test-reporting step that renders the results in the run.

## Goals / Non-Goals

**Goals:**

- One workflow file, one job, that fails the build exactly as a local `gradle clean build` fails.
- The same toolchain versions in CI as on a contributor's machine (mise pins, no wrapper).
- JUnit results readable in the Actions run itself, per test case.
- Least privilege: read-only permissions, no secrets, no write access to the repository.
- Repeat runs are fast (dependency cache) and superseded runs do not burn runner minutes.

**Non-Goals:**

- Release/publish workflows, Maven Central publishing, `master`-branch CI, branch-protection rules, code coverage, manual (`workflow_dispatch`) triggers, matrix builds.
- Any change to the Gradle build scripts, the Java sources, the dependencies or the `build-system` / `json-formatter` / `slf4j-integration` specs.

## Decisions

### D1 — One workflow, one job, no matrix

`.github/workflows/ci.yml` with a single `ci` job: checkout → toolchain → cache → build → guard → report. A matrix would multiply the same build for no added signal, and splitting build and test into two workflows would duplicate the toolchain setup and double the runner minutes for one logical verification. `timeout-minutes: 30` bounds the job, so a hung build — including one from an untrusted fork pull request — cannot hold a runner for the default 360 minutes; a full build takes well under that locally.

### D2 — Toolchain via mise, not setup-java/setup-gradle

`jdx/mise-action@v5` installs the versions pinned in `mise.toml` (Gradle 9.9.4, JDK 21) and caches the toolchain between runs; the build is invoked as `mise exec -- gradle clean build`.

Alternatives rejected: `actions/setup-java` + `actions/setup-gradle` would pin versions in the workflow, duplicating `mise.toml` and drifting from it; `setup-gradle` also assumes a wrapper-centric layout that the `build-system` spec forbids in this tree. No Gradle wrapper is added.

### D3 — Trigger set mirrors the reference project

```yaml
on:
  pull_request:
    branches: [develop]
    types: [opened, synchronize, reopened, ready_for_review]
  push:
    branches: [develop]
```

`opened` = PR created, `synchronize` = PR pushed, `reopened` = a closed PR re-enters review, `ready_for_review` = a draft PR becomes reviewable — the last two are states in which the PR content has not been verified yet, so they belong in the set (the reference project includes them). `push` on `develop` covers the merge. Pushes to any other branch (e.g. `master`) deliberately do not start a run.

### D4 — Test results via `dorny/test-reporter@v3` on Gradle's own JUnit XML

```yaml
path: '**/build/test-results/test/*.xml'
reporter: java-junit
```

Gradle already writes standard JUnit XML per test class; dorny's `java-junit` parser accepts a single `<testsuite>` root (exactly Gradle's per-class file) as well as a `<testsuites>` root, so no Gradle plugin, no `jacoco`, no custom converter is needed. Adding a reporting plugin would be new machinery for a format that already exists.

Rejected: `actions/upload-artifact` alone (the user chose the rendered summary; raw XML downloads are not the goal), and a Gradle-side report plugin (extra dependency for an existing artifact).

### D5 — Job summary mode, hence no `checks: write`

dorny's `use-actions-summary: true` writes the report into the run's job summary, so the workflow needs only `contents: read` and `actions: read`. The input is set explicitly rather than left to the action's default: the workflow grants no `checks: write`, so a default that flipped to check-run mode would break the report step. The reference project also grants `checks: write` — that permission is only required for the alternative check-run mode (`use-actions-summary: 'false'`), so granting it here would be an unused write permission.

### D6 — One clear failure per cause: guard step, then report

Two separate problems, two separate mechanisms:

- *The build failed before producing results* → the report step must not add a second red step. It runs with `if: ${{ !cancelled() && steps.tests.outcome != 'skipped' }}` (as in the reference project), `fail-on-error: false` (a failing test has already failed the build) and `fail-on-empty: false` (the guard below owns the "nothing was produced" case, so the action's opaque message does not double up on it).
- *The build produced no results at all* → an explicit guard step asserts that at least one `*/build/test-results/test/*.xml` exists and fails with the message "No JUnit test results were produced". This is the only signal that a green run never means "the tests did not run".

### D7 — Guard step is plain POSIX, not bash globstar

```bash
find . -path '*/build/test-results/test/*.xml' -print -quit
```

`find` avoids depending on `shopt -s globstar` and on the shell GitHub defaults to for `run:` steps.

### D8 — Dependency cache keyed on the build scripts

`actions/cache@v5` over `~/.gradle/caches`, keyed on the hash of every `*.gradle.kts` (which covers root `settings.gradle.kts` and `buildSrc/src/main/kotlin/*.gradle.kts`) plus `gradle.properties`, with `restore-keys` falling back to the newest partial match. Only the dependency cache is stored — `~/.gradle/daemon` logs and registry state are left out, so the cache entry does not grow with every run. `v5` is the node24 release; `v4` still runs but is flagged by GitHub as deprecated.

The key must cover `buildSrc`: the convention plugin decides the dependency set (Lombok, SpotBugs, FindSecBugs), so a change there has to invalidate the cache. The mise action caches the toolchain separately with its own key — no overlap.

The Gradle *build* cache (`~/.gradle/caches/build-cache-1`) is only useful with `org.gradle.caching=true`, which this repository does not enable; what the cache buys here is dependency reuse.

### D9 — Concurrency per ref

```yaml
concurrency:
  group: ${{ github.workflow }}-${{ github.ref }}
  cancel-in-progress: ${{ github.event_name == 'pull_request' }}
```

For a pull request `github.ref` is `refs/pull/<n>/merge`, so each PR gets its own group, and the post-merge push to `refs/heads/develop` is a different group — a merge run is never cancelled by an unrelated PR run. Cancellation itself is limited to PR runs: superseded PR runs are cancelled, but no `develop` run is cancelled by a newer run, because a merged change must never end up on the integration branch without an uncancelled verification run — rapid successive merges would otherwise silently cancel the older run. A `develop` run still ends at the job `timeout-minutes` bound if it hangs.

### D10 — Actions referenced by version tag

`actions/checkout@v6`, `jdx/mise-action@v5`, `actions/cache@v5`, `dorny/test-reporter@v3` — the reference project's versions, except the cache action, which moves to `v5` because `v4` targets the deprecated node20 runtime. The user explicitly chose tags over commit SHAs; the residual supply-chain risk is recorded in Risks, and the permissions in D5 cap the blast radius.

## Risks / Trade-offs

- **[A version tag can be re-pointed to a malicious commit → a third-party action runs with the workflow's token]** → Accepted per the explicit decision (D10). Mitigations: read-only permissions and no secrets, so the worst case is a red or misleading build, not repository mutation; the action set is deliberately small and mirrors a project the user already trusts; bumps are visible in the diff when the file is touched.
- **[First run is slow: toolchain download plus full dependency resolution]** → mise caches the toolchain itself; the `~/.gradle/caches` cache removes dependency downloads from every later run.
- **[Cache staleness after a dependency change]** → the cache key hashes all build scripts and `gradle.properties`, so a version bump invalidates it; `restore-keys` only ever restores an older, still-compatible dependency set.
- **[`master` pushes are not verified]** → Accepted: `develop` is the integration branch this project develops on. Adding `master` later is a one-line trigger change plus a spec update.
- **[No coverage numbers]** → Out of scope; the gate is "the build passes".
- **[The build is slower in CI than locally]** → Accepted: SpotBugs at effort=max plus four modules is the cost of the gate.
- **[The report step can be skipped when the build step is cancelled]** → `!cancelled()` keeps the step out of the way of a deliberate cancellation, which is the intent of D9.

## Migration Plan

- One new file, `.github/workflows/ci.yml` — nothing else in the repository changes, so there is no migration to run and no state to migrate.
- The first push or PR against `develop` exercises the workflow; the developer reads the run summary to confirm the report renders and the counts match the local build.
- Rollback: delete `.github/workflows/ci.yml`. Nothing else depends on it.

## Open Questions

None — every branch was resolved with the user before finalizing.
