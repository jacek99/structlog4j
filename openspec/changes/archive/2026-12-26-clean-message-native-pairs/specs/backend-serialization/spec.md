# backend-serialization Specification Delta

## ADDED Requirements

### Requirement: Plain-text message holds only the message on pair-capable backends
When a pair-capable backend renders an entry with a message-only pattern, the rendered line SHALL contain the logged message alone, with no key/value pair text. Pairs SHALL appear in plain text only through the pattern's key/value pair conversion, each pair exactly once.

#### Scenario: Message-only pattern shows the message alone
- **WHEN** an entry with key/value pairs is rendered by a plain-text pattern that renders only the message
- **THEN** the rendered line equals the logged message and contains no key=value text

#### Scenario: Pair conversion renders each pair once
- **WHEN** the same entry is rendered by a plain-text pattern that also renders key/value pairs
- **THEN** the rendered line contains the message and each pair exactly once

### Requirement: Plain-text on backends without native pairs
When a backend cannot carry native key/value data, the rendered plain-text line SHALL contain every pair exactly once, before the message, as space-separated key=value tokens with values quoted only when they contain spaces.

#### Scenario: Pairs render before the message
- **WHEN** an entry with key/value pairs is rendered as plain text by a backend that cannot carry native pairs
- **THEN** the line holds the space-separated key=value pairs followed by the message, with no pair repeated

#### Scenario: Library adds no pair text to the message
- **WHEN** the same entry is rendered by that backend
- **THEN** the message itself contains no key=value text added by the library

## MODIFIED Requirements

### Requirement: Structured formats render key/value pairs as typed fields
When a backend consumes native key/value data, each pair SHALL be rendered as its own field in the structured output, and the value SHALL keep its original type — numbers stay numbers and booleans stay booleans. A null value SHALL reach the backend as a null and SHALL NOT be rendered as the string `null`; whether it appears as a null field or is omitted altogether is the backend's choice. The structured message field SHALL hold only the logged message.

#### Scenario: JSON output carries each pair as a field
- **WHEN** an entry with key/value pairs is encoded as JSON
- **THEN** the JSON document contains a field for every pair that carries a value, keyed by the pair's key, alongside the entry's message

#### Scenario: Numeric value stays a JSON number
- **WHEN** an entry carries a numeric value and is encoded as JSON
- **THEN** the field holds a JSON number, not its string form

#### Scenario: Null value never becomes the string "null"
- **WHEN** an entry carries a null value and is encoded as JSON
- **THEN** the field is either a JSON null or absent, never the string `"null"`

#### Scenario: YAML output carries each pair as a mapping entry
- **WHEN** an entry with key/value pairs is encoded as YAML
- **THEN** the YAML document contains one mapping entry per pair, keyed by the pair's key, alongside the entry's message

#### Scenario: Message field holds only the message
- **WHEN** an entry with key/value pairs is encoded as JSON or YAML
- **THEN** the message field equals the logged message and contains no key=value pair text

### Requirement: Serialization is verified against a real runtime backend
The test suite SHALL render entries through a real SLF4J runtime backend in plain text, JSON and YAML, and SHALL assert the rendered output of every format.

#### Scenario: Every format is covered
- **WHEN** the test suite runs
- **THEN** it asserts the plain-text line, the JSON fields and the YAML entries produced from the same log entry

#### Scenario: Message and pairs are asserted separately
- **WHEN** the test suite asserts a structured document
- **THEN** it asserts that the message field equals the logged message and that every pair appears as its own field

## REMOVED Requirements

### Requirement: Plain-text rendering is unchanged by the fluent hand-off
**Reason**: Plain text is no longer byte-identical to pre-2.0: the library no longer appends pair text to the message, and a backend that cannot carry native pairs renders the pairs before the message.
**Migration**: On pair-capable backends add the key/value pair conversion to plain-text patterns to keep seeing pairs. On other backends expect pairs before the message.
