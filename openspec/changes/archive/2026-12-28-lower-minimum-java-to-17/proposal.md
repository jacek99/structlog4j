# Proposal

## Why

The library currently compiles and will publish as Java 21 bytecode, so consumers still on Java 17 — the most widely deployed LTS release — cannot use it. Lowering the minimum to 17 before the first `2.0.0` release ships avoids baking the Java 21 floor into the first published artifact, when it would become permanent for every consumer.

## What Changes

- The Java toolchain floor drops from 21 to 17:
  - `buildSrc/src/main/kotlin/structlog4j.java-library-convention.gradle.kts` sets `JavaLanguageVersion.of(17)` — compile, tests and the published artifact all target Java 17 bytecode.
  - `mise.toml` pins `java = "zulu-17"` (same Zulu vendor; Gradle stays 9.9.4, whose own minimum JVM is 17).
- Docs state Java 17 wherever they stated Java 21: `README.md` (build instructions), `AGENTS.md` (core technologies, CI description), `openspec/config.yaml` (project context).
- The `build-system` spec's "Java 21 floor" requirement becomes a Java 17 floor with the same guarantees.

No released version exists yet (`2.0.0-SNAPSHOT`), so no consumer compatibility is broken — the change only widens who can use the artifact.

## Capabilities

### New Capabilities

(none — no new system behavior is introduced)

### Modified Capabilities

- `build-system`: the "Java 21 floor" requirement changes to a Java 17 floor — all modules compile and test against Java 17, and a build invoked with an older JDK still fails with a toolchain error instead of producing higher-version-than-declared artifacts.

## Impact

- **Build config**: `mise.toml` (java pin), `buildSrc` convention plugin (toolchain `languageVersion`).
- **Docs**: `README.md`, `AGENTS.md`, `openspec/config.yaml`.
- **CI/publish workflows**: no edits — `.github/workflows/ci.yml` and `publish.yml` install the toolchain from `mise.toml`, so they follow the new pin automatically.
- **Code**: no production source changes — `structlog4j-api` uses no Java 21-only APIs (verified by search; the compile on 17 in CI is the enforcing gate). Two test sources were refactored (lambdas / named static nested classes) because javac 17 makes anonymous classes visible to SpotBugs as `SIC_INNER_SHOULD_BE_STATIC_ANON`.
- **Quality gates unchanged**: SpotBugs + FindSecBugs stay at max effort / low report level; nothing is relaxed to make the toolchain switch pass.
- **Skipped**: a consumer-facing "requires Java 17" note in the README — the README never stated a Java 21 requirement for consumers either, and the request was to reflect the change, not add new sections.
