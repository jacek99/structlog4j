# Proposal

## Why

StructLog4J is only available from jcenter, which is read-only and cannot be removed from a consumer's build (issue #9). The namespace `io.github.jacek99` is validated on Maven Central, and the Central Portal is now the only route to Central, so the library can finally be published where consumers expect it.

## What Changes

- **BREAKING**: the published coordinates become `io.github.jacek99.structlog4j:structlog4j-api`; the version stays in `gradle.properties`. Nothing was ever published to Central under the old `structlog4j` group, but jcenter consumers must update the group when they migrate.
- `structlog4j-api` publishes to Maven Central with complete POM metadata (name, description, url, MIT license, developer, scm), sources and javadoc jars, checksums, and detached GPG signatures on release artifacts.
- A new `.github/workflows/publish.yml` publishes a SNAPSHOT on every merge to `develop` and a release on every published GitHub release, including pre-releases. Both jobs run the repository's complete build before publishing. `ci.yml` is unchanged.
- The release job fails before any build or upload when the version in `gradle.properties` ends in `-SNAPSHOT`, or when the release tag is not exactly `v<version>`. The snapshot job fails when the version is not a SNAPSHOT.
- A release is uploaded, validated by Central and published automatically. Snapshots are published unsigned; the signing key is available only to the release job.
- Credentials: the Portal token is a repository secret; the release job additionally receives the signing key and passphrase from a protected `maven-central` environment that requires manual approval, and runs without a Gradle cache.
- `settings.gradle.kts` resolves build plugins from Maven Central, so the new publishing plugin honours the existing "pinned and centrally resolved" build contract.
- README gains a "Getting the library" section (Maven and Gradle coordinates, snapshot repository) and a short "Releasing" section.
- One-time manual setup: a passphrase-protected GPG key with its public key on a keyserver, a Central Portal user token, snapshots enabled on the namespace, GitHub secrets and the `maven-central` environment — verified end to end by a real snapshot publication.

## Capabilities

### New Capabilities

- `maven-central-publishing`: Publication of the StructLog4J artifact to Maven Central — coordinates and POM metadata, SNAPSHOT publication on every merge to `develop`, signed release publication on every published GitHub release, and the gates and credential handling that keep a permanent release from being published by mistake.

### Modified Capabilities

None. `build-system` keeps every requirement (the publishing plugin is pinned and resolved from Maven Central through settings-level plugin management), and `ci-workflow` keeps its read-only, secret-free verification workflow untouched.

## Impact

- **Build files**: `gradle.properties` (group), `settings.gradle.kts` (plugin management), `structlog4j-api/build.gradle.kts` (publishing plugin, POM metadata, signing).
- **New**: `.github/workflows/publish.yml`; two README sections.
- **Dependencies**: one new build-time plugin, `com.vanniktech.maven.publish` 0.37.0, from Maven Central. No new runtime or test dependency; the published dependency tree stays SLF4J API only.
- **Consumers**: coordinates change from `structlog4j:structlog4j-api` on jcenter to `io.github.jacek99.structlog4j:structlog4j-api` on Maven Central; SNAPSHOT consumers must add the Central snapshot repository.
- **Operations**: requires a GPG key, a Central Portal user token, snapshots enabled on the namespace, GitHub secrets and a protected environment. A Central release is permanent — it can only be superseded by a new version.
- **Unaffected**: `ci.yml`, the public API, test-only backend isolation, and the SpotBugs gate.
