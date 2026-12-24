# Design

## Context

Four flat Gradle modules (`structlog4j-api/-json/-yaml/-test`) built by a 2017-era Gradle 4 Groovy build: wrapper distribution, `buildscript`/jcenter block, dead Bintray publishing, `compile` configurations, floating version ranges, FindBugs. The test harness binds SLF4J 1.x via `org.slf4j.impl.StaticLoggerBinder`; the JSON formatter exposes `javax.json.JsonObjectBuilder` in public signatures. `mise.toml` already pins `gradle = "9.9.4"` (latest) and `java = "zulu-21"`. See proposal.md for motivation.

## Goals / Non-Goals

**Goals:**

- One command story: `gradle build` / `gradle test` with mise-provided Gradle 9.9.4, no wrapper.
- Kotlin DSL everywhere with one shared convention plugin.
- Java 21 floor; SLF4J 2.0.20; jakarta.json-api 2.1.3 + Parsson 1.1.9; all versions pinned (Spring Boot 4.2.0 cap).
- SpotBugs + FindSecBugs gate (effort=max, reportLevel=low) with every surfaced finding fixed in code.

**Non-Goals:**

- Publishing, registries, release workflow, CI (future Maven Central proposal).
- JUnit 4 → 5/6 migration; harness behavior changes beyond the binding mechanism; snakeyaml API modernization (drop-in bump only); refactors beyond what findings force.

## Decisions

