# Design
## Context
The toolchain is pinned in two places: `mise.toml` (`java = "zulu-21"`) and the `buildSrc` convention plugin (`JavaLanguageVersion.of(21)`). Docs (`README.md`, `AGENTS.md`, `openspec/config.yaml`) and the `build-system` spec repeat the 21 floor. Nothing is released yet (`2.0.0-SNAPSHOT`). See proposal.md - Why.
## Goals / Non-Goals
- **Goals**: one consistent floor of Java 17 across toolchain, docs and spec; published artifact is Java 17 bytecode.
- **Non-Goals**: no multi-release JAR, no production source changes (two test sources were refactored as a consequence of the toolchain switch — see Decisions), no CI workflow edits, no consumer-facing README section (see proposal.md - Impact, Skipped).
## Decisions
- **Whole toolchain to 17, not "build on 21, release 17"** — the request pins mise to 17, and a single JDK for build and release is simpler for every contributor and for CI. Gradle 9.9.4's own minimum JVM is 17, so it runs on zulu-17 unmodified. Alternative (cross-compile 17 from 21) rejected: two toolchains, no benefit pre-release.
- **Same vendor** — `zulu-17`, only the version digit changes in `mise.toml`.
- **Spec delta as REMOVED + ADDED** — the openspec validator does not support scenario renames inside a MODIFIED requirement, so the "Java 21 floor" requirement is removed (with migration note) and a "Java 17 floor" requirement with the same two scenarios (Build on Java 17 / Older JDK rejected) is added.
- **No production source changes; two test sources refactored** — a search found no Java 21-only APIs in `structlog4j-api`, so no pre-emptive edits. Under javac 17 the anonymous-class helpers in `ErrorKeyValuePairTests` and `SLoggerAwareTests` tripped SpotBugs `SIC_INNER_SHOULD_BE_STATIC_ANON` (javac 17 emits a synthetic `this$0` in anonymous classes that do not touch the enclosing instance; javac 21 does not), so they became lambdas and named static nested classes. The gate itself is unchanged.
- **Bytecode floor asserted, not just pinned** — `verifyJava17Bytecode` (wired into `check`) reads the class-file major version out of the jar and fails unless it is 61, so a future toolchain edit cannot silently ship the wrong bytecode.
- **CI and publish workflows untouched** — both install the toolchain via mise, so they follow the new pin automatically.
## Risks / Trade-offs
- [A SpotBugs or javac difference between 21 and 17 flags new findings] → materialized: 5 × `SIC_INNER_SHOULD_BE_STATIC_ANON` in two test classes; fixed in the tests, gate not relaxed (max effort / low report level stays).
- [A build invoked with a JDK older than 17] → fails loudly: Gradle 9.9.4 itself requires JVM 17+, and no toolchain auto-provisioning resolver is configured in `settings.gradle.kts`, so no lower-version artifact can be produced. The failure path was not executed locally — no JDK older than 17 is installed on the dev machine.
- [A contributor's local JDK differs] → same failure mode as today (toolchain error), and `mise install` provides 17.
- [A doc still says Java 21 after the edits] → verification task greps the repo for `Java 21|zulu-21` and must find nothing.
- [zulu-17 maintenance] → Azul's supported LTS, same vendor track as the current pin; no security posture change.
## Migration Plan
Single change on the feature branch; normal review + CI. Rollback = revert — no data, no consumers, no released artifact.
## Open Questions
(none — every branch: toolchain scope, delta form, source impact, CI impact, gates, docs scope, was resolved during planning)
