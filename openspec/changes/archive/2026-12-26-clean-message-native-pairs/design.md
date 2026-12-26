# Design

## Context

See proposal.md — Why, for motivation.

Current emission path in `SLogger`:

- `log(Level, message, params)` runs the configured `IFormatter` to build `structuredMessage` = `message k=v k2=v2`, and builds `List<KeyValuePair> kvps` only when `slfjLogger instanceof org.slf4j.spi.LoggingEventAware`.
- The hand-off `log(level, structuredMessage, err, kvps)` calls `slfjLogger.atLevel(level).setMessage(structuredMessage)` and then `addKeyValue(k, v)` per pair. The SLF4J fluent builder exposes `setMessage(String)` only — there is no `addMessage`, so pair text and message cannot be separated once merged.
- On a logger that is not `LoggingEventAware`, slf4j-api 2.0.20 `DefaultLoggingEventBuilder` falls back to `logViaLocationAwareLoggerAPI` / `logViaPublicSLF4JLoggerAPI`, both of which call `mergeMarkersAndKeyValuePairsAndMessage`: markers, then pairs as `key=` + `safeObjectAppend(value)` (null → `null`, `toString()` failure → `[FAILED toString()]` plus a reporter error), then the message. Pairs first, message last, no quoting, no CR/LF escaping of its own.
- Logback 1.5.18 `%kvp` (`ch.qos.logback.classic.pattern.KeyValuePairConverter`) renders native pairs, double-quoting every value by default; `%kvp{NONE}` and `%kvp{SINGLE}` change that; it renders nothing when the event carries no pairs.
- The only `IFormatter` implementation left, `KeyValuePairFormatter`, just produces pair text. The JSON/YAML formatter modules were deleted in 1.x → 2.0 (commit cd561f2), so no serialization responsibility remains in the library.

## Goals / Non-Goals

**Goals:**

- The event message on pair-capable backends carries only the message; every pair appears once, as native key/value data.
- One emission path for all backends, with the value shape chosen by the capability check.
- Log-injection hardening unchanged in strength: CR/LF escaped in message, keys and values; text-form values additionally escape inner quotes; an entry is never dropped because a value's `toString()` fails.

**Non-Goals:**

- No serialization or formatting code of our own, no new dependency (SLF4J API only).
- No opt-out flag for the text form on classic backends.
- No control over pair/message order in classic text — SLF4J decides it.
- No change to key validation, `IToLog`, the mandatory context supplier, or the exception conventions.

## Decisions

### D1 — Message is the bare message; pairs travel only as native data

The fluent builder has `setMessage(String)` and nothing else, and structured encoders render `message` from it. So the pair text must not be built at all on pair-capable backends; the pair list is the single carrier.

Alternatives: keep pair text and stop attaching native pairs (keeps the duplication and loses typed fields); post-process the encoder's output (not our code, and encoder-specific).

### D2 — Pairs are attached on every backend

The `kvps` list is always built and always handed to `addKeyValue`. A classic-only backend renders them through SLF4J's own merge, which is exactly the pair text the formatter used to produce — so the formatter has no remaining job.

Alternative: keep a formatter for classic backends only. Rejected: it is the source of the duplication, it keeps a dead extension point alive, and it duplicates what SLF4J already does.

Accepted cost: on classic backends the pairs render before the message (`k=v k2=v2 message`) instead of after it. That order is SLF4J's, not ours.

### D3 — Value shape follows the capability check

- `LoggingEventAware` → typed value, exactly today's `toPairValue` behaviour: numbers, booleans and null keep their type; a String is CR/LF sanitized; a non-String whose `toString()` contains CR/LF is attached as that sanitized string; a `toString()` failure passes the value through unchanged.
- Classic-only → text form, built before attaching because SLF4J's merge prints values verbatim: literal `\` escaped as `\\` first, then CR/LF escaped (`\r`, `\n`), inner `"` escaped as `\"`, the whole text wrapped in double quotes when it contains a space. The rule applies to every value, not only `errorMessage` (1.x behaviour, confirmed during grilling: "Any value with spaces"). Null passes through unchanged and renders as `null`; a `toString()` failure passes the value through and SLF4J renders its own placeholder — the entry is never dropped.

