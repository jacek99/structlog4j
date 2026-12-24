# Proposal

## Why

The repository has no CI at all. Nothing verifies on the server that a pull request compiles, passes the SpotBugs/FindSecBugs gate, and passes its JUnit tests before it reaches `develop`, and no reviewer gets published evidence of the test results — every guarantee rests on the contributor's local machine. The project already has a reproducible, fully gated build (`gradle clean build` on a mise-pinned toolchain), so the missing piece is only the server-side execution and reporting of that build.

## What Changes

- **New** `.github/workflows/ci.yml` — a GitHub Actions workflow named `CI` that runs the complete build on:
  - every pull request targeting `develop` (`opened`, `synchronize`, `reopened`, `ready_for_review`) — PR creation and every push to the PR branch;
  - every push to `develop` — i.e. after a PR is merged.
- **Build command**: `mise exec -- gradle clean build` — the full gate (compile, sources/javadoc jars, SpotBugs + FindSecBugs, JUnit tests) in one command, exactly the contract the `build-system` capability already defines.
- **Toolchain parity with local development**: `jdx/mise-action@v5` installs the mise-pinned Gradle 9.9.4 and JDK 21 from `mise.toml`, so CI runs the same versions a contributor runs locally. No Gradle wrapper is introduced — the `build-system` spec forbids wrapper files in the tree.
- **Test results in the run**: `dorny/test-reporter@v3` reads Gradle's JUnit XML (`*/build/test-results/test/*.xml`) with the `java-junit` reporter and renders a per-test table into the Actions job summary of every run (passed/failed/skipped counts, failing tests, stack traces).
- **Guard against a silent no-test run**: one step asserts that at least one JUnit XML result file was produced, so a green workflow can never mean "the tests did not run".
- **Caching**: `actions/cache@v5` restores `~/.gradle/caches` between runs, keyed on the build scripts and `gradle.properties`; the mise action caches the pinned toolchain itself.
- **Concurrency**: a `concurrency` group per workflow and ref; `cancel-in-progress` is enabled for pull request runs only, so superseded PR runs are cancelled while no `develop` verification run is cancelled by a newer run. The job is bounded by `timeout-minutes: 30`.
- **Least privilege**: the workflow asks only for `contents: read` and `actions: read`. The test report is written to the job summary (dorny's `use-actions-summary: true`, set explicitly), so no `checks: write` permission is required.
- **Docs**: `AGENTS.md` gains a short CI section (where the workflow lives, when it runs, where the test results appear) so contributors and agents know the build is verified server-side; `README.md` gains a CI status badge next to the logo.
- **No build-system change**: no Gradle plugin, no new dependency, no change to any module build script, no Java source change. The workflow only drives and reports the existing build.

## Capabilities

### New Capabilities
- `ci-workflow`: how this repository verifies itself on the server — when the build runs, what it runs, and how the JUnit results are published.

### Modified Capabilities
(none — the `build-system` contract is consumed as-is, not changed; `json-formatter` and `slf4j-integration` are untouched)

## Impact

- **New file**: `.github/workflows/ci.yml` — the repository's first workflow; no `.github/` directory exists today.
- **Docs**: `AGENTS.md` (CI section) and `README.md` (CI badge).
- **Unchanged**: all `*.gradle.kts` scripts, `mise.toml`, `gradle.properties`, all Java sources and module dependencies. The `build-system`, `json-formatter` and `slf4j-integration` specs stay as they are.
- **CI cost**: the first run on a fresh cache installs the toolchain via mise and resolves all Maven Central dependencies; subsequent runs reuse the Gradle dependency cache.
- **Security**: no secrets are needed — the only credential is the default `GITHUB_TOKEN` with read-only permissions. Actions are referenced by version tag (as in the reference project), not by commit SHA.
- **Out of scope**: release/publish workflows, CI on `master` pushes, publishing to Maven Central, branch-protection rules, code-coverage reports, `workflow_dispatch` manual triggers.
