# Tasks

## 1. Emission path in SLogger

- [x] 1.1 In `SLogger.log(Level, message, params)` stop running the formatter: pass the bare CR/LF-sanitized message to `setMessage`, always build the pair list (no `null` branch), and keep the existing `addKeyValue` hand-off. Reuse the existing private `log(level, message, err, kvps)` hand-off; add no class. Verify: `gradle compileJava` succeeds and `grep -n "IFormatter\|formatter" structlog4j-api/src/main/java/com/github/structlog4j/SLogger.java` returns nothing.
- [x] 1.2 Add a private text-form helper beside `sanitizeForLog` / `toPairValue` (CR/LF escaped, inner `"` escaped as `\"`, wrapped in double quotes when the text contains a space; null and `toString()` failures pass through unchanged) and use it for pair values when the logger is not `LoggingEventAware`, keeping the typed `toPairValue` result for aware loggers. No new dependency. Verify with unit tests covering: space → quoted, inner quote → escaped, CR/LF → escaped, numeric/null stay typed on an aware logger, entry still emitted when `toString()` throws — `gradle test --tests '*SLogger*'` green.
- [x] 1.3 Update the existing logger tests and the `org.slf4j.impl` harness expectations that assert pair text inside the message (message-only on aware loggers, pairs before the message on the classic `TestLogger`). Verify: `gradle test` green for the api module.

- [x] 1.4 Rename a pair key equal to `message` to `message2` at the pair-build site so it applies on every backend, and log the 1.0 warning through the underlying SLF4J logger (plain call, no structured entry through `SLogger`). Verify with unit tests: the attached key is `message2`, the entry message is unchanged, and one warning entry is logged per occurrence — `gradle test --tests '*SLogger*'` green.

## 2. Remove the formatter extension point

- [x] 2.1 Delete `IFormatter` and `KeyValuePairFormatter`, and remove `StructLog4J.setFormatter` / `getFormatter` plus the unused `setValueFormatter` / `getValueFormatter` / `isPrimitiveOrNumber`. Verify: `gradle compileJava compileTestJava` succeed and `grep -rn "IFormatter\|KeyValuePairFormatter\|ValueFormatter" structlog4j-api/src` returns nothing.
- [x] 2.2 Adjust any test or harness code that touched the removed API (for example `com.github.structlog4j.test.TestUtils.initForTesting()`), reusing existing setup helpers instead of adding new ones. Verify: `gradle test` green.

## 3. Backend serialization tests

- [x] 3.1 Update `BackendSerializationTests` to the new shape for all three formats: plain-text `%msg` renders the message alone, the pair conversion renders each pair once, and JSON/YAML `message` equals the logged message with every pair as its own field (numeric stays a number, null never becomes `"null"`). Verify: `gradle test --tests '*BackendSerializationTests'` green.
- [x] 3.2 Update `LogbackKeyValuePairsTests` for the `%kvp` default (every value quoted) and `%kvp{NONE}` expectations, and assert that a pattern without the pair conversion shows no pair text. Verify: `gradle test --tests '*LogbackKeyValuePairsTests'` green.

## 4. Documentation

- [x] 4.1 Update `README.md`: the intro JSON example, "Logging Formats", and both migration sections — JSON consumers read top-level fields, plain-text Logback patterns need `%kvp` / `%kvp{NONE}`, classic backends render pairs before the message, a pair key `message` becomes `message2` with a warning, `IFormatter` / `setFormatter` are gone. Verify: every documented example matches an assertion in the tests of groups 1 and 3, and `grep -n "setFormatter(\|getFormatter(" README.md` returns nothing (the only remaining mention documents the removal).
- [x] 4.2 Update the module description in `AGENTS.md` and the context in `openspec/config.yaml` to drop "default key/value formatting". Verify: `grep -rn "key/value format" AGENTS.md openspec/config.yaml` returns nothing and the description matches the code after group 2.

## 5. Integration checks

- [x] 5.1 Run `gradle build` (compile, SpotBugs + FindSecBugs, tests) and verify it finishes green with no new warnings from the removed API.
- [x] 5.2 Run `code-review-graph update` (AGENTS.md Hard Rule 3) and verify it completes without errors and no longer reports nodes for `IFormatter` / `KeyValuePairFormatter`.
- [x] 5.3 Security gate: run the shared security-audit skill's diff-review workflow over this change's diff against its base (working tree included, no target code executed). Verify: the review reports no unresolved findings — any unresolved finding blocks completion of this change.

## Workflow follow-up

- The developer performs all commits; agents must not commit, push, merge or tag.
- Archive the change (`openspec archive`) once review is satisfied, then verify the archived result.
