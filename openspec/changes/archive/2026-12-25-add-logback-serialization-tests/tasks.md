# Tasks
## 1. Merge structlog4j-test into structlog4j-api
- [x] 1.1 Move the harness sources (`org.slf4j.impl.TestLogger`, `AwareTestLogger`, `LogEntry`, `TestLoggerFactory`, `TestSLF4JServiceProvider`, `com.github.structlog4j.test.TestUtils` and the `IToLog` samples) to `structlog4j-api/src/test/java`, keeping their packages, and move the provider registration to `structlog4j-api/src/test/resources/META-INF/services/org.slf4j.spi.SLF4JServiceProvider`
- [x] 1.2 Drop `testImplementation(project(":structlog4j-test"))` from `structlog4j-api/build.gradle.kts` and declare JUnit as `testImplementation` there; delete the `structlog4j-test` module directory and reduce `settings.gradle.kts` to `include("structlog4j-api")`
- [x] 1.3 Run `gradle :structlog4j-api:test` and confirm the existing harness-based tests compile and pass unchanged

## 2. Logback test dependencies
- [x] 2.1 Pin `logbackVersion=1.5.18`, `logstashEncoderVersion=8.1` and `yamlVersion=2.7` in `gradle.properties`
- [x] 2.2 Declare the three as `testImplementation` in `structlog4j-api/build.gradle.kts` (no `api`/`implementation` scope, so they stay out of the published artifact)
- [x] 2.3 Set `systemProperty("slf4j.provider", "org.slf4j.impl.TestSLF4JServiceProvider")` on the test task so the harness provider is selected deterministically

## 3. Logback serialization tests
- [x] 3.1 Add the test-scope SnakeYAML Logback encoder that renders the message and the event's native key/value pairs as a YAML mapping
- [x] 3.2 Add the parameterized test (`PLAIN_TEXT`, `JSON`, `YAML`): build a Logback `LoggerContext`, attach each format's encoder to an `OutputStreamAppender<ILoggingEvent>` writing to a `ByteArrayOutputStream` (a `ListAppender` captures events, not encoded bytes), log through `new SLogger(logbackLogger)` and assert the rendered output of each format; reset `StructLog4J`'s static state with `TestUtils.initForTesting()` in `@Before`, as every existing suite does
- [x] 3.3 Assert that the plain-text rendering is byte-identical to the pre-2.0 format, that JSON carries each pair as a top-level field with its original type (number, boolean, null), and that YAML carries each pair as a mapping entry
- [x] 3.4 Assert separately that Logback's `%kvp` pattern renders the native pairs, proving the runtime received them

## 4. Documentation
- [x] 4.1 Update `README.md`: state which runtimes consume native key/value pairs (Logback yes; Log4j2, JBoss LogManager/Quarkus, slf4j-simple, reload4j no) and mention the removal of the `structlog4j-test` module in the migration section
- [x] 4.2 Update `AGENTS.md` and `openspec/config.yaml`: one module (`structlog4j-api`), Logback and the serializers listed as test-scoped dependencies

## 5. Verification
- [x] 5.1 Run `gradle build` — compile, SpotBugs + FindSecBugs with no new exclusions, and all tests green (35 tests, 0 findings; the three findings in the new test code were fixed in the code, not excluded)
- [x] 5.2 Confirm the published dependency tree of `structlog4j-api` contains no logging backend and no serialization library (`:structlog4j-api:dependencies --configuration runtimeClasspath` lists only `slf4j-api`)
- [x] 5.3 Update the code graph (`code-review-graph update`)
- [x] 5.4 Review the diff for security regressions — diff review passed the gate with no findings (all new dependencies test-scoped, SnakeYAML loads back only with `SafeConstructor`, Jackson parses only our own JSON, no new analysis exclusions)