Reuse-first: the two FindBugs filter XMLs, `TestLogger`/`TestLoggerFactory`, `JsonFormatter`/`YamlFormatter` logic, and Gradle's own `providers.gradleProperty` are reused; the only new code is the SLF4J provider class and its service file. No dependency is added that doesn't replace a dead one (findsecbugs-plugin replaces FindBugs' role, parsson replaces the glassfish RI, jakarta.json-api replaces javax.json).

1. **mise instead of wrapper** — deviation from the gradle-best-practices "always wrapper" rule; rationale: repo standard is mise (`mise.toml` pins gradle + JDK), the wrapper would vendorduplicate a pinned toolchain, and `mise exec`/shell shim gives the same reproducibility. Alternative rejected: system Gradle (unpinned).
2. **buildSrc convention plugin** — one `structlog4j.java-library-convention` plugin (java-library, SpotBugs, lombok, pinned Java 21 toolchain, javadoc/sources jars) applied by all four modules. Alternatives rejected: per-module duplication; root `subprojects {}` (discouraged in modern Gradle, less type-safe).
3. **Settings-level repos, properties for versions** — `settings.gradle.kts` uses `dependencyResolutionManagement { repositories { mavenCentral() } }` + `FAIL_ON_PROJECT_REPOS`; dependency versions stay in `gradle.properties` read via `providers.gradleProperty`. Alternative rejected: version catalog (only ~7 versions — indirection without payoff).
4. **Java 21 via toolchain** — `java.toolchain.languageVersion = 21`, matching mise's zulu-21 (auto-detected; no foojay resolver, no auto-download). Clear failure on older JDKs, satisfying the spec's floor requirement.
5. **SpotBugs 6.x + FindSecBugs** — `com.github.spotbugs` plugin, `spotbugsPlugins("com.h3xstream.findsecbugs:findsecbugs-plugin:1.14.0")`, effort=max, reportLevel=low, existing `findBugsIncludeFilter.xml`/`findBugsExcludeFilter.xml` reused with the legacy `BAD_PRACTICICE` typo corrected to `BAD_PRACTICE`; no exclusions are added. Findings policy: fix the code, never extend the exclusions (user decision).
6. **SLF4J 2.0.20 provider swap** — delete `StaticLoggerBinder`; add `TestSLF4JServiceProvider` in the existing `org.slf4j.impl` package (no import churn anywhere) implementing `SLF4JServiceProvider`: `getRequestedApiVersion() = "2.0.20"`, `initialize()` no-op, factory methods → `TestLoggerFactory`, marker/MDC → SLF4J's own `BasicMarkerFactory`/`BasicMDCAdapter`; registered via `structlog4j-test/src/main/resources/META-INF/services/org.slf4j.spi.SLF4JServiceProvider`. `TestLoggerFactory` is unchanged; `TestLogger` uses SLF4J's own `MessageFormatter` and supports the fluent API's varargs/throwable contract so existing recording behavior is preserved.
7. **jakarta.json migration** — imports-only rewrite in `JsonFormatter` and `JsonTestUtils`; remove unused `javax.json` imports from structlog4j-test's `TestUtils` and `YamlTestUtils` (`BasicJsonTests`/`ErrorJsonTests` have no direct JSON-P imports). Public signatures become `jakarta.json.JsonObjectBuilder`; javadoc "Glassfish JSON" → Jakarta JSON. Deps: `api("jakarta.json:jakarta.json-api:2.1.3")` (public type) + `implementation("org.eclipse.parsson:parsson:1.1.9")` (runtime RI, runtime-transitive only).
8. **Scope mapping from legacy `compile`** — structlog4j-api: `api("org.slf4j:slf4j-api:2.0.20")`; json/yaml/test: `api(project(":structlog4j-api"))` (preserves old transitivity); snakeyaml 2.7 → `implementation` in structlog4j-yaml (no public types); junit 4.13.2 → **`api`** in structlog4j-test (harness consumers' tests compile against org.junit); lombok 1.18.48 → `compileOnly` + explicit `annotationProcessor` (and test equivalents — modern Gradle no longer detects processors on the compile classpath).
9. **`withSourcesJar()` / `withJavadocJar()`** — pre-feed the future Central proposal. Javadoc retains structural doclint checks but suppresses missing-comment noise with `Xdoclint:all,-missing`; no placeholder documentation is added.
10. **gradle.properties** — `version=2.0.0-SNAPSHOT`, `group=structlog4j`, pinned dep versions; drop `org.gradle.daemon=true` (default on); add `org.gradle.parallel=true` and `org.gradle.configuration-cache=true`. Configuration cache is not enabled by default until Gradle 10, so enable it explicitly and verify it during migration.
11. **Deletions** — `gradlew`, `gradlew.bat`, `gradle/wrapper/`, root `buildscript`/Bintray/maven-plugin blocks, the timestamp `Version` class, `status` machinery, no-op `check.dependsOn test` / `build.dependsOn check` / `install` task.
12. **Docs** — AGENTS.md: stack line (Java 21, Kotlin DSL, SpotBugs, jakarta.json, SLF4J 2), `gradle build`/`gradle test` with one-line mise note. README: dead Bintray install section → "not yet published — build from source (Gradle via mise)".

## Risks / Trade-offs

- [Low-threshold SpotBugs may surface many legacy findings] → user chose fix-everything; tasks budget for it; fixes are code changes, never exclusions.
- [Gradle 9 removes plugins/features the old scripts use] → tasks ordered so the build is green before gates are tightened; migration is incremental per module.
- [JDK 21 javadoc strictness may fail the javadoc jar on 2017 javadoc] → fix the offending javadoc comments; small, contained.
- [SLF4J provider swap could silently break harness discovery] → every module's tests exercise `TestLoggerFactory`; a broken binding fails loudly.
- [Parsson/SpotBugs configuration-cache incompatibilities] → verify during migration; both support Gradle 9 as of current versions.
- [Public API type change (`javax.json`→`jakarta.json`)] → accepted break, consistent with 2.0.0 major.

## Migration Plan

1. Delete wrapper files (mise already pins Gradle).
2. Write `settings.gradle.kts`, buildSrc convention plugin, root + four module `*.gradle.kts`; delete old Groovy scripts.
3. Update `gradle.properties` (version, pins, parallel, configuration cache).
4. Provider swap in structlog4j-test; delete `StaticLoggerBinder`.
5. jakarta rewrite in structlog4j-json (+ tests).
6. Add SpotBugs + FindSecBugs at effort=max/reportLevel=low; fix every finding.
7. Clean-clone `gradle build` green; update AGENTS.md + README.
8. Rollback: revert the feature branch — no data or external systems involved.