Alternatives: quote every value on classic backends (noisier, diverges from 1.x); attach typed values everywhere (classic text would lose both quoting and CR/LF escaping, since SLF4J does neither).

### D4 — The formatter extension point is deleted, not deprecated

`IFormatter`, `KeyValuePairFormatter`, `StructLog4J.setFormatter` / `getFormatter` and the already unused `setValueFormatter` / `getValueFormatter` / `isPrimitiveOrNumber` are removed. Nothing in the repo implements or calls them besides `SLogger`, and 2.0 is already a breaking line.

Alternative: deprecate for one release. Rejected — no in-repo users, and a deprecated formatter would keep the duplicated pair text alive for anyone who sets one.

### D5 — The text form is a private helper in `SLogger`

Roughly ten lines next to the existing `sanitizeForLog` / `toPairValue`; no new class, no new package.

### D6 — Plain-text Logback patterns need `%kvp`

`%msg` now prints the message alone, so pairs appear in plain text only through `%kvp` (default: every value double-quoted, e.g. `requestId="1234"`; `%kvp{NONE}` gives the 1.x look). This is documented loudly in the README and the migration section; there is no opt-out flag (rejected during grilling).

### D7 — Hardening stays at the same boundary

Escaping happens before attaching, on both channels: message, keys and values. SLF4J's merge performs no escaping of its own, so a text-form value that reached it with raw CR/LF could forge a log line — the text form must arrive pre-escaped, and inner quotes must be escaped so a value cannot terminate its own quoting. Nothing new is logged, no value is serialized by us, and no dependency is added.

### D8 — A pair key named `message` is renamed to `message2`, with the 1.0 warning

1.0's `JsonFormatter` and `YamlFormatter` renamed a pair key `message` to `message2` and logged `WARN "Key 'message' renamed to 'message2' in order to avoid overriding default JSON message field. Please correct in your code."`, because a pair would otherwise override the encoder's own message field. With pairs attached on every backend, the collision applies everywhere, so the rename is done once at the pair-build site in `SLogger` and therefore covers native pairs and the classic text form alike. The warning fires per occurrence, as in 1.0, and is a plain SLF4J call on the underlying logger — never a structured entry through `SLogger`, so it cannot recurse.

Alternatives: rename silently (hides a key change from consumers); leave the collision to the backend (JSON can carry two `message` fields and an aggregator picks one). Both rejected in favour of 1.0 parity.

## Risks / Trade-offs

- [Plain-text Logback patterns without `%kvp` silently lose all pairs] → loud README + migration note, spec scenario, release note. This is the main consumer-visible surprise.
- [`%kvp` double-quotes every value by default, so `requestId="1234"` differs from the 1.x `requestId=1234`] → document `%kvp{NONE}`.
- [Classic text order changes to pairs-before-message] → accepted and documented; not configurable.
- [External `IFormatter` implementations stop compiling] → breaking removal on a breaking line; migration note in the README.
- [The `message` → `message2` rename changes a key some consumers already read, and the warning fires on every occurrence] → 1.0 parity, documented in the README migration notes; the warning is one plain SLF4J call per occurrence, as in 1.0.
- [Encoders may omit null-valued pairs (Logstash does)] → already the backend's choice in the existing spec; unchanged.

## Migration Plan

- README: JSON consumers read the top-level fields instead of parsing `message`; plain-text Logback patterns add `%kvp` or `%kvp{NONE}`; classic backends show pairs before the message; custom `IFormatter` implementations are deleted along with the interface.
- No data migration; rollback is a revert of the change.
