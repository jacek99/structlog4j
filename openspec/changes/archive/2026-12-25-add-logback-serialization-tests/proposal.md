# Proposal
## Why
The 2.0 rewrite dropped the JSON and YAML formatter modules: serialization now belongs to the logging runtime, and the library only hands it native key/value pairs. The test suite no longer proves that — the JSON/YAML suites died with their modules, and the remaining tests only assert the plain-text message through a test harness. The central promise of 2.0 ("the runtime serializes it, not us") is therefore untested. This change adds a Logback-backed suite that renders the same entry as plain text, JSON and YAML and asserts each output, and folds the leftover test module into the main module.

## What Changes
- **BREAKING**: the `structlog4j-test` module is removed; its harness (`TestLogger`, `AwareTestLogger`, `LogEntry`, `TestLoggerFactory`, `TestSLF4JServiceProvider`, `TestUtils`, the `IToLog` samples) moves into the `structlog4j-api` test sources, and the repository builds a single module.
- A new Logback-backed test suite in `structlog4j-api` renders one log entry as plain text, JSON and YAML and asserts the result of each format, driven by a single parameterized test.
- JSON rendering is exercised with `logstash-logback-encoder` — the encoder the README already points users to. YAML rendering uses a small SnakeYAML-based Logback encoder in test scope, because no YAML encoder for Logback exists.
- Logback, the JSON encoder and SnakeYAML are test-scoped dependencies; none of them reaches the published artifact.
- The test task pins the SLF4J provider explicitly, so the harness provider is selected deterministically even with a logging backend on the test classpath.
- The harness tests stay: they cover the classic (non-fluent) backend branch that Log4j2, JBoss LogManager/Quarkus, `slf4j-simple` and `reload4j` users hit.
- Docs: the module list in `AGENTS.md` and `openspec/config.yaml` shrinks to one module; the README states precisely which runtimes consume native key/value pairs.

## Capabilities
### New Capabilities
- `backend-serialization`: how a runtime backend renders the library's structured output — plain text, JSON and YAML — and what the test suite guarantees about that hand-off.

### Modified Capabilities
- `build-system`: one module instead of two, and the logging-backend dependencies used by the test suite stay out of the published artifact.
- `slf4j-integration`: the SLF4J provider harness moves into the `structlog4j-api` test sources and is selected explicitly by the test task.

## Impact
- Affected code: `settings.gradle.kts`, `gradle.properties`, `structlog4j-api/build.gradle.kts`, `findBugsExcludeFilter.xml` (no new exclusions allowed), the new test sources, and the removal of the `structlog4j-test` module directory.
- Affected API: none. The published `structlog4j-api` artifact keeps the same public API and the same single pinned SLF4J 2.x dependency; it gains no backend dependency.
- Affected tests: the existing harness-based tests move unchanged into `structlog4j-api/src/test/java`; new Logback-backed tests are added alongside them.
- Affected docs: `README.md` (migration section and the statement about native key/value pairs), `AGENTS.md`, `openspec/config.yaml`.
- Consumers: the library has never been published to Maven Central (issue #9 is open), so removing the `structlog4j-test` module breaks no released artifact.
