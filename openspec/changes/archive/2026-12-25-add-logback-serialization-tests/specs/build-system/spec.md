# Spec Delta
## MODIFIED Requirements
### Requirement: Java 21 floor
All modules SHALL compile and test against Java 21, and the build SHALL fail with a clear error when run with an older JDK.

#### Scenario: Build on Java 21
- **WHEN** `gradle build` runs under JDK 21
- **THEN** the single module (structlog4j-api) compiles and its tests pass

#### Scenario: Older JDK rejected
- **WHEN** the build is invoked with a JDK older than 21
- **THEN** it fails with a toolchain error instead of producing lower-version artifacts

## ADDED Requirements
### Requirement: Test-only backend dependencies stay out of the artifact
The logging backend and serialization libraries used by the test suite SHALL be declared as test-scoped dependencies only, so that the published dependency tree of the library contains neither a logging backend nor a serialization library.

#### Scenario: Published dependency tree stays free of backends
- **WHEN** the dependency tree of the published library is resolved
- **THEN** it contains no logging backend and no JSON or YAML serialization library

#### Scenario: Backend dependencies are available to the tests
- **WHEN** the test suite runs
- **THEN** the logging backend and the serializers it exercises are on the test classpath
