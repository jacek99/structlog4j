# Design

## Context

Single-module Gradle 9.9.4 build (Kotlin DSL, mise-pinned) with a `buildSrc` convention plugin applying `java-library` and SpotBugs; no publishing or signing configuration exists. `settings.gradle.kts` pins dependency repositories to Maven Central with `FAIL_ON_PROJECT_REPOS` and has no `pluginManagement` block. `ci.yml` verifies pull requests and `develop` with read-only permissions and no secrets; its requirements are scoped to that workflow and do not forbid others — `project-site` already ships a dedicated publishing workflow.

Maven Central is reachable only through the Central Portal. A release needs a Portal user token and a detached GPG signature on every file; a snapshot goes to the Portal snapshot repository and needs neither validation nor signing. See `proposal.md` — Why.

## Goals / Non-Goals

**Goals:**

- One publishing configuration in the API module that yields Central-valid releases and unsigned snapshots from the same build.
- Two workflow jobs that gate before any upload, and credentials the snapshot path cannot use to publish a release.
- Keep every `build-system` and `ci-workflow` requirement true without a delta.

**Non-Goals:**

- Multi-module publishing; only `structlog4j-api` publishes.
- Automating the one-time Portal and GPG setup, or adding a manual re-publish trigger — a failed run is re-run from the Actions UI.
- Publishing anywhere except Maven Central, and no jcenter migration work.
- Changing the version scheme or cutting the first release here; `develop` stays at `2.0.0-SNAPSHOT`.

## Decisions

**1. Publishing plugin — `com.vanniktech.maven.publish` 0.37.0, applied in `structlog4j-api/build.gradle.kts`.**
One plugin covers sources and javadoc jars, POM metadata, in-memory GPG signing, checksums, Portal upload and deployment validation polling. Alternatives: plain `maven-publish` plus `signing` plus hand-written Portal calls (roughly 80 lines of signing, checksum and upload code to own and secure), or an OSSRH-era plugin (that route shut down in June 2025).
`signAllPublications()` signs when a key is configured; with a `-SNAPSHOT` version and no key the plugin publishes unsigned, and any non-SNAPSHOT version fails without a key. That behaviour *is* the credential split: the snapshot job simply has no key.
The configuration lives in the module rather than the convention plugin because only one module publishes, the POM name and description are module-specific, and signing must not leak into everything that applies the convention.

**2. Plugin resolution — `pluginManagement { repositories { mavenCentral() } }` in `settings.gradle.kts`.**
Keeps the "pinned and centrally resolved" contract true for plugins as well as dependencies; the marker `com.vanniktech.maven.publish:com.vanniktech.maven.publish.gradle.plugin:0.37.0` is on Maven Central. Alternative: the default Gradle Plugin Portal, which would resolve a plugin outside Maven Central.

**3. Coordinates — `group=io.github.jacek99.structlog4j` in `gradle.properties`, artifact id stays the module name, version stays in `gradle.properties`.**
A namespace is a prefix, so the validated `io.github.jacek99` covers the child group; a project-specific group avoids collisions under a personal namespace. One version source keeps the guards and the release procedure reading the same value.

**4. Release mode — automatic publication after validation.**
`publishAndReleaseToMavenCentral` uploads, waits for Central validation, then publishes; the only human gate is the maintainer publishing the GitHub release itself. (The original design used a protected-environment approval as that gate; GitHub does not offer environment protection rules on personal-account repositories — see Risks.) Alternative: upload only plus a manual Publish click — a second gate that adds delay, not safety, because validation is already enforced.

**5. Workflow — new `.github/workflows/publish.yml`, two jobs, `contents: read`.**
Snapshot job on `push` to `develop`; release job on `release: [published]`, pre-releases included (a Central release is permanent, so a pre-release version is a deliberate publication). The release job checks out the release tag explicitly, so the guard and the build read the tagged commit.
Both jobs run `mise exec -- gradle build` first: `ci.yml` never sees a release tag, and a self-contained job cannot publish unverified code. Alternative: rely on the CI run for `develop` and skip the build — cross-workflow coupling that breaks when CI is skipped or still running.
Concurrency per job with `cancel-in-progress: false`: an interrupted upload can leave a half-deployed snapshot or a validated but unpublished release. `ci.yml` stays untouched.

**6. Guards — workflow steps that run before the build and before any upload.**
Release guard fails with `::error::` when the version ends in `-SNAPSHOT` or the tag is not exactly `v<version>`; snapshot guard fails when the version is not a SNAPSHOT. Alternative: a Gradle task in the convention plugin — it would also guard local publishes, but adds code and still cannot see the tag, which only the workflow knows.
The tag is compared against the version, never interpolated into a shell command; the steps print version and tag values only.

