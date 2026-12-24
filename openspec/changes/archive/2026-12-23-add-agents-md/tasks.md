# Tasks

## 1. AGENTS.md content

- [x] 1.1 Prepend the project documentation to root `AGENTS.md` (above the existing code-review-graph section): what StructLog4J is (structured key/value, JSON, YAML logging for Java on the SLF4J API, for Logstash/Splunk/ElasticSearch consumption), the module layout (`structlog4j-api`, `structlog4j-json`, `structlog4j-yaml`, `structlog4j-test`), and the core technologies (Java 8, Gradle, SLF4J, Lombok, javax.json (JSR 353), SnakeYAML, FindBugs). Verify by reading the file: new content present and the existing MCP section unchanged below it.
- [x] 1.2 Add the build/test section (`./gradlew build`, `./gradlew test`; `check` runs FindBugs + tests and gates `build`) and verify the documented commands are the ones defined in `build.gradle` (`check.dependsOn test`, `build.dependsOn check`).
- [x] 1.3 Add the hard workflow rules per design.md decisions 2–4: agent never runs `git commit`, `push`, `merge`, or `tag` — even if asked, it declines and reminds that only the developer commits; non-trivial changes (anything beyond typo/comment/whitespace fixes and small single-file docs corrections — i.e. any code, build, or new-section/file change) must be made as an OpenSpec proposal, and OpenSpec is the primary mechanism for developing new features in this repo. Verify by re-reading the rules section against design.md.

## 2. Verification

- [x] 2.1 Run `openspec validate add-agents-md` and verify it passes with the docs-only `skip_specs` marker; confirm via `git diff --stat` that only `AGENTS.md` and `openspec/changes/add-agents-md/` were touched.

## Workflow follow-up

- Archive the change after the developer reviews the new `AGENTS.md`.
- Verify the archived result with `openspec list --specs`.
