# Tasks

## 1. Deprecation-free build scripts

- [x] 1.1 Replace the deprecated delegate `val verifyJava17Bytecode by tasks.registering { ... }` with `val verifyJava17Bytecode = tasks.register("verifyJava17Bytecode") { ... }` at `buildSrc/src/main/kotlin/structlog4j.java-library-convention.gradle.kts:49` (task name and the `check` wiring on line 62 unchanged) and verify `gradle clean build --warning-mode all` emits no Kotlin `w:` compiler warnings at 49:35, no configure-time deprecation warning, and no "Deprecated Gradle features were used" summary
- [x] 1.2 Add a one-line comment on the `slf4j.provider` system property in `structlog4j-api/build.gradle.kts` stating that the test-worker bootstrap's `ClassNotFoundException` for the pinned provider is expected noise — Gradle's worker cannot see the test classpath, while the tests bind the harness provider and pass — and verify `gradle :structlog4j-api:test` stays green with the harness provider bound

## 2. Verification

- [x] 2.1 Run `gradle clean build --warning-mode all` end-to-end and confirm the spec scenario "Clean build with all warnings enabled": the build is green, `verifyJava17Bytecode` executes as part of `check`, and zero deprecation warnings remain in the output
- [x] 2.2 Update the code graph (`code-review-graph update`) after the implementation lands
- [x] 2.3 Security gate: run the full security-audit workflow (shared security-audit skill: OWASP secure-agent-playbook + Cloudflare security-audit-skill) over the completed change's diff and resolve every finding — a build-script syntax fix plus a comment is expected to produce zero findings; unresolved findings block completion

## Workflow follow-up

- Archive the change once the review requirements are satisfied; the `build-system` delta syncs into `openspec/specs/build-system/spec.md` at archive time.
