# Change: clean-message-native-pairs

## Why

On a fluent-capable backend with a pair-aware encoder (Logback + `LogstashEncoder`, `YamlEncoder`), StructLog4J 2.0 writes every key/value pair twice: once as pair text inside the `message` field (the library formats `message k=v k2=v2` itself) and once as a native top-level field. StructLog4J 1.0 put only the message in `message` and every pair as a top-level field. 2.0 is a regression in JSON output shape and doubles the size of every entry.

The reason for the pair text is `IFormatter`: it existed to serialize entries to JSON/YAML. Those modules are gone, so the formatter has no serialization job left — it only produces pair text for backends that cannot carry pairs. SLF4J's own fluent fallback already does that for classic backends, which makes the formatter redundant and the duplication avoidable.

## What Changes

- **BREAKING**: On fluent-capable backends (`org.slf4j.spi.LoggingEventAware`, e.g. Logback) the event message is the bare message, with no pair text. Every pair travels only as native SLF4J key/value data, so a structured encoder renders `{"message":"This is an error","user":"Jacek","requestId":1234,"flag":true}` — the 1.0 shape.
- **BREAKING**: Pairs are attached as native key/value data on *every* backend, including classic ones (Log4j2, JBoss LogManager/Quarkus, `slf4j-simple`, `reload4j`), where SLF4J merges them into the message text itself. Plain text on those backends becomes `k=v k2=v2 message` (pairs first, message last) instead of `message k=v k2=v2`. Values containing spaces stay quoted, inner quotes and CR/LF stay escaped.
- **BREAKING**: `IFormatter`, `KeyValuePairFormatter`, `StructLog4J.setFormatter` and `StructLog4J.getFormatter` are removed, together with the already unused `StructLog4J.setValueFormatter` / `getValueFormatter` / `isPrimitiveOrNumber`. `SLogger` no longer runs a formatter; it builds the pair list and hands it to the SLF4J fluent API.
- **BREAKING**: A pair key named `message` is attached as `message2` on every backend, with a warning entry naming the rename — the 1.0 JSON/YAML rule, now applied at the single place pairs are built.
- Plain-text Logback patterns must add `%kvp` (or `%kvp{NONE}`) to keep showing pairs; `%msg` alone now prints only the message.
- Docs: `README.md` (JSON example, Logging Formats, both migration sections), `AGENTS.md` module list, `openspec/config.yaml` context.

## Capabilities

### New Capabilities
<!-- none: this change only modifies existing capabilities -->

### Modified Capabilities
- `structured-emission`: fluent-capable backends get a message-only event plus native pairs; pairs are now attached on every backend, with classic backends relying on SLF4J's own merge; values are typed on fluent backends and quoted text on classic ones; the formatter extension point is gone.
- `backend-serialization`: plain text is no longer byte-identical to pre-2.0 (fluent backends need `%kvp`, classic backends render pairs before the message); the structured `message` field holds only the message, pairs are typed top-level fields.

## Impact

- `structlog4j-api/src/main/java/com/github/structlog4j/SLogger.java` — formatter plumbing removed, pair list always built, value shape chosen per backend.
- `structlog4j-api/src/main/java/com/github/structlog4j/StructLog4J.java` — formatter and value-formatter statics removed.
- Deleted: `IFormatter`, `KeyValuePairFormatter`.
- Tests: `BackendSerializationTests`, `LogbackKeyValuePairsTests`, `SLoggerAwareTests` and the `org.slf4j.impl` harness expectations updated to the new message shape.
- No new dependencies; SLF4J API only. Log-injection hardening (CR/LF and quote escaping) is preserved on both channels.
- Consumers who set a custom `IFormatter` must migrate; consumers reading pair text out of `message` in JSON must read the top-level fields instead.
