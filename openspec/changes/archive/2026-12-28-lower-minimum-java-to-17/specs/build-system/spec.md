# Spec Delta

## REMOVED Requirements

### Requirement: Java 21 floor
**Reason**: The Java floor moves from 21 to 17 so consumers on the most widely deployed LTS release can use the library; the old floor requirement is replaced by a Java 17 floor with the same guarantees.
**Migration**: None — `2.0.0` has not been released, so no consumer has ever compiled against Java 21 bytecode from this library.

## ADDED Requirements

### Requirement: Java 17 floor
All modules SHALL compile and test against Java 17, and the build SHALL fail with a clear error when run with an older JDK.

#### Scenario: Build on Java 17
- **WHEN** `gradle build` runs under JDK 17
- **THEN** the single module (structlog4j-api) compiles and its tests pass, and the published artifact carries Java 17 bytecode

#### Scenario: Older JDK rejected
- **WHEN** the build is invoked with a JDK older than 17
- **THEN** it fails with a toolchain error instead of producing lower-version artifacts
