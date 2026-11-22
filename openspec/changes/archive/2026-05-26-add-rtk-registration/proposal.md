## Why

This repository needs to be registered in OpenCode's Registry Toolkit (RTK) to enable discovery and installation of structlog4j as a reusable component. RTK registration will make this structured logging library available to other developers through OpenCode's package ecosystem.

## What Changes

- Add RTK metadata file (`.rtk.yaml`) defining the package name, version, description, and capabilities
- Create RTK manifest describing structlog4j's API, modules, and usage patterns
- Register repository with OpenCode's registry system
- Configure OpenCode integration for automated updates and versioning

## Capabilities

### New Capabilities
- `rtk-metadata`: RTK configuration file defining package metadata, versioning, and registry information
- `opencode-integration`: OpenCode configuration to enable RTK discovery and automatic updates

### Modified Capabilities
<!-- No existing capabilities are being modified -->

## Impact

- Adds `.rtk.yaml` configuration file to repository root
- Adds or updates `.opencode/` directory with registry integration configuration
- No changes to existing structlog4j Java code or APIs
- Makes the library discoverable through OpenCode's registry system
- Enables semantic versioning and dependency tracking for consuming projects
