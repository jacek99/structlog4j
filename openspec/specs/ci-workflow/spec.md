# ci-workflow Specification

## Purpose

Defines how StructLog4J verifies itself on the server: which repository events start a verification run, which build the run performs, and how the JUnit test results are published to reviewers.

## Requirements

### Requirement: Pull requests are verified on every change
The workflow SHALL start a verification run for every pull request whose target branch is `develop` — on the pull request being opened, on every push to the pull request's branch, on the pull request being reopened, and on it being marked ready for review — so no change to a pull request reaches `develop` unverified.

#### Scenario: Pull request opened
- **WHEN** a pull request targeting `develop` is opened
- **THEN** a verification run starts for that pull request

#### Scenario: Pull request branch pushed
- **WHEN** a commit is pushed to the branch of a pull request targeting `develop`
- **THEN** a verification run starts for that push

#### Scenario: Pull request reopened
- **WHEN** a closed pull request targeting `develop` is reopened
- **THEN** a verification run starts for that pull request

#### Scenario: Pull request marked ready for review
- **WHEN** a draft pull request targeting `develop` is marked ready for review
- **THEN** a verification run starts for that pull request

### Requirement: Merged changes are verified on the target branch
The workflow SHALL start a verification run for every push to `develop`, so that a merge is verified exactly as the pull request that produced it was, and SHALL NOT start runs for pushes to any other branch.

#### Scenario: Pull request merged
- **WHEN** a pull request is merged into `develop`
- **THEN** a verification run starts for the resulting push to `develop`

#### Scenario: Push to another branch
- **WHEN** a commit is pushed to a branch other than `develop`
- **THEN** no verification run starts

### Requirement: Each run executes the repository's complete build
Each verification run SHALL execute the same complete build a contributor runs locally, as defined by the `build-system` capability — compilation, packaging, static analysis and unit tests — and SHALL execute it with the toolchain versions pinned in `mise.toml`, so CI enforces exactly the contract local development enforces.

#### Scenario: Run starts
- **WHEN** a verification run starts
- **THEN** the build runs on the Gradle and Java versions pinned in `mise.toml`

#### Scenario: Run executes the build
- **WHEN** the build runs
- **THEN** compilation, static analysis and the unit tests of every module with test sources are executed

#### Scenario: Build fails
- **WHEN** any part of the build fails
- **THEN** the verification run is marked as failed

### Requirement: Test results are published in the run
Each verification run SHALL publish the JUnit results of the executed tests in the run itself as a summary listing every test case with its outcome, so a reviewer can read the test evidence without downloading any file.

#### Scenario: Tests executed successfully
- **WHEN** the build executed tests that passed
- **THEN** the run summary lists every test case with a passing outcome and the total counts

#### Scenario: A test failed
- **WHEN** the build executed a test that failed
- **THEN** the run summary shows the failed test with its failure message and stack trace

#### Scenario: Build failed before producing results
- **WHEN** the build failed before any test result was produced
- **THEN** publishing the report does not add a second, misleading failure to the run

### Requirement: A run cannot be green without test results
A verification run SHALL fail when the build produced no test result files at all, so that a green run always means the tests actually executed.

#### Scenario: No test results produced
- **WHEN** the build finished without producing any test result file
- **THEN** the verification run fails with a message stating that no test results were produced

### Requirement: Repeated runs reuse the dependency cache
The workflow SHALL restore the Gradle dependency and build cache from a previous run, so that a repeated build does not re-download dependencies from Maven Central.

#### Scenario: Second run of the same branch
- **WHEN** a run starts for a branch that was built before
- **THEN** the Gradle cache from the previous run is restored and dependencies are not re-downloaded

### Requirement: Superseded runs are cancelled
The workflow SHALL cancel a pull request verification run when a newer run for the same pull request starts, so that superseded runs do not consume runner minutes. Verification runs for `develop` SHALL NOT be cancelled by a newer run.

#### Scenario: New push during a running build
- **WHEN** a commit is pushed to a pull request branch while a run for it is still executing
- **THEN** the running job is cancelled and only the newest run completes

#### Scenario: Merge runs are never cancelled
- **WHEN** a second change is merged to `develop` while a verification run for an earlier merge is still executing
- **THEN** neither run is cancelled by the newer one

### Requirement: The workflow holds no write permissions and needs no secrets
The workflow SHALL request read-only permissions for repository contents and workflow actions, and SHALL NOT require any repository secret or external credential to run.

#### Scenario: Permissions inspected
- **WHEN** the workflow's permissions are inspected
- **THEN** it requests read-only access to repository contents and workflow actions, and no write access

#### Scenario: Secrets inspected
- **WHEN** the workflow's secret usage is inspected
- **THEN** no secret or external credential is referenced
