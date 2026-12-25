# Spec Delta
## MODIFIED Requirements
### Requirement: Test harness binds via the provider mechanism
The test harness SHALL bind to SLF4J 2.x through the ServiceLoader provider mechanism: an `SLF4JServiceProvider` implementation registered in `META-INF/services` within the test runtime classpath, with the legacy `StaticLoggerBinder` mechanism absent. The test task SHALL pin that provider explicitly, so the harness provider is selected deterministically even when another SLF4J provider is present on the test classpath.

#### Scenario: Test log entries are captured
- **WHEN** a test logs through the SLF4J `LoggerFactory` with the harness on the classpath
- **THEN** the entries are recorded by the harness's logger factory for assertion

#### Scenario: Legacy binder absent
- **WHEN** the test runtime classpath is inspected
- **THEN** no `org/slf4j/impl/StaticLoggerBinder` class exists

#### Scenario: Harness provider wins over other providers
- **WHEN** the test suite runs with a logging backend on the test classpath
- **THEN** SLF4J binds to the harness's provider, so the harness-based tests keep capturing entries
