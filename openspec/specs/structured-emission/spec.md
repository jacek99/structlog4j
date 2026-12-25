# structured-emission Specification
## Purpose
Defines how StructLog4J emits structured key/value data to the underlying SLF4J logging runtime: native fluent key/value pairs for runtimes that consume them, with the plain-text message remaining byte-identical to the pre-2.0 format.

## Requirements
### Requirement: Native key/value pairs for fluent-capable backends
When the underlying logging runtime natively consumes SLF4J 2.x fluent logging events, the library SHALL attach every key/value pair of a log entry to the event as native key/value data, in the order encountered, in addition to the formatted message. The formatted message itself SHALL remain byte-identical to the pre-2.0 plain-text format.

#### Scenario: Pairs arrive as native event data
- **WHEN** an application logs an entry with key/value pairs on a fluent-capable runtime
- **THEN** the runtime receives each pair as native key/value event data, in call order, so structured encoders and key/value pattern converters can render them without parsing the message

#### Scenario: Plain-text output unchanged
- **WHEN** a fluent-capable runtime renders the entry's message with a standard message pattern
- **THEN** the rendered line is byte-identical to the pre-2.0 format: message first, then space-separated key=value pairs, values quoted only when they contain spaces

#### Scenario: Mandatory context and IToLog objects
- **WHEN** an entry carries pairs from a mandatory context supplier or from an IToLog object
- **THEN** those pairs are attached as native key/value data exactly like explicitly passed pairs

### Requirement: No native pairs for classic-only backends
When the underlying runtime only implements the classic SLF4J API and would merge fluent key/value data into the message text, the library SHALL NOT attach native key/value pairs. The log entry SHALL consist solely of the formatted message, byte-identical to the pre-2.0 output.

#### Scenario: Classic backend receives no duplicated pairs
- **WHEN** an entry is logged on a classic-only backend (including the test harness)
- **THEN** the backend receives only the formatted message and the entry contains no merged or duplicated key=value data injected by the SLF4J fluent fallback

### Requirement: Typed values in native pairs
Native key/value pairs SHALL carry the original value object — numbers, booleans, and null as their own types — rather than their string form. String values SHALL be sanitized, and a non-String value whose string form contains a carriage return or line feed SHALL be emitted as that sanitized string form instead of the original object.

#### Scenario: Numeric value stays numeric
- **WHEN** an entry with a numeric value is emitted on a fluent-capable runtime
- **THEN** the native pair carries the numeric value, and a JSON encoder renders it as a JSON number, while the formatted message still shows the pre-2.0 string form

#### Scenario: Null value stays null
- **WHEN** an entry with a null value is emitted on a fluent-capable runtime
- **THEN** the native pair carries a null value, and the formatted message still shows the pre-2.0 "null" string form

#### Scenario: Non-String value with line breaks in its string form
- **WHEN** an entry contains a non-String value whose `toString()` contains embedded CR or LF characters
- **THEN** the native pair carries the sanitized string form, and the formatted message still shows the pre-2.0 escaped form

### Requirement: Log-injection hardening of emitted values
String values and pair keys SHALL have carriage returns and line feeds escaped in both the formatted message and native key/value pairs, so neither a value nor a key can introduce forged log lines. A value whose `toString()` fails while the native pair is built SHALL NOT cause the entry to be dropped.

#### Scenario: Value with line breaks
- **WHEN** an entry contains a String value with embedded CR or LF characters
- **THEN** both the formatted message and the native pair render those characters escaped, producing a single log line

#### Scenario: Value whose toString() fails on the pair path
- **WHEN** a non-String value's `toString()` throws while the native pair is built, after the message was already formatted
- **THEN** the entry is still emitted, with the value passed through unchanged

### Requirement: Exception conventions preserved
A Throwable passed to a log call SHALL be conveyed as the event's cause (full stack trace) and its root cause message SHALL appear as an "errorMessage" key/value pair — in the formatted message on all runtimes, and additionally as a native pair on fluent-capable runtimes.

#### Scenario: Exception on classic backend
- **WHEN** an entry with a Throwable is logged on a classic-only backend
- **THEN** the message ends with the errorMessage pair carrying the root cause message and the backend records the full stack trace as the entry's error

#### Scenario: Exception on fluent-capable backend
- **WHEN** an entry with a Throwable is logged on a fluent-capable runtime
- **THEN** the event carries the Throwable as its cause and errorMessage as a native pair, in addition to the byte-identical formatted message
