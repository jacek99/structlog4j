## Context

structlog4j is a structured logging library for Java built on top of SLF4J. Currently, the library is not registered with OpenCode's Registry Toolkit (RTK), making it undiscoverable through OpenCode's package ecosystem. Adding RTK registration requires creating metadata files that describe the package's capabilities, modules, and API surface.

The repository already has a Gradle build system with version information in `gradle.properties`. The library consists of three modules: structlog4j-api (core), structlog4j-json (JSON formatter), and structlog4j-yaml (YAML formatter).

## Goals / Non-Goals

**Goals:**
- Create a valid `.rtk.yaml` file with accurate package metadata
- Configure OpenCode integration for automated registry updates
- Document all library modules and their purposes in RTK metadata
- Enable discovery and installation of structlog4j through OpenCode
- Maintain semantic versioning aligned with existing Gradle configuration

**Non-Goals:**
- Modifying existing Java code or APIs
- Changing the build system or dependency management
- Publishing to new Maven repositories
- Creating new documentation beyond RTK metadata
- Implementing automated publishing workflows (focus on registration only)

## Decisions

### Decision 1: Use .rtk.yaml for metadata storage

**Choice:** Store RTK metadata in a `.rtk.yaml` file at the repository root.

**Rationale:** This follows RTK's standard convention and makes metadata easily discoverable. The YAML format is human-readable and can be version-controlled alongside code.

**Alternatives considered:**
- Embedding metadata in build.gradle: Would couple RTK registration to build system
- Using package.json-style file: Would be inconsistent with Java ecosystem conventions

### Decision 2: Source version from gradle.properties

**Choice:** Configure OpenCode to read the version from `gradle.properties` rather than duplicating it in `.rtk.yaml`.

**Rationale:** Maintains single source of truth for versioning. Reduces risk of version drift between build configuration and RTK metadata.

**Alternatives considered:**
- Hardcoding version in .rtk.yaml: Creates maintenance burden and version sync issues
- Using Git tags as version source: Would require changing existing release process

### Decision 3: Document all three modules separately

**Choice:** Declare structlog4j-api, structlog4j-json, and structlog4j-yaml as separate modules in the RTK metadata.

**Rationale:** These are separate Maven artifacts with distinct purposes. Users may want only core logging or specific formatters. Clear module documentation helps users understand what to include.

**Alternatives considered:**
- Listing only the main module: Would hide optional formatter modules from discovery
- Creating separate RTK packages per module: Overkill for optional dependencies

### Decision 4: Mark package as public in registry

**Choice:** Configure OpenCode to register structlog4j as a public package.

**Rationale:** The library is MIT licensed and already published to public Maven repositories. Making it discoverable through RTK increases adoption.

**Alternatives considered:**
- Private registration: Would defeat the purpose of making the library discoverable

## Risks / Trade-offs

**[Risk]** Version drift between gradle.properties and RTK registry  
**Mitigation:** Configure OpenCode to automatically sync versions on release. Add CI check to verify RTK metadata validity.

**[Risk]** RTK metadata becomes outdated as modules evolve  
**Mitigation:** Include metadata validation in PR checks. Document metadata update process in CONTRIBUTING guide.

**[Risk]** Registry integration failures could block releases  
**Mitigation:** Make RTK registration informational-only, not blocking. Registry updates should be advisory, not required for Gradle publishing.

**[Trade-off]** Adding RTK configuration increases repository maintenance surface  
**Accepted because:** Discovery benefits outweigh minimal maintenance cost. RTK metadata is relatively stable.
