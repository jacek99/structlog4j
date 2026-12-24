# Tasks

## 1. Workflow skeleton (triggers, permissions, concurrency)
- [x] 1.1 Create `.github/workflows/ci.yml` — name `CI`, trigger set from design §D3 (`pull_request` on `develop` with types `opened, synchronize, reopened, ready_for_review`; `push` on `develop`), least-privilege `permissions: contents: read` + `actions: read`, and the `concurrency` group from §D9; verify the file parses with `python3 -c "import yaml; yaml.safe_load(open('.github/workflows/ci.yml'))"` and that an assertion over the parsed document confirms exactly those trigger keys/types, those two read-only permissions and the concurrency group.
- [x] 1.2 Add the single job `ci` on `ubuntu-latest` with the checkout step (`actions/checkout@v6`) and the toolchain step (`jdx/mise-action@v5`, which installs and caches the `mise.toml` pins); verify by assertion over the parsed YAML that the job's steps use those two actions in that order, and locally that `mise exec -- gradle --version` reports Gradle 9.9.4 on Java 21 — the versions the workflow will install.

## 2. Build, cache, guard and test-report steps
- [x] 2.1 Add the Gradle cache step (`actions/cache@v4` over `~/.gradle/caches`, key hashing `**/*.gradle.kts` and `gradle.properties`, plus `restore-keys`); verify the key patterns match every `*.gradle.kts` in the tree — including `buildSrc/src/main/kotlin/structlog4j.java-library-convention.gradle.kts`, whose change must invalidate the cache — by running the patterns against the file list.
- [x] 2.2 Add the build step (id `tests`) running `mise exec -- gradle clean build`; verify locally that the same command exits 0, that the SpotBugs XML reports contain zero findings, and that the JUnit XML files are written to `structlog4j-api|json|yaml/build/test-results/test/TEST-*.xml` — the module `structlog4j-test` has no tests and therefore no results directory.
- [x] 2.3 Add the guard step from design §D7 that fails with `No JUnit test results were produced` when `find . -path '*/build/test-results/test/*.xml' -print -quit` matches nothing; verify the command finds the XML files after a local build and exits non-zero in an empty directory.
- [x] 2.4 Add the report step (`dorny/test-reporter@v3`, `reporter: java-junit`, `use-actions-summary: true`, `path: '**/build/test-results/test/*.xml'`, `fail-on-error: false`, `fail-on-empty: false`, guarded by `if: ${{ !cancelled() && steps.tests.outcome != 'skipped' }}`); verify by assertion over the parsed YAML that the reporter's path covers exactly the XML files Gradle writes, that summary mode is requested explicitly, that both failure switches are off, and that the report step can never turn a green build red on its own.

## 3. Documentation
- [x] 3.1 Add a CI section to `AGENTS.md` (workflow path, the events that trigger it, that the run summary carries the per-test JUnit results, and that CI uses the same mise-pinned toolchain as a local build); verify every statement in it matches the implemented workflow file.
- [ ] 3.2 Add a CI status badge to `README.md` next to the logo, pointing at `jacek99/structlog4j`'s `ci.yml` workflow; the badge markup and its link are in place (the link targets that workflow's runs page), but the last check — that the badge image renders — is observable only after the first `develop` run on the remote, so the task stays open until then (see Workflow follow-up).

## 4. Integration, project housekeeping, security gate
- [x] 4.1 Run the `code-review-graph` update over the tree (Hard Rule 3); verify it reports success at the new head.
- [x] 4.2 Final security gate: run the full security-audit workflow (shared security-audit skill: OWASP secure-agent-playbook + Cloudflare security-audit-skill) over the completed change's diff; verify every finding is resolved — unresolved findings block completion of this change.

## Workflow follow-up
- Developer reviews and commits the change (the agent never commits — Hard Rule 1); the workflow starts automatically on the pull request against `develop`.
- Check the first CI run: the build is green, the guard step passes, the run summary lists the same test cases as the local build, and the README badge renders — this closes the remaining part of task 3.2.
- Archive the change via `openspec archive` after review and a green first run; verify the archived `ci-workflow` spec.
