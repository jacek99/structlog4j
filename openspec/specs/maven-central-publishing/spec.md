# maven-central-publishing Specification
## Purpose

Publication of the StructLog4J API artifact to Maven Central: the coordinates and metadata consumers resolve, SNAPSHOT publication on every merge to `develop`, signed release publication on every published GitHub release, and the gates and credential separation that keep a permanent release from being published by mistake.

## Requirements

### Requirement: Published coordinates

The library SHALL be published under the group `io.github.jacek99.structlog4j` with artifact id `structlog4j-api`, and its version SHALL be the version declared in the repository's Gradle properties. Only the API module SHALL publish; the root project SHALL publish nothing.

#### Scenario: Consumer resolves a release

- **WHEN** a consumer declares a dependency on `io.github.jacek99.structlog4j:structlog4j-api` at a released version
- **THEN** Maven Central serves the artifact with that group, artifact id and version

#### Scenario: Version follows the build properties

- **GIVEN** the Gradle properties declare version `2.0.0`
- **WHEN** a release is published
- **THEN** the published version is `2.0.0`

### Requirement: Release artifacts carry complete Central metadata

Every published release SHALL contain the main jar, a sources jar, a javadoc jar and a POM declaring the project name, description, url, MIT license, developer and scm information. Every published file SHALL have checksums and a detached GPG signature.

#### Scenario: Central accepts the deployment

- **WHEN** a release deployment is submitted to Maven Central
- **THEN** validation succeeds because sources, javadoc, POM metadata, checksums and signatures are all present

#### Scenario: Consumer reads the POM

- **WHEN** a consumer inspects the published POM
- **THEN** it names the project, describes it, links the project url and scm, declares the MIT license and lists the developer

### Requirement: SNAPSHOT published on every merge to develop

Every push to `develop` SHALL publish a SNAPSHOT of the API artifact to Maven Central's snapshot repository with checksums for every file. SNAPSHOT artifacts SHALL NOT be signed.

#### Scenario: Merge to develop publishes a snapshot

- **GIVEN** the declared version ends in `-SNAPSHOT`
- **WHEN** a commit is merged into `develop`
- **THEN** a SNAPSHOT with that version becomes available from Maven Central's snapshot repository

#### Scenario: Snapshots are unsigned

- **WHEN** a SNAPSHOT is published
- **THEN** no signature files accompany it

### Requirement: Snapshot publication requires a SNAPSHOT version

The snapshot publication SHALL fail before uploading anything when the declared version does not end in `-SNAPSHOT`, and SHALL report that `develop` must carry a SNAPSHOT version.

#### Scenario: Release version on develop

- **GIVEN** the declared version is `2.0.0`
- **WHEN** a commit is merged into `develop`
- **THEN** the snapshot job fails with an error stating that `develop` must carry a SNAPSHOT version, and nothing is uploaded

### Requirement: Release published on every published GitHub release

Every published GitHub release, including a pre-release, SHALL publish the API artifact to Maven Central. Publication SHALL complete automatically once Maven Central validates the deployment, with no further manual step.

#### Scenario: Published release reaches Central

- **WHEN** a GitHub release is published for tag `v2.0.0`
- **THEN** the release job uploads the signed artifacts and Maven Central publishes them after validation

#### Scenario: Pre-release is published too

- **WHEN** a GitHub pre-release is published
- **THEN** it is published to Maven Central like any other release

### Requirement: Release publication requires a release version matching the tag

The release publication SHALL fail before building or uploading anything when the declared version ends in `-SNAPSHOT`, or when the release tag is not exactly `v` followed by the declared version.

#### Scenario: SNAPSHOT version at release time

- **GIVEN** the declared version is `2.0.0-SNAPSHOT`
- **WHEN** a GitHub release is published
- **THEN** the release job fails with an error stating that the version must be a release version, and nothing is uploaded

#### Scenario: Tag without the v prefix

- **GIVEN** the declared version is `2.0.0` and the release tag is `2.0.0`
- **WHEN** the GitHub release is published
- **THEN** the release job fails with an error stating that the tag must be `v2.0.0`, and nothing is uploaded

### Requirement: Publishing jobs verify the build first

Both the snapshot job and the release job SHALL run the repository's complete build — compilation, static analysis and tests — on the mise-pinned toolchain, and SHALL NOT upload anything when that build fails.

#### Scenario: Failing tests block publication

- **GIVEN** a merge to `develop` whose tests fail
- **WHEN** the snapshot job runs
- **THEN** the job fails and nothing is uploaded to Maven Central

### Requirement: Snapshot and release credentials are separated

The snapshot job SHALL receive only the credentials needed to publish snapshots. The signing key SHALL be available only to the release job, and the release job SHALL obtain its credentials from a GitHub environment whose secrets no other workflow can read.

#### Scenario: Snapshot job cannot sign

- **WHEN** the snapshot job runs
- **THEN** it has no access to the signing key

#### Scenario: Release job is the only key holder

- **WHEN** any workflow run other than the release job attempts to read the signing key
- **THEN** no signing credential is available to it, because the signing key and passphrase exist only as secrets of the environment the release job uses

### Requirement: Credentials never reach logs or artifacts

No publishing job SHALL expose a credential value in its log output or in any published file.

#### Scenario: Publish log is safe to share

- **WHEN** a publishing job completes
- **THEN** its log contains no Portal token, signing key or passphrase value

### Requirement: Release publication uses isolated build inputs

The release job SHALL NOT restore a Gradle cache populated by other jobs; it SHALL build the artifact it signs from a clean checkout.

#### Scenario: Release build starts clean

- **WHEN** the release job builds the artifact
- **THEN** no Gradle cache written by another workflow run is restored

### Requirement: Publishing requests no write permissions

The publishing workflow SHALL request read-only repository contents permission and SHALL NOT request any other write permission.

#### Scenario: Workflow token is read-only

- **WHEN** the publishing workflow runs
- **THEN** its token can read the repository contents and cannot write to the repository

### Requirement: Uploads are never interrupted

The publishing workflow SHALL NOT cancel an in-progress run; a newer run SHALL wait until the running upload has finished.

#### Scenario: New merge during an upload

- **WHEN** a new push to `develop` arrives while a snapshot upload is in progress
- **THEN** the running upload finishes and the newer run starts afterwards

### Requirement: Publishing plugin is pinned and centrally resolved

The publishing plugin SHALL be declared at an exact version and SHALL resolve from Maven Central through the settings-level plugin repository configuration.

#### Scenario: Plugin resolves from Maven Central

- **WHEN** the build resolves the publishing plugin
- **THEN** it resolves the declared version from Maven Central

### Requirement: Consumer and maintainer documentation

The README SHALL state the Maven and Gradle coordinates of the published artifact and the repository URL consumers must add to resolve SNAPSHOT versions, and SHALL describe the release procedure: set a release version, tag `v<version>`, publish a GitHub release, then restore a `-SNAPSHOT` version on `develop`.

#### Scenario: Consumer finds the coordinates

- **WHEN** a consumer reads the README
- **THEN** they find the coordinates for Maven and Gradle and the snapshot repository URL

#### Scenario: Maintainer finds the release procedure

- **WHEN** a maintainer reads the README
- **THEN** they find the steps from version bump to a published release
