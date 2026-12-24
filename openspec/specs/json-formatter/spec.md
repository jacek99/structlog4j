# json-formatter Specification

## Purpose
Defines the JSON formatter module's dependency contract for consumers: the jakarta.json-based public API surface and the JSON-P runtime that ships transitively so formatting works out of the box.

## Requirements

### Requirement: Public API uses jakarta.json types
structlog4j-json's public formatter API SHALL expose jakarta.json types, with the jakarta.json API artifact compile-transitive to consumers and no javax.json artifacts anywhere in the resolved tree.

#### Scenario: Consumer compiles against the formatter
- **WHEN** a consumer calls the JSON formatter's public API
- **THEN** the types it sees are jakarta.json types available through structlog4j-json's transitive dependencies

#### Scenario: javax.json absent
- **WHEN** structlog4j-json's dependency tree is resolved
- **THEN** no javax.json artifact appears

### Requirement: JSON-P runtime is transitive
Applications depending only on structlog4j-json SHALL receive a JSON-P runtime implementation transitively, so JSON log formatting works without any extra dependency declaration.

#### Scenario: Formatting works out of the box
- **WHEN** an application adds structlog4j-json as its only new dependency and emits structured JSON logs
- **THEN** output is produced successfully with no `JsonProvider` not-found error
