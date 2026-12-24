# slf4j-integration Specification

## Purpose
Defines how StructLog4J integrates with the SLF4J 2.x line: the library's compile-time compatibility contract for applications, and the ServiceLoader-based binding the test harness installs so tests capture log output.

## Requirements

### Requirement: Library works with SLF4J 2.x
All modules SHALL compile against the SLF4J 2 API line, and the published dependency tree SHALL declare a single pinned SLF4J 2.x API version so applications on SLF4J 2.x adopt StructLog4J without version conflicts.

#### Scenario: Application on SLF4J 2.x
- **WHEN** an application already using slf4j-api 2.x adds a structlog4j module
- **THEN** logging works with no SLF4J version mismatch warning at runtime

#### Scenario: Pinned API version
- **WHEN** the dependency tree of any structlog4j module is resolved
- **THEN** exactly one slf4j-api version appears, on the 2.x line

### Requirement: Test harness binds via the provider mechanism
structlog4j-test SHALL bind to SLF4J 2.x through the ServiceLoader provider mechanism: an `SLF4JServiceProvider` implementation registered in `META-INF/services`, with the legacy `StaticLoggerBinder` mechanism absent.

#### Scenario: Test log entries are captured
- **WHEN** a test logs through the SLF4J `LoggerFactory` with structlog4j-test on the classpath
- **THEN** the entries are recorded by the harness's logger factory for assertion

#### Scenario: Legacy binder absent
- **WHEN** the structlog4j-test artifact is inspected
- **THEN** no `org/slf4j/impl/StaticLoggerBinder` class exists
