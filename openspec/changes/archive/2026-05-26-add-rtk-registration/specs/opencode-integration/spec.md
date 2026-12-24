## ADDED Requirements

### Requirement: OpenCode configuration MUST be present

The repository SHALL contain OpenCode integration configuration to enable RTK discovery and registration.

#### Scenario: OpenCode directory exists
- **WHEN** checking the repository structure
- **THEN** an `.opencode/` directory exists at the repository root

#### Scenario: Registry configuration is defined
- **WHEN** checking OpenCode configuration
- **THEN** registry integration settings are present

### Requirement: Package registration MUST be automated

The OpenCode integration SHALL support automated package registration with the RTK registry.

#### Scenario: Registry URL is configured
- **WHEN** reading OpenCode registry configuration
- **THEN** the target registry URL is specified

#### Scenario: Package visibility is set
- **WHEN** reading OpenCode registry configuration
- **THEN** the package visibility (public/private) is defined

### Requirement: Version tracking MUST be enabled

The OpenCode integration SHALL support automatic version tracking and updates.

#### Scenario: Version source is configured
- **WHEN** reading OpenCode configuration
- **THEN** the version source (e.g., gradle.properties, Git tags) is specified

#### Scenario: Version updates are automated
- **WHEN** a new version is released
- **THEN** the RTK registry is automatically updated with the new version information

### Requirement: Documentation links MUST be provided

The RTK metadata SHALL include links to relevant documentation and resources.

#### Scenario: README is referenced
- **WHEN** reading the RTK metadata
- **THEN** a link to the README.md file is provided

#### Scenario: Repository URL is included
- **WHEN** reading the RTK metadata
- **THEN** the GitHub/Git repository URL is present

#### Scenario: License information is available
- **WHEN** reading the RTK metadata
- **THEN** the license type (MIT) is specified
