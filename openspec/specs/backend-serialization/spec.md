# backend-serialization Specification
## Purpose
Defines how the logging runtime renders the library's structured output: the plain-text message stays byte-identical to the pre-2.0 format, and a backend that consumes native key/value pairs renders them as separate, typed fields in structured formats such as JSON and YAML.

## Requirements
### Requirement: Plain-text rendering is unchanged by the fluent hand-off
When a runtime renders the entry's message with a plain-text pattern, the rendered text SHALL be byte-identical to the pre-2.0 format, and the presence of native key/value data SHALL NOT alter it.

#### Scenario: Message text is byte-identical to the pre-2.0 format
- **WHEN** an entry with key/value pairs is rendered by a plain-text message pattern
- **THEN** the rendered line equals the pre-2.0 format exactly: the message first, then space-separated key=value pairs, values quoted only when they contain spaces

#### Scenario: Native key/value data does not change the message
- **WHEN** an entry carries native key/value data and is rendered by a plain-text message pattern
- **THEN** the rendered message contains no extra, duplicated or reordered key/value text

### Requirement: Structured formats render key/value pairs as typed fields
When a backend consumes native key/value data, each pair SHALL be rendered as its own field in the structured output, and the value SHALL keep its original type — numbers stay numbers and booleans stay booleans. A null value SHALL reach the backend as a null and SHALL NOT be rendered as the string `null`; whether it appears as a null field or is omitted altogether is the backend's choice.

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

### Requirement: Serialization is verified against a real runtime backend
The test suite SHALL render entries through a real SLF4J runtime backend in plain text, JSON and YAML, and SHALL assert the rendered output of every format.

#### Scenario: Every format is covered
- **WHEN** the test suite runs
- **THEN** it asserts the plain-text line, the JSON fields and the YAML entries produced from the same log entry
