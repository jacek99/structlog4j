# Tasks
## 1. Toolchain floor
- [x] 1.1 In `buildSrc/src/main/kotlin/structlog4j.java-library-convention.gradle.kts`, change `JavaLanguageVersion.of(21)` to `of(17)` and verify the edit is the only change in the file
- [x] 1.2 In `mise.toml`, change `java = "zulu-21"` to `java = "zulu-17"` and verify `mise install` succeeds (Zulu 17 downloaded)
- [x] 1.3 Run `mise exec -- gradle clean build` and verify it compiles, tests pass, SpotBugs + FindSecBugs pass — no gate relaxed
- [x] 1.4 Verify the produced jar carries Java 17 bytecode: `mise exec -- javap -v build/libs/*-SNAPSHOT.jar` (or extract a .class file) shows `major version: 61`
- [x] 1.5 Fix the SpotBugs `SIC_INNER_SHOULD_BE_STATIC_ANON` findings that appear only on Java 17 (javac 17 emits a synthetic `this$0` in anonymous classes, javac 21 does not) without relaxing the gate: replace the anonymous `IToLog` implementations in `ErrorKeyValuePairTests` with lambdas and the two anonymous `Object` implementations in `SLoggerAwareTests` with named static nested classes, and verify `mise exec -- gradle spotbugsTest` reports zero findings

## 2. Docs
- [x] 2.1 Update `README.md` line ~311 ("Build locally with Java 21…") to Java 17 and verify the sentence still matches the mise pin
- [x] 2.2 Update `AGENTS.md` ("Java 21" in Core Technologies, "Gradle 9.9.4, Java 21" in CI) to Java 17 and verify both spots read correctly
- [x] 2.3 Update `openspec/config.yaml` project-context line ("Stack: Java 21, …") to Java 17 and verify `openspec instructions create --json` now reports Java 17

## 3. Verification
- [x] 3.1 Grep the repo for `Java 21|zulu-21` — excluding `openspec/changes/` (this change's own artifacts), `openspec/specs/` (synced from the delta at archive time) and `.agents/` (vendored third-party skills) — and verify zero matches in project files
- [x] 3.2 Re-run `mise exec -- gradle build` end-to-end a final time and verify green build + tests as the "Build on Java 17" scenario from the spec delta

## 4. Verification follow-ups

- [x] 4.1 Add a `verifyJava17Bytecode` task to the `buildSrc` convention plugin, wired into `check`, that fails unless the jar's class-file major version is 61, and verify `mise exec -- gradle clean build` runs it and stays green
- [x] 4.2 Update `design.md` (Non-Goals, Decisions, Risks) and `proposal.md` (Impact → Code) so they record the test-only refactor and the enforced older-JDK failure path, and verify the artifacts no longer claim "no source changes"

## Workflow follow-up
- Archive the change after review (openspec archive lower-minimum-java-to-17), then sync specs.
- Run `code-review-graph update` after implementation (Hard Rule 3).
