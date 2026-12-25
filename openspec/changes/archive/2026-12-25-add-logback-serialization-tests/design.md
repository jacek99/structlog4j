# Design
## Context
The 2.0 migration removed the JSON and YAML formatter modules (see `openspec/changes/archive/2026-12-24-migrate-to-slf4j-fluent-api/`). The library now emits a formatted message plus native SLF4J 2 key/value pairs and lets the runtime serialize them. Verified facts that shape this design:

- Logback 1.5.x (Spring Boot's default) implements `org.slf4j.spi.LoggingEventAware` and copies the pairs from the SLF4J event into its own `LoggingEvent` (`Logger.log(org.slf4j.event.LoggingEvent)` → `lle.setKeyValuePairs(...)`), so a Logback encoder can render them as fields.
- Logback ships no JSON and no YAML encoder. `net.logstash.logback:logstash-logback-encoder` 7.4+ renders SLF4J 2 key/value pairs as top-level JSON fields and is what the README already recommends; there is no YAML encoder for Logback anywhere in the ecosystem, so one has to be written.
- `Log4jLogger` (Log4j2's SLF4J adapter) and `org.slf4j.impl.Slf4jLogger` (JBoss LogManager, used by Quarkus) implement `LocationAwareLogger` only — they do not consume native key/value pairs, so the classic branch of `SLogger` stays live for those runtimes, and for `slf4j-simple` and `reload4j`.
- SLF4J 2.0.20 honours the `slf4j.provider` system property and then uses only that provider (`LoggerFactory.findServiceProviders()` → `loadExplicitlySpecified()`), which lets the harness provider win deterministically when a backend is on the test classpath.
- The library has never been published to Maven Central (issue #9 is open) and the `structlog4j-test` module is not mentioned in the README.

## Goals / Non-Goals
**Goals:**
- Prove that the same log entry renders correctly as plain text, JSON and YAML through a real runtime backend.
- Keep the published artifact free of any backend or serialization dependency.
- Leave the repository with one module and no duplicated test fixture.

**Non-Goals:**
- Supporting YAML output in the library itself (that is the runtime's job).
- Testing every encoder in the ecosystem; one JSON encoder and one YAML renderer are enough to pin the hand-off.
- Changing `SLogger`'s emission behaviour.

## Decisions
### D1: Merge `structlog4j-test` into `structlog4j-api`'s test sources
The harness moves to `structlog4j-api/src/test/java` (unchanged packages `org.slf4j.impl` and `com.github.structlog4j.test`) and its provider registration to `structlog4j-api/src/test/resources/META-INF/services/org.slf4j.spi.SLF4JServiceProvider`. Rationale: the library is unpublished, the module was never documented for users, and as a separate module it leaked JUnit 4 as an `api` dependency to consumers. Alternative considered: keep the module as a published harness for downstream users — rejected, there are no downstream users yet and the artifact does not exist on Maven Central.

### D2: Logback tests live in the existing `test` source set, with the provider pinned
The test task sets `systemProperty("slf4j.provider", "org.slf4j.impl.TestSLF4JServiceProvider")`, so SLF4J binds only to the harness provider even though `logback-classic` is on the classpath with its own provider. The Logback tests build their own `LoggerContext`, take a `ch.qos.logback.classic.Logger` from it and hand that logger to `new SLogger(...)`; they never call `LoggerFactory`, so the pinned provider does not affect them. Alternative considered: a separate Gradle source set with its own `Test` task, so the Logback tests could go through `SLoggerFactory` — rejected, it needs fixture plumbing (`java-test-fixtures` or duplicated `IToLog` samples) for no gain, since the SLF4J-to-backend binding is the backend's contract, not ours. Accepted gap: with the pin, `SLoggerFactory` can never return a Logback logger in this source set, so the `SLoggerFactory` → SLF4J → Logback path users actually take is not covered — only `new SLogger(logbackLogger)` is. If that path ever needs coverage, the escape hatch is a separate source set with its own `Test` task that does not pin the provider.

### D3: One parameterized test class, formats as an enum
A single JUnit 4 `@RunWith(Parameterized.class)` test is parameterized by a `PLAIN_TEXT / JSON / YAML` enum; each format supplies its Logback encoder and its assertion. Rationale: the three formats assert the same entry, so one parameterized class keeps them side by side. Alternative considered: three test classes — rejected, it duplicates the setup and the log call three times.

### D4: JSON through `logstash-logback-encoder` 8.1
`LogstashEncoder` with `setIncludeKeyValuePairs(true)` renders each native pair as a top-level JSON field (support added in 7.4); Jackson comes with it and parses the output in the assertions. Rationale: it is the ecosystem standard and the encoder the README points users to, so the test proves the documented path. Alternative considered: a hand-written JSON encoder in test scope — rejected, it would test our own writer instead of the encoder users actually configure. Measured behaviour: the encoder omits a pair whose value is null from the JSON document (the null is dropped, never written as the string `"null"`), so the assertion accepts either an absent field or a JSON null — the library still hands the null to the backend.

### D5: YAML through a small SnakeYAML encoder written in test scope
No YAML encoder exists for Logback (verified: no such artifact in the ecosystem), so the test supplies one: an `EncoderBase<ILoggingEvent>` that dumps the message and the event's native pairs as a YAML mapping using SnakeYAML 2.7 — the same library the deleted YAML module used, so the expected shape matches the old suite. The test parses the result back with SnakeYAML and asserts the entries. Alternative considered: `jackson-dataformat-yaml` — rejected, different output shape and another dependency for no gain.

### D6: Plain text is asserted byte-exact, JSON and YAML by parsed structure
The plain-text pattern (`%msg`) is asserted as an exact string, which is the regression guarantee for the pre-2.0 format. JSON and YAML are parsed and asserted field by field, because `LogstashEncoder` adds `@timestamp`, `@version`, `level`, `logger_name` and `thread_name`, which would make exact-text assertions break on encoder upgrades. A separate assertion renders `%kvp` on its own to prove the runtime received the pairs as native data (the README warns that `%msg` and `%kvp` together print every pair twice). Each format's encoder is attached to an `OutputStreamAppender<ILoggingEvent>` over a `ByteArrayOutputStream`, because a `ListAppender` captures events rather than encoded bytes. Every test resets `StructLog4J`'s static state with `TestUtils.initForTesting()` in `@Before` (mandatory-context supplier and formatter), so the exact assertions cannot inherit another suite's state. Each test also installs an MDC adapter on its own `LoggerContext` (`context.setMDCAdapter(new LogbackMDCAdapter())`) before `context.start()`, because a manually created context has none and Logback's appender then captures nothing.

### D7: Versions are pinned centrally
`gradle.properties` gains `logbackVersion=1.5.18` (the baseline `logstash-logback-encoder` 8.1 is built against, on the SLF4J 2.0.x line), `logstashEncoderVersion=8.1` and `yamlVersion=2.7`; all three are declared as `testImplementation` in `structlog4j-api`. Rationale: the build-system spec requires exact versions resolved from Maven Central.

### D8: No new SpotBugs exclusions
The static-analysis gate forbids new exclusions, so the new test code is written clean. The YAML encoder writes to the encoder's own output stream and never logs, which keeps FindSecBugs' log-injection rules out of the picture.

### D9: The harness tests stay
They cover the classic branch — the formatted message with no native pairs — which is what Log4j2, JBoss LogManager/Quarkus, `slf4j-simple` and `reload4j` users get. The Logback tests cover the fluent branch and the serialization hand-off.

### D10: Security posture of the test-only dependencies
SnakeYAML dumps the mapping, and the test loads it back with a `SafeConstructor`-based loader (`new Yaml(new SafeConstructor(new LoaderOptions()))`), so no arbitrary type instantiation is reachable. Jackson arrives with the Logstash encoder with polymorphic typing disabled. The backend dependencies are test-scoped, so none of this reaches an application.

### D11: Documentation states which runtimes consume native pairs
`README.md` gets a precise sentence: Logback consumes native key/value pairs; Log4j2's SLF4J adapter, JBoss LogManager (Quarkus), `slf4j-simple` and `reload4j` do not, so for them the pairs stay in the message text. `AGENTS.md` and `openspec/config.yaml` shrink to the single `structlog4j-api` module and mention Logback as a test-scoped dependency.

### D12: The moved harness is plain Java, not Lombok
Lombok is silently inactive for the test source set in this environment: the processor sits on the `-processorpath` yet javac emits neither an error nor the usual "no processor claimed" warning, and the Lombok-generated members are simply missing. Forked compilation cannot be enabled from the Kotlin DSL in Gradle 9.9.4, and `--add-opens` on the daemon did not help; the root cause was not identified. The moved harness classes were therefore rewritten in plain Java (final fields, explicit constructors and getters), so the test source set needs no annotation processing at all. The API module's main sources keep Lombok — it works there.

## Risks / Trade-offs
- [The pinned harness provider applies to the whole test JVM, so a future test that expects `LoggerFactory` to return a Logback logger silently gets the harness logger] → The Logback tests construct Logback loggers directly and the test class documents that; switching to a separate source set is the escape hatch.
- [The Logstash encoder's output shape can change between versions] → Assertions are on parsed fields, not exact text, and the version is pinned.
- [The YAML encoder is our own code, so it proves the pairs reach a YAML renderer, not that a particular third-party YAML encoder behaves identically] → Accepted: no such encoder exists, and the point of the test is the hand-off, not the encoder.
- [Removing the `structlog4j-test` module removes a module name that was never published] → The library was never published (issue #9 open) and the module is undocumented, so no consumer is affected.
- [Logback's `%kvp` prints the pairs again next to `%msg`] → Already documented in the README; the test asserts the two patterns separately rather than together.
