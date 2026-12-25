# Tasks

## 1. Module removal

- [x] 1.1 Delete the `structlog4j-json` and `structlog4j-yaml` module directories, remove their entries from `settings.gradle.kts`, remove `jsonVersion` / `parssonVersion` / `yamlVersion` from `gradle.properties`, and sweep `buildSrc` for per-module references. Verify with `gradle build` green on the two remaining modules.

## 2. Test harness: aware-path capture

- [x] 2.1 Add `AwareTestLogger` to structlog4j-test next to `TestLogger`: implements `org.slf4j.Logger` by delegation to an embedded `TestLogger`, plus `LoggingEventAware`, recording message, level, key/value pairs, and throwable from fluent events. Reuses `TestLogger` and SLF4J's `KeyValuePair` — no new dependencies. Verify with `gradle :structlog4j-test:build` green.

## 3. Fluent emission in SLogger

- [x] 3.1 In `SLogger`: add the aware-path branch — a per-entry `slfjLogger instanceof LoggingEventAware` check (design D1) — and inject test loggers through the existing Lombok-generated `SLogger(org.slf4j.Logger)` constructor; no constructor or field changes. Verify the module still compiles and all existing tests pass unmodified via `gradle :structlog4j-api:test`.
- [x] 3.2 Extend the existing param loop to also collect accepted pairs (explicit kvs, `IToLog` expansion, `errorMessage` for Throwables, mandatory context) into a lazily allocated `KeyValuePair` list on the aware path only; aware emission: `setMessage(formatted)` + `addKeyValue` per collected pair + `setCause`, String values CR/LF-sanitized, non-String values raw and typed, null as null (design D2–D5). Verify with new api-module tests injecting `AwareTestLogger`: kvp content and order, byte-identical message, typed/null values, sanitized strings, cause + errorMessage, mandatory context, `IToLog` — all green alongside the untouched existing suite.
- [x] 3.3 Note in `StructLog4J.setValueFormatter` Javadoc that it applies to the formatted message only, not native pairs (design D3). Verify via Javadoc generation in `gradle build`.

## 4. Documentation

- [x] 4.1 Add the "Migrating to StructLog4J 2.0" section to `README.md`: highlight removal of the JSON and YAML modules; state that users should use the default serializers shipped with Logback or any other runtime that uses the SLF4J API (for Logback: built-in `%kvp` key/value pattern support; JSON encoders come from the runtime's ecosystem, e.g. `logstash-logback-encoder`); rewrite the stale "Logging Formats" JSON/YAML subsections and Overview JSON/YAML examples. Verify by grepping the README for no live references to the deleted modules/formatters outside the migration section.
- [x] 4.2 Update the module lists in `AGENTS.md` and the `context:` in `openspec/config.yaml` to the two-module layout. Verify with `grep -r "structlog4j-json\|structlog4j-yaml"` returning only migration/CHANGELOG-style mentions.

## 5. Integration checks and security gate

- [x] 5.1 Full `gradle build`: SpotBugs + FindSecBugs at the repo's gate settings plus all tests across the remaining modules, zero findings. 
- [x] 5.2 Confirm the Logback 1.3.0 baseline implements `LoggingEventAware` (design D1 risk note): inspect the logback-classic 1.3.0 artifact's `ch.qos.logback.classic.Logger` (e.g. `javap` from the dependency jar) and record the result in the change's design notes.
- [x] 5.3 Run `code-review-graph update` so the knowledge graph reflects the new module layout (repo Hard Rule 3).
- [x] 5.4 Run the full security-audit workflow (shared security-audit skill: OWASP secure-agent-playbook + Cloudflare security-audit-skill) over the completed change's diff; resolve every finding — unresolved findings block completion. Done: diff review pass, gate exit 0 (1 medium CWE-117 finding, 0 blocking). Resolved: native pairs now sanitize keys and non-String values whose string form contains CR/LF (SLogger.toPairValue), with regression test; full build green after the fix.

## Workflow follow-up

- Archive the change once review requirements are satisfied (`openspec archive migrate-to-slf4j-fluent-api`), then verify the archived specs.
