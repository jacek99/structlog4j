# Spec Delta

## ADDED Requirements

### Requirement: Deprecation-free build
The build SHALL emit no Gradle deprecation warnings, keeping it compatible with the next major Gradle version. A full build run with all warnings enabled SHALL end without the "Deprecated Gradle features were used" summary.

#### Scenario: Clean build with all warnings enabled
- **WHEN** `gradle clean build --warning-mode all` runs on the mise-pinned Gradle
- **THEN** the output contains no deprecation warning and no "Deprecated Gradle features were used" summary line, and the build succeeds
