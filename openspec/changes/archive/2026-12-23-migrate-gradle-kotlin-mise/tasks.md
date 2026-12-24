# Tasks

## 1. Toolchain and build scripts (scaffolding — no tests of its own)

- [x] 1.1 Delete `gradlew`, `gradlew.bat`, `gradle/wrapper/`; verify no wrapper files remain (`git status` clean of them) and `gradle --version` via mise reports 9.9.4 on Java 21
- [x] 1.2 Write `settings.gradle.kts` (four flat includes; `dependencyResolutionManagement` → mavenCentral + `FAIL_ON_PROJECT_REPOS`) and delete `settings.gradle`; verify `settings.gradle` is absent and the Kotlin settings file declares all four modules and the repository policy without invoking the legacy root build
- [x] 1.3 Write the buildSrc convention plugin (`structlog4j.java-library-convention`: java-library, Java 21 toolchain, lombok `compileOnly`+`annotationProcessor`, SpotBugs 6.x + findsecbugs-plugin at effort=max reportLevel=low reusing the existing `findBugsIncludeFilter.xml`/`findBugsExcludeFilter.xml` with the include-filter correction in 4.1, `withSourcesJar()`/`withJavadocJar()`); verify `gradle -p buildSrc build` compiles the convention plugin independently of the legacy root build
- [x] 1.4 Write root `build.gradle.kts` + four module `*.gradle.kts` with the pinned dependencies, SLF4J 2.0.20, jakarta.json-api 2.1.3 + parsson 1.1.9, and design §8 scopes (`api`/`implementation` mapping); delete all five Groovy `build.gradle` files; verify no `*.gradle` scripts remain and `gradle projects` still configures
- [x] 1.5 Update `gradle.properties` (`version=2.0.0-SNAPSHOT`, pinned dependency versions, `org.gradle.parallel=true`, `org.gradle.configuration-cache=true`, drop `org.gradle.daemon=true`); verify all pins present and no ranges via `grep`

## 2. SLF4J 2.x harness swap (structlog4j-test — reuses TestLoggerFactory unchanged)

- [x] 2.1 Delete `org/slf4j/impl/StaticLoggerBinder.java`; add `TestSLF4JServiceProvider` in the same `org.slf4j.impl` package (per design §6) plus `src/main/resources/META-INF/services/org.slf4j.spi.SLF4JServiceProvider`; verify `gradle :structlog4j-api:test` passes — its tests capture entries through the new provider, failing loudly if binding is broken

## 3. jakarta.json migration (structlog4j-json — imports-only, no logic changes)

- [x] 3.1 Rewrite `javax.json` → `jakarta.json` imports in `JsonFormatter` and `JsonTestUtils`; remove unused `javax.json` imports from the harness `TestUtils` and `YamlTestUtils`; update the javadoc line ("Glassfish JSON" → Jakarta JSON); verify `gradle :structlog4j-json:test` passes with Parsson resolving at runtime

## 4. Static analysis gate

- [x] 4.1 Correct `BAD_PRACTICICE` → `BAD_PRACTICE` in `findBugsIncludeFilter.xml` (a typo fix, not a new exclusion), then run `gradle check` (SpotBugs effort=max, reportLevel=low, FindSecBugs active); fix EVERY finding in code — never by extending the filter XMLs; iterate until zero findings; verify `gradle check` exits 0 with an empty findings report

## 5. Integration, docs, security gate

- [x] 5.1 Run `gradle clean build` end-to-end (javadoc + sources jars, tests, SpotBugs; fix any JDK 21 javadoc doclint failures that surface); verify exit 0 with configuration cache and parallel execution active and no warnings
- [x] 5.2 Update `AGENTS.md` (stack: Java 21, Kotlin DSL, SpotBugs, Jakarta JSON, SLF4J 2; commands `gradle build` / `gradle test` with one-line mise note) and `README.md` (dead Bintray install section → "not yet published — build from source"); verify every documented command runs exactly as written
- [x] 5.3 Run `code-review-graph` `build_or_update_graph_tool` (Hard Rule 3) over the migrated tree; verify it reports success at the new head
- [x] 5.4 Final security gate: run the full security-audit workflow (shared security-audit skill: OWASP secure-agent-playbook + Cloudflare security-audit-skill) over the completed change diff; verify every finding is resolved — unresolved findings block completion of this change

## Workflow follow-up

- Developer reviews and commits on `feature/migrate-gradle-kotlin-mise` (agent never commits — Hard Rule 1).
- Archive the change via `openspec archive` after review and the security gate is green; verify the archived specs.
