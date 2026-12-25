# Design

## Context

Today `SLogger` flattens every entry through an `IFormatter` into one string and hands only that string to SLF4J (`atLevel().setMessage(formatted).log()`). The backend never sees structured data. Constraints (from proposal + user decisions):

- Public API and plain-text output must remain **byte-identical**; all existing api/test-module tests pass unmodified.
- Structured key/value data must reach capable backends natively via the SLF4J 2.x fluent API.
- structlog4j-json and structlog4j-yaml are deleted; serialization is the runtime's job.

Verified facts that shape the design:

- SLF4J 2.0.20 `DefaultLoggingEventBuilder`: for a backend that is neither `LoggingEventAware` nor fluent-native, `addKeyValue` data gets **merged into the message text** as unquoted `k=v` pairs *prepended* to the message — this would corrupt/duplicate output.
- Logback (verified on the 1.5.x line; the 1.3.0 baseline is confirmed in task 5.2): `ch.qos.logback.classic.Logger implements LoggingEventAware`; `%kvp` pattern converter ships since 1.3.0; no JSON encoder ships with Logback classic.

## Goals / Non-Goals

**Goals:**
- Byte-identical formatted message on every runtime.
- Native `KeyValuePair` data attached on fluent-capable runtimes, typed values preserved.
- Delete two modules and three serialization dependencies.
- Existing tests untouched; new coverage for the aware path; no new dependencies.

**Non-Goals:**
- No change to the public `ILogger` / `SLoggerFactory` / `StructLog4J` surface (message-formatting API stays, incl. `setFormatter` for custom message formatters).
- No JSON/YAML serialization of any kind in this library.
- No backend-specific code or documentation beyond the README migration notes.

## Decisions

### D1 — Capability branch
`SLogger` branches per entry on `slfjLogger instanceof org.slf4j.spi.LoggingEventAware` — a plain `instanceof` costs nothing and adds no state, whereas a new final field would change the signature of the Lombok-generated `SLogger(org.slf4j.Logger)` constructor.
Alternatives: always attach (rejected — proven message corruption via the SLF4J fallback merge on classic backends, including the test harness); never attach (rejected — defeats the migration).

### D2 — Dual-write on the aware path
Aware backends get `atLevel(level).setMessage(formattedMessage).addKeyValue(k, v)….setCause(e).log()`: `%msg` renders byte-identical plain text; encoders/`%kvp` additionally get real fields. Duplication of kv data in JSON output (message field + fields) is the accepted price of the byte-compat requirement; the README notes that native fields are canonical for aggregation.

### D3 — Native pair values: typed, sanitized when dirty
`addKeyValue` receives the **original value object** — numbers/booleans/null keep their types (JSON numbers, JSON null). String values and pair keys get CR/LF escaped via the existing sanitization (log-injection hardening, mirrors the message path); a non-String value whose string form contains CR/LF is emitted as that sanitized string form (added by the task 5.4 security fix, spec delta amended to match). The CR/LF probe is a second `toString()` call after the message path; a failure there passes the value through unchanged rather than dropping the entry. `StructLog4J.setValueFormatter` applies to the formatted message only — it is a message-formatting concern; applying it to native pairs would stringify everything and defeat typed fields. Documented in its Javadoc.

### D4 — Classic path: today's code, verbatim
Non-aware backends (incl. `TestLogger`) get exactly the current emission: `setMessage(formatted)` + `setCause`, no `addKeyValue`.

### D5 — Pair collection reuses the existing param loop
The existing `log()` loop already walks params, expands `IToLog`, validates keys, adds `errorMessage` for Throwables, and appends mandatory context into the formatter. It additionally appends each accepted pair to a list — allocated **only on the aware path** (classic path: zero new allocations). Uses SLF4J's own `org.slf4j.event.KeyValuePair` type; no new types.

### D6 — Aware-path testing without new dependencies
`AwareTestLogger` added to structlog4j-test next to `TestLogger`: implements `org.slf4j.Logger` by **delegation to an embedded `TestLogger`** (reuses its level filtering/formatting) plus `LoggingEventAware`, recording message, level, kvp list, and throwable from the fluent event. Api-module tests inject it through the existing `SLogger(org.slf4j.Logger)` constructor, which Lombok's `@RequiredArgsConstructor` already generates from the `slfjLogger` field — no constructor work, `SLoggerFactory` unchanged.
Alternatives: make `TestLogger` itself aware (rejected — existing tests would silently stop covering the classic path, which real old backends use); Mockito (rejected — new dependency for ~70 delegation lines; ponytail rule).

### D7 — Module deletion mechanics
Delete `structlog4j-json/` and `structlog4j-yaml/`; drop their entries from `settings.gradle.kts`; remove `jsonVersion`, `parssonVersion`, `yamlVersion` from `gradle.properties`; sweep `buildSrc` for per-module references during implementation.

### D8 — README
New **"Migrating to StructLog4J 2.0"** section: removal of the JSON/YAML modules highlighted first; users directed to the serializers of their SLF4J runtime — for Logback, the built-in `%kvp` pattern support for plain-text structured output, and an ecosystem JSON encoder such as `logstash-logback-encoder` (Logback ships no JSON encoder — the wording must not overstate). The stale "Logging Formats → JSON / YAML" sections and Overview JSON/YAML examples are rewritten.

### D9 — Repo docs stay truthful
`AGENTS.md` module list and the `openspec/config.yaml` `context:` still describe the deleted modules; both updated in this change.

### D10 — Security posture
Sanitization preserved on the message path and extended to pair keys and to any value whose string form contains CR/LF (D3). Removing jakarta.json/Parsson/SnakeYAML shrinks the attack surface. SpotBugs + FindSecBugs gate unchanged. The change's final task runs the full security-audit workflow over the diff (repo rule).

## Risks / Trade-offs

- [Aware backend not implementing `LoggingEventAware` → no native fields] → graceful degradation: output stays byte-identical, no data lost (message carries everything). Detection verified for Logback 1.5.x and 1.3.0 (task 5.2: `javap` on logback-classic 1.3.0 confirms `ch.qos.logback.classic.Logger implements LoggingEventAware`).
- [kv data duplicated in JSON output (message + fields)] → accepted (byte-compat is a hard requirement); README tells aggregators to use the fields.
- [Non-String values with hostile `toString()` rendered by `%kvp`] → CR/LF are escaped on our side since the task 5.4 fix; anything else in a hostile `toString()` is the same exposure as the wider SLF4J ecosystem (e.g. logstash `StructuredArguments`); encoders escape. Documented in README.
- [Aware-path allocation of the kvp list] → lazy, aware-only; classic path unchanged.

## Migration Plan

Library-only, stateless; ship on the already-planned 2.0.0. User migration is documented in the README section (drop formatter dependency + `setFormatter` call, configure backend encoder). Rollback: revert the branch.
