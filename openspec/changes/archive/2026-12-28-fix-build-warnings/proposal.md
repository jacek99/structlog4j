# Proposal

## Why

`gradle clean build --warning-mode all` emits exactly one deprecation: the `val ... by tasks.registering` Kotlin DSL property delegate at `buildSrc/src/main/kotlin/structlog4j.java-library-convention.gradle.kts:49`. That single expression is the root cause of every warning line in the build output — three Kotlin compiler warnings at 49:35 (`provideDelegate`, `registering`, `getValue`), one configure-time deprecation warning, and the "Deprecated Gradle features were used … incompatible with Gradle 10" summary. The delegate syntax is scheduled for removal in Gradle 10, and this repository pins Gradle via mise with no wrapper, so a deprecation-free build keeps the next major upgrade trivial.

The other alarming-looking output — the SLF4J `ClassNotFoundException` stack trace during `:structlog4j-api:test` — is not a build warning. It is Gradle's own test-worker bootstrap (`WorkerConfigSerializer`) triggering SLF4J initialization in a classloader that cannot see the test classpath, because the `slf4j.provider` system property is deliberately set (2026-12-25 change) to pin the harness provider over the Logback provider. The tests bind the harness provider correctly and pass; the noise is expected.

## What Changes

- Replace the deprecated delegate at line 49 with the explicit form: `val verifyJava17Bytecode = tasks.register("verifyJava17Bytecode") { ... }`. Same task name, same `TaskProvider` type, and the `check` dependency on line 62 stays unchanged.
- Document the expected SLF4J bootstrap noise at its source: a one-line comment on the `slf4j.provider` system property in `structlog4j-api/build.gradle.kts`, so the stack trace is not mistaken for a broken build or "fixed" by removing the pin.
- No dependency, plugin, task-graph, or published-artifact changes.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `build-system`: adds a requirement that the build emits zero Gradle deprecation warnings, verified with `--warning-mode all`, keeping the build compatible with the next major Gradle version.

## Impact

- Affected code: `buildSrc/src/main/kotlin/structlog4j.java-library-convention.gradle.kts` (line 49 only), `structlog4j-api/build.gradle.kts` (comment only).
- Affected API: none. The published artifact is unchanged.
- Affected tests: none. `verifyJava17Bytecode` keeps its name and its wiring into `check`; CI (`mise exec -- gradle clean build`) invokes no task by name.
- Affected docs: none beyond the new comment; AGENTS.md already describes the build.
- Consumers: none — build-time only, nothing published changes.
