# Spec Delta

## MODIFIED Requirements

### Requirement: Java 21 floor
All modules SHALL compile and test against Java 21, and the build SHALL fail with a clear error when run with an older JDK.

#### Scenario: Build on Java 21
- **WHEN** `gradle build` runs under JDK 21
- **THEN** all modules (structlog4j-api and structlog4j-test) compile and their tests pass

#### Scenario: Older JDK rejected
- **WHEN** the build is invoked with a JDK older than 21
- **THEN** it fails with a toolchain error instead of producing lower-version artifacts
