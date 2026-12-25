# Proposal

## Why

SLF4J 2.x's fluent API (`atLevel().setMessage(...).addKeyValue(...)`) can carry
structured key/value data natively to modern backends (verified: Logback's
`ch.qos.logback.classic.Logger` implements `LoggingEventAware` on the 1.5.x
line; the 1.3.0 baseline is confirmed during implementation — task 5.2.
Runtimes whose adapters are not fluent-capable keep the classic path).
StructLog4J currently flattens
everything into a pre-formatted message string and maintains its own JSON and
YAML serializers — duplicating what the backend/encoder ecosystem now does
better. Migrating the internals to the fluent API deletes two modules of
custom serialization code while keeping the public API and plain-text output
byte-identical, on the already-planned 2.0.0 major version.

## What Changes

- **SLogger emission internals** (transparent to users):
  - When the underlying SLF4J logger implements `LoggingEventAware`
    (e.g. Logback; verified on 1.5.x): call `atLevel(level).setMessage(<formatted message>)
    .addKeyValue(k, v)...setCause(e).log()` — the rendered plain-text message
    (`%msg`) stays byte-identical to 1.x, and backends additionally receive
    real `KeyValuePair` data for `%kvp` / structured JSON encoders.
  - When it does not (classic-only backends, incl. the structlog4j-test
    harness): emit exactly as today — `setMessage(<formatted message>)` only,
    no `addKeyValue` (SLF4J's `DefaultLoggingEventBuilder` fallback would
    merge unquoted `k=v` pairs into the message and duplicate data).
  - `KeyValuePairFormatter` remains the default message formatter;
    `IFormatter`, `StructLog4J.setFormatter`, `setValueFormatter`,
    `IToLog`, and the mandatory-context supplier are unchanged.
- **BREAKING**: delete the `structlog4j-json` and `structlog4j-yaml` modules
  (`JsonFormatter`, `YamlFormatter`, and the jakarta.json / Parsson /
  SnakeYAML dependencies). JSON/YAML serialization is delegated to the
  logging runtime.
- **BREAKING** (consequence): `StructLog4J.setFormatter(JsonFormatter/YamlFormatter)`
  disappears with the modules. Users needing JSON/YAML output configure
  their backend's encoder instead.
- Tests: all existing `structlog4j-api` and `structlog4j-test` tests pass
  unmodified (the harness is classic-only, exercising the byte-identical
  path). New tests cover the `LoggingEventAware` dual-write path via a
  fake aware logger added to structlog4j-test.
- README: new **"Migrating to StructLog4J 2.0"** section explaining the
  changes — highlighting the removal of the JSON and YAML modules and
  directing users to the serializers shipped with their logging runtime
  (Logback or any other SLF4J API implementation). The now-stale "Logging
  Formats → JSON / YAML" sections and the JSON/YAML examples in the
  Overview are rewritten accordingly. Note for accuracy: plain Logback
  ships `%kvp` pattern support but no JSON encoder — JSON users need the
  ecosystem-standard `logstash-logback-encoder`; the README wording must
  not overstate what Logback ships.
- Security: CR/LF sanitization of values in the formatted message is
  preserved; whether/how sanitization applies to the `addKeyValue` values
  is a design decision (log-injection hardening, FindSecBugs gate).
  Removing three serialization dependencies shrinks the attack surface.

## Capabilities

### New Capabilities

- `structured-emission`: how SLogger emits structured key/value data to the
  SLF4J backend — native fluent `addKeyValue` delegation for capable
  backends, with the plain-text message byte-identical to the pre-2.0
  format and no structured emission where the backend would corrupt the
  message.

### Modified Capabilities

- `json-formatter`: both requirements REMOVED — the module and its
  out-of-the-box JSON-P contract are deleted; serialization is delegated
  to the logging runtime.
- `build-system`: the "Java 21 floor" scenarios reference "all four
  modules"; updated to the reduced two-module layout (`structlog4j-api`,
  `structlog4j-test`).

## Impact

- **Code**: `SLogger.java` (emission rewrite around a capability branch);
  structlog4j-test (new `LoggingEventAware` fake logger + tests); delete
  `structlog4j-json/` and `structlog4j-yaml/`; `settings.gradle.kts` module
  list; `gradle.properties` (json/parsson/yaml versions removed);
  `README.md`.
- **Dependencies removed**: jakarta.json-api, Parsson, SnakeYAML.
- **Users**: plain-text users — zero change, zero recompile differences
  (API identical). JSON/YAML formatter users — one-time migration to
  backend encoders, documented in the README migration section.
- **CI**: unchanged workflow; fewer modules to build.
