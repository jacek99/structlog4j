# Spec Delta

## REMOVED Requirements

### Requirement: Public API uses jakarta.json types
**Reason**: The structlog4j-json module is deleted in 2.0. JSON serialization is delegated to the logging runtime's own serializers (e.g. Logback's key/value support and ecosystem JSON encoders).
**Migration**: Remove the structlog4j-json dependency and the `StructLog4J.setFormatter(JsonFormatter.getInstance())` call; configure your backend's JSON encoder instead (for Logback, the ecosystem-standard logstash-logback-encoder, which renders SLF4J key/value pairs as JSON fields).

### Requirement: JSON-P runtime is transitive
**Reason**: The structlog4j-json module no longer exists, so it ships no transitive runtime.
**Migration**: Declare the JSON encoder of your logging runtime explicitly as an application dependency.
