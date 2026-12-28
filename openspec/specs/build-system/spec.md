# build-system Specification

## Purpose
Defines how the repository builds and verifies itself: the toolchain contributors invoke, the Java language floor, the quality gates, and the dependency-resolution rules that make builds reproducible.

## Requirements

### Requirement: Build runs on the mise-pinned Gradle
The repository SHALL build with the Gradle version pinned in `mise.toml`, invoked as plain `gradle`, and SHALL NOT contain any Gradle wrapper files.

#### Scenario: Fresh clone build
- **WHEN** a contributor with mise installed clones the repository and runs `gradle build`
- **THEN** the build completes using the pinned Gradle 9.9.4 without downloading any wrapper distribution

#### Scenario: No wrapper files
- **WHEN** the repository tree is inspected
- **THEN** no `gradlew`, `gradlew.bat`, or `gradle/wrapper/` directory exists

### Requirement: Java 17 floor
All modules SHALL compile and test against Java 17, and the build SHALL fail with a clear error when run with an older JDK.

#### Scenario: Build on Java 17
- **WHEN** `gradle build` runs under JDK 17
- **THEN** the single module (structlog4j-api) compiles and its tests pass, and the published artifact carries Java 17 bytecode

#### Scenario: Older JDK rejected
- **WHEN** the build is invoked with a JDK older than 17
- **THEN** it fails with a toolchain error instead of producing lower-version artifacts

### Requirement: Test-only backend dependencies stay out of the artifact
The logging backend and serialization libraries used by the test suite SHALL be declared as test-scoped dependencies only, so that the published dependency tree of the library contains neither a logging backend nor a serialization library.

#### Scenario: Published dependency tree stays free of backends
- **WHEN** the dependency tree of the published library is resolved
- **THEN** it contains no logging backend and no JSON or YAML serialization library

#### Scenario: Backend dependencies are available to the tests
- **WHEN** the test suite runs
- **THEN** the logging backend and the serializers it exercises are on the test classpath

### Requirement: Static analysis gates check
`gradle check` SHALL run SpotBugs with the FindSecBugs plugin at maximum effort and low report level, and SHALL fail on every finding at or above that threshold. The build SHALL be green only when zero findings exist — no new exclusions are permitted to get there.

#### Scenario: Finding fails the build
- **WHEN** analyzed code contains a defect detectable at the low report level
- **THEN** `gradle check` fails

#### Scenario: Clean build
- **WHEN** the code contains no findings
- **THEN** `gradle check` succeeds, including tests

### Requirement: Dependencies are pinned and centrally resolved
All external dependencies SHALL be declared at exact versions (no ranges) and resolved exclusively from Maven Central via the settings-level repository configuration. Repository declarations inside subprojects SHALL be rejected.

#### Scenario: Reproducible resolution
- **WHEN** two builds run at different times on the same commit
- **THEN** identical dependency versions are resolved

#### Scenario: Subproject repository rejected
- **WHEN** a subproject build script declares its own repository
- **THEN** the build fails with a project-repository policy error

### Requirement: Build scripts use the Kotlin DSL
All build logic SHALL be written in Kotlin DSL scripts and a shared buildSrc convention plugin; no Groovy build scripts SHALL remain.

#### Scenario: Groovy scripts gone
- **WHEN** the repository's build files are listed
- **THEN** every build script is a `*.gradle.kts` file and the legacy `*.gradle` scripts are absent

### Requirement: Deprecation-free build
The build SHALL emit no Gradle deprecation warnings, keeping it compatible with the next major Gradle version. A full build run with all warnings enabled SHALL end without the "Deprecated Gradle features were used" summary.

#### Scenario: Clean build with all warnings enabled
- **WHEN** `gradle clean build --warning-mode all` runs on the mise-pinned Gradle
- **THEN** the output contains no deprecation warning and no "Deprecated Gradle features were used" summary line, and the build succeeds
