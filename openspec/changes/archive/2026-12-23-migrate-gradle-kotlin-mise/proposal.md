# Proposal

## Why

The build is stranded on 2017-era tooling: Gradle 4 via a wrapper whose `buildscript` still points at the dead jcenter/Bintray chain, Groovy DSL with removed `compile` configurations, FindBugs (a dead project that cannot run on JDK 21), and floating dependency ranges (`1.7.+`, `4.+`) that make builds unreproducible. The Java 8 floor and the javax.json / SLF4J 1.x dependency lines are all EOL, which blocks modern consumers and modern contributors alike.

## What Changes

- **BREAKING** — Toolchain: Gradle 9.9.4 managed by mise (`mise.toml` already pins it); the Gradle wrapper, `gradlew`, `gradlew.bat`, and `gradle/wrapper/` are deleted. Rationale (deliberate deviation from the wrapper-everywhere convention): mise is this repo's established toolchain manager and pins the Gradle version with the same reproducibility guarantee, one less vendored binary in the tree.
- **BREAKING** — Java floor 8 → 21 (zulu-21 via mise).
- **BREAKING** — SLF4J 1.7 → 2.0.20: modules compile against slf4j-api 2.x; the test harness binding swaps `StaticLoggerBinder` for an `SLF4JServiceProvider` + `META-INF/services` resource.
- **BREAKING** — structlog4j-json migrates javax.json (JSR 353, dead line) → `jakarta.json-api` 2.1.3 with Parsson 1.1.9 as runtime implementation; public signatures change `javax.json.JsonObjectBuilder` → `jakarta.json.JsonObjectBuilder`.
- Dependencies pinned (no ranges), capped by Spring Boot 4.2.0 where it manages them: slf4j 2.0.20, lombok 1.18.48 (with explicit `annotationProcessor` declarations), snakeyaml 2.7 (verified drop-in), junit 4.13.2.
- Static analysis: FindBugs → SpotBugs + FindSecBugs plugin, `effort=max`, `reportLevel=low` (tightened from medium), both filter XMLs kept with the legacy `BAD_PRACTICICE` category typo corrected to `BAD_PRACTICE`; gates `check`. Every finding the low threshold surfaces gets **fixed, not excluded**.
- Build scripts rewritten in Kotlin DSL (`*.gradle.kts`) with a buildSrc convention plugin; repositories centralized in `settings.gradle.kts` (mavenCentral only, `FAIL_ON_PROJECT_REPOS`).
- Deleted: `buildscript` block, Bintray/jcenter references, bintray + maven plugins, `install` task, timestamp-`Version` class and `status` machinery. **No publishing of any kind in this change** (Maven Central publishing is a future proposal).
- Version → `2.0.0-SNAPSHOT`; module names unchanged.
- Docs: AGENTS.md stack/commands updated (plain `gradle build` / `gradle test`, one-line mise note); README's dead Bintray install section replaced with a "not yet published — build from source" note.
- Security hardening at source: all versions pinned, single mavenCentral repository with `FAIL_ON_PROJECT_REPOS`, the wrapper-jar download supply-chain vector removed in favor of the mise-pinned version, and FindSecBugs gating every build.

## Capabilities

### New Capabilities

- `build-system`: how this repo builds — mise-pinned Gradle 9, Kotlin DSL, Java 21 floor, SpotBugs+FindSecBugs gate at `reportLevel=low`, pinned dependency versions, and the `gradle build` / `gradle check` contract.
- `slf4j-integration`: the library's SLF4J 2.x compatibility contract, and the test-harness binding mechanism (`SLF4JServiceProvider`).
- `json-formatter`: the JSON formatter's jakarta.json-based API surface and its Parsson runtime requirement.

### Modified Capabilities

(none — the project has no existing specs)

## Impact

- **Build files**: root and subproject `build.gradle` → `*.gradle.kts` + buildSrc; `settings.gradle` → `settings.gradle.kts`; `gradle.properties` modernized (drop `org.gradle.daemon`, add parallel); wrapper files deleted.
- **Code**: `structlog4j-test` (delete `StaticLoggerBinder`, add `TestSLF4JServiceProvider` + service resource), `structlog4j-json` (javax→jakarta imports in `JsonFormatter` + its test classes), SpotBugs low-threshold findings fixed across all modules.
- **Consumers**: breaking on three axes — Java 21 runtime required, jakarta.json types in structlog4j-json's API, SLF4J 2.x line.
- **Dependencies**: slf4j-api 2.0.20, lombok 1.18.48, snakeyaml 2.7, jakarta.json-api 2.1.3, parsson 1.1.9, junit 4.13.2, findsecbugs 1.14.0.
- **Docs**: AGENTS.md, README.md.
- **Out of scope**: publishing/registry configuration, CI/release workflow, the stray `structlog4j/` directory (apm.yml leftover), JUnit 5 migration, SLF4J-harness niceties beyond the provider swap.
