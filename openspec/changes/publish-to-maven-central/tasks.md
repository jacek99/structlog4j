# Tasks

## 1. Build configuration

- [x] 1.1 Set `group=io.github.jacek99.structlog4j` in `gradle.properties` and verify `gradle -q :structlog4j-api:properties` reports that group with version `2.0.0-SNAPSHOT`
- [x] 1.2 Add `pluginManagement { repositories { mavenCentral() } }` to `settings.gradle.kts` and verify `gradle build` still succeeds with every plugin resolving from Maven Central
- [x] 1.3 Apply `com.vanniktech.maven.publish` 0.37.0 in `structlog4j-api/build.gradle.kts` with `publishToMavenCentral()` and `signAllPublications()`, and verify `gradle tasks --all` lists `publishToMavenCentral` and `publishAndReleaseToMavenCentral`
- [x] 1.4 Declare the POM metadata in the same block — name `StructLog4J`, README description, url `https://github.com/jacek99/structlog4j`, MIT license, developer `jacek99` / Jacek Furmankiewicz / `jacek99@gmail.com`, scm git URLs — and verify `gradle build` still passes the SpotBugs gate and the tests
- [x] 1.5 Publish the SNAPSHOT to the local Maven repository (`gradle :structlog4j-api:publishToMavenLocal`) and verify the repository holds exactly one main jar, one sources jar and one javadoc jar, with no signature files, and a POM containing every metadata element from 1.4
- [x] 1.6 Publish a release version locally without a signing key (`gradle :structlog4j-api:publishToMavenLocal -Pversion=2.0.0`) and verify the publish fails for the missing key and produces no artifact — proof that the snapshot path cannot publish a release

## 2. Publishing workflow

- [x] 2.1 Create `.github/workflows/publish.yml` with a snapshot job (`push` to `develop`) and a release job (`release: [published]`), `permissions: contents: read`, per-job concurrency with `cancel-in-progress: false`, tag checkout in the release job, the mise toolchain, and a Gradle cache in the snapshot job only — verify with `actionlint`, or with a YAML parse plus a check that both triggers, the read-only permission and `cancel-in-progress: false` are present
- [x] 2.2 Add the release guard as the first step after checkout — fail with `::error::` when the version ends in `-SNAPSHOT` or the tag is not `v<version>` — and verify its shell logic locally against three fixtures: `2.0.0-SNAPSHOT` fails, `2.0.0` with tag `2.0.0` fails, `2.0.0` with tag `v2.0.0` passes
- [x] 2.3 Add the snapshot guard — fail with `::error::` when the version does not end in `-SNAPSHOT` — and verify its shell logic locally: `2.0.0-SNAPSHOT` passes, `2.0.0` fails
- [x] 2.4 Add the build and publish steps to both jobs — `mise exec -- gradle build`, then `publishToMavenCentral` (snapshot) or `publishAndReleaseToMavenCentral` (release) with `--no-configuration-cache`, secrets mapped to `ORG_GRADLE_PROJECT_*`, `environment: maven-central` on the release job — and verify that the guards and the build precede every publish step and that no step echoes a secret

## 3. Documentation

- [x] 3.1 Add a "Getting the library" section to `README.md` with the Maven and Gradle coordinates `io.github.jacek99.structlog4j:structlog4j-api` and the snapshot repository `https://central.sonatype.com/repository/maven-snapshots/` — verify the coordinates match `gradle.properties` and the repository URL is Central's snapshot repository
- [x] 3.2 Add a "Releasing" section to `README.md` covering the one-time setup (GPG key and keyserver upload, Portal user token, snapshots enabled on the namespace, repository secrets, `maven-central` environment) and the release steps (release version, tag `v<version>`, GitHub release, environment approval, restore `-SNAPSHOT` on `develop`) — verify every secret and environment name it mentions exists in `publish.yml`

## 4. One-time setup and end-to-end check (maintainer actions)

- [x] 4.1 Generate a passphrase-protected GPG key, publish its public key to a keyserver and export the armored private key — verify `gpg --list-secret-keys` shows the key and the keyserver serves the public key
- [x] 4.2 Mint a Central Portal user token and enable SNAPSHOTs for the namespace — verify the Portal lists the namespace with snapshots enabled and the token authenticates
- [x] 4.3 Create the repository secrets `MAVEN_CENTRAL_USERNAME` and `MAVEN_CENTRAL_PASSWORD`, and the `maven-central` environment holding the same token plus `SIGNING_KEY` and `SIGNING_KEY_PASSWORD` (no approval rule: environment protection rules are unavailable on personal-account repositories; owner accepted automatic releases) — verified with `gh secret list` and `gh api repos/:owner/:repo/environments`
- [ ] 4.4 Merge to `develop` and verify the snapshot job publishes `2.0.0-SNAPSHOT` and that it resolves from the Central snapshot repository; if the upload fails with 403, enable snapshots for the exact group `io.github.jacek99.structlog4j` and re-run the job

## 5. Integration checks

- [x] 5.1 Verify the release path resolves without uploading: `gradle :structlog4j-api:publishAndReleaseToMavenCentral --dry-run --no-configuration-cache` lists the signing and publish tasks
- [x] 5.2 Verify the published POM's only compile dependency is `slf4j-api` and that `gradle build` passes with the publishing plugin applied — the test-only backends stay out of the artifact
- [x] 5.3 Run `code-review-graph update` and verify the graph indexes the changed build files
- [x] 5.4 Run the full security-audit workflow (shared `security-audit` skill) over the completed diff — workflow authorization, action pinning, secret handling, cache trust, and the integrity of every handoff to a permanent release — and resolve every finding before the change is complete

## Workflow follow-up

- Archive the change once review requirements are satisfied.
- Verify the archived result: `openspec list --specs` shows `maven-central-publishing`.
