# structured-emission Specification Delta

## ADDED Requirements

### Requirement: Message-only event with native key/value pairs
When the underlying logging runtime natively consumes SLF4J 2.x fluent logging events, the library SHALL attach every key/value pair of a log entry to the event as native key/value data, in the order encountered, and the event message SHALL contain only the logged message, with no key/value pair text.

#### Scenario: Pairs arrive as native event data
- **WHEN** an application logs an entry with key/value pairs on a fluent-capable runtime
- **THEN** the runtime receives each pair as native key/value event data, in call order, so structured encoders and key/value pattern converters can render them without parsing the message

#### Scenario: Message carries no pair text
- **WHEN** an entry with key/value pairs is emitted on a fluent-capable runtime
- **THEN** the event message equals the logged message alone, and every pair appears only once, as native key/value event data

#### Scenario: Mandatory context and IToLog objects
- **WHEN** an entry carries pairs from a mandatory context supplier or from an IToLog object
- **THEN** those pairs are attached as native key/value data exactly like explicitly passed pairs

### Requirement: Pairs on backends that cannot carry native pairs
When the underlying runtime only implements the classic SLF4J API, the library SHALL still attach every key/value pair of a log entry to the event, with each value in text form: literal backslashes, carriage returns and line feeds, and inner double quotes escaped, and the whole value wrapped in double quotes when it contains a space. The library SHALL NOT append pair text to the event message itself.

#### Scenario: Classic backend receives pairs as event data
- **WHEN** an entry with key/value pairs is logged on a classic-only backend (including the test harness)
- **THEN** the event carries one key/value pair per logged pair, and the runtime renders each pair exactly once, before the message

#### Scenario: Value with spaces is quoted
- **WHEN** a pair value on a classic-only backend contains a space
- **THEN** the attached text form is wrapped in double quotes

#### Scenario: Value without spaces stays unquoted
- **WHEN** a pair value on a classic-only backend contains no space
- **THEN** the attached text form is not wrapped in quotes

#### Scenario: Literal backslashes are escaped
- **WHEN** a pair value on a classic-only backend contains a literal backslash
- **THEN** the attached text form renders the backslash doubled, so it cannot be mistaken for an escape sequence

### Requirement: Reserved message key is renamed
A pair key equal to `message` SHALL be attached as `message2` on every backend, so that a pair cannot override the message field of a structured encoder, and the library SHALL log a warning entry that names the rename.

#### Scenario: Pair key message becomes message2
- **WHEN** an entry carries a pair whose key is `message`
- **THEN** the attached pair key is `message2` and the entry's message is unchanged

#### Scenario: Warning names the rename
- **WHEN** an entry carries a pair whose key is `message`
- **THEN** a warning entry is logged stating that the key `message` was renamed to `message2`

## MODIFIED Requirements

### Requirement: Typed values in native pairs
Native key/value pairs on a fluent-capable runtime SHALL carry the original value object — numbers, booleans, and null as their own types — rather than their string form. String values SHALL be sanitized, and a non-String value whose string form contains a carriage return or line feed SHALL be emitted as that sanitized string form instead of the original object.

#### Scenario: Numeric value stays numeric
- **WHEN** an entry with a numeric value is emitted on a fluent-capable runtime
- **THEN** the native pair carries the numeric value, and a JSON encoder renders it as a JSON number

#### Scenario: Null value stays null
- **WHEN** an entry with a null value is emitted on a fluent-capable runtime
- **THEN** the native pair carries a null value

#### Scenario: Non-String value with line breaks in its string form
- **WHEN** an entry contains a non-String value whose `toString()` contains embedded CR or LF characters
- **THEN** the native pair carries the sanitized string form

### Requirement: Log-injection hardening of emitted values
The message, pair keys and pair values SHALL have carriage returns and line feeds escaped on every backend, so neither a value nor a key can introduce forged log lines. A pair value attached in text form SHALL additionally escape inner double quotes. A value whose `toString()` fails SHALL NOT cause the entry to be dropped.

#### Scenario: Value with line breaks
- **WHEN** an entry contains a String value with embedded CR or LF characters
- **THEN** the message and the pair both render those characters escaped, producing a single log line

#### Scenario: Value whose toString() fails on the pair path
- **WHEN** a non-String value's `toString()` throws while the pair is built
- **THEN** the entry is still emitted, with the value passed through unchanged

#### Scenario: Text-form value with inner quotes
- **WHEN** a pair value attached in text form contains a double quote
- **THEN** the quote appears escaped in the rendered pair, so the value cannot terminate its own quoting

### Requirement: Exception conventions preserved
A Throwable passed to a log call SHALL be conveyed as the event's cause (full stack trace) and its root cause message SHALL appear as an "errorMessage" key/value pair — as native pair data on fluent-capable runtimes, and in text form on classic-only backends.

#### Scenario: Exception on classic backend
- **WHEN** an entry with a Throwable is logged on a classic-only backend
- **THEN** the entry carries an errorMessage pair with the root cause message in text form, and the backend records the full stack trace as the entry's error

#### Scenario: Exception on fluent-capable backend
- **WHEN** an entry with a Throwable is logged on a fluent-capable runtime
- **THEN** the event carries the Throwable as its cause and errorMessage as a native pair, and the event message contains no pair text

## REMOVED Requirements

### Requirement: Native key/value pairs for fluent-capable backends
**Reason**: The requirement demanded a formatted message that stays byte-identical to pre-2.0, which forces the pair text into the message and duplicates every pair in structured output.
**Migration**: See the added requirement "Message-only event with native key/value pairs" — the message carries only the logged message and pairs travel as native data.

### Requirement: No native pairs for classic-only backends
**Reason**: Pairs are now attached on every backend; a classic-only runtime renders them through the SLF4J fluent fallback, so the library no longer needs to inject pair text into the message.
**Migration**: On classic-only backends expect pair text in the rendered line, pairs before the message, values quoted when they contain spaces. On fluent-capable backends read pairs from the native pair data or the structured fields, not from the message.