**7. Credentials — Portal token as repository secrets; signing key, passphrase and token for the release job from the `maven-central` environment.**
The snapshot job can publish snapshots and nothing else; the signing key is invisible to every workflow except the release job. The planned required-reviewer approval is not available — GitHub offers environment protection rules only for org-owned repositories and silently drops them on personal-account repos — so the owner accepted fully automatic releases. Secrets are passed as `ORG_GRADLE_PROJECT_*` environment variables (`mavenCentralUsername`, `mavenCentralPassword`, `signingInMemoryKey`, `signingInMemoryKeyPassword`, optional `signingInMemoryKeyId`), so signing happens in memory and nothing is written to `~/.gradle` or the workspace. Alternatives: all secrets as repository secrets (a compromised `develop` build could sign and publish a permanent release), or credentials in the repository (never).

**8. No Gradle cache in the release job.**
The release job signs and publishes a permanent artifact; a cache populated by a lower-trust pull-request or `develop` run is an untrusted input on the path to a signed release. The snapshot job reuses `ci.yml`'s cache configuration. Cost: a slower release build.

**9. Action pins — the same floating major tags as `ci.yml`.**
Chosen for consistency with the existing workflow over full-SHA pinning; the residual risk is recorded below.

**10. Configuration cache — publish invocations pass `--no-configuration-cache`.**
Gradle's lazy publish-repository API (issue 22779) is still open and the plugin's guidance still recommends the flag, while the repository enables the configuration cache globally. Build and check invocations keep the cache.

**11. Sources and javadoc jars — verify exactly one of each.**
The convention plugin already calls `withSourcesJar()` and `withJavadocJar()`, and the publishing plugin adds its own when absent. A duplicate or missing jar fails Central validation, so a dry publish to a local repository checks the artifact set before the first release.

**12. Documentation — two README sections.**
"Getting the library" (Maven and Gradle coordinates, snapshot repository URL) and "Releasing" (set a release version, tag `v<version>`, publish a GitHub release, restore `-SNAPSHOT` on `develop`). This keeps the manual setup and release knowledge in the repository after the change is archived.

## Risks / Trade-offs

- [Floating action tags in `publish.yml` could be repointed to code that runs with the signing key] → The release job runs only for a published GitHub release, which only a maintainer can create; the snapshot job holds no key. Accepted residual risk; the upgrade path is SHA pinning. The diff-review security audit flagged exactly this (high, blocking: `actions/checkout@v6`, `jdx/mise-action@v5`, `actions/cache@v5` run in jobs holding the GPG key, passphrase and Portal token); the owner re-confirmed acceptance of floating tags after the audit, choosing consistency with `ci.yml`.
- [The snapshot job publishes from a Gradle cache that PR runs can write] → Audit finding (medium, non-blocking): `ci.yml` saves the same-key cache on PR merge refs; the snapshot job restores it and publishes what it built. Accepted by the owner: snapshot artifacts are clearly versioned `-SNAPSHOT`, expire after 90 days, and only consumers who explicitly add the snapshot repository receive them. The release job keeps its isolated, cache-free build.
- [Snapshot enablement on `io.github.jacek99` may not cover the child group] → The first snapshot publication is the check; a 403 means enabling snapshots for the exact group in the Portal.
- [Duplicate or missing sources or javadoc jars fail Central validation] → Dry publish to a local repository before the first release; the release publish task graph was verified by dry run.
- [A permanent release published by mistake] → Version and tag guards; the human gate is the maintainer publishing the GitHub release. Rollback is a new version; a Central release cannot be withdrawn.
- [No environment approval gate on a personal-account repository] → GitHub offers wait timers and required reviewers only for org-owned repositories; on this repo the release job cannot be paused before the permanent publish. Owner accepted fully automatic releases (2026-12-28). Compensating controls: only a maintainer can publish a GitHub release, and the signing key exists only in the release job's environment. Upgrade path: transfer the repository to an organization and add a required reviewer to the `maven-central` environment.
- [Configuration-cache incompatibility on publish] → `--no-configuration-cache` on publish invocations until Gradle issue 22779 is resolved.
- [Pre-releases are permanent] → Accepted: the guard rejects only SNAPSHOT versions and mismatched tags.
- [Credential rotation] → A new Portal token and public key need no workflow change; the README release section is the place to record it.

## Migration Plan

1. Land the build changes (group, plugin management, publishing configuration) and verify locally: `gradle build` plus a dry publish to a local Maven repository showing one main, sources and javadoc jar with a complete POM.
2. Complete the one-time setup: GPG key and keyserver upload, Portal user token, snapshots enabled on the namespace, repository secrets, `maven-central` environment.
3. Merge to `develop`; the snapshot job publishes `2.0.0-SNAPSHOT`. Confirm it resolves from the Central snapshot repository.
4. First release: set a release version, tag `v<version>`, publish a GitHub release; then restore `-SNAPSHOT` on `develop`.

Rollback: the build and workflow changes are revertible. A published Central release is not — supersede it with a new version. Snapshots expire on their own.
