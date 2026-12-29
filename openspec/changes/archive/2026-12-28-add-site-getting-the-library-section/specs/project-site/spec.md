# Spec Delta

## ADDED Requirements

### Requirement: The main page shows how to add the library to a project
The main page SHALL state the library's published coordinates and dependency snippets for Maven and Gradle at the current released version, and link to Maven Central. The content SHALL sit immediately after the hero call to action and before the Overview section.

#### Scenario: Dependency snippets are found

- **WHEN** a visitor opens the main page
- **THEN** they find the published coordinates, a Maven dependency snippet and a Gradle dependency snippet, and a link to Maven Central

#### Scenario: Section position

- **WHEN** a visitor reads the main page from the top
- **THEN** the how-to-add content appears immediately after the hero's call to action and before the Overview section

#### Scenario: Version stays current

- **WHEN** a new version of the library is released
- **THEN** the dependency snippets on the main page carry the released version

### Requirement: Dependency snippets offer a copy control
Each dependency snippet of the "Getting the library" section SHALL carry a copy control in the top-right corner of the snippet, which puts the snippet's exact text on the clipboard when activated. The control SHALL be operable with the keyboard and SHALL confirm in place that the text was copied.

#### Scenario: Snippet is copied

- **WHEN** a visitor activates the copy control of a dependency snippet, with the mouse or with the keyboard
- **THEN** the snippet's exact text is on the clipboard

#### Scenario: Copy is confirmed

- **WHEN** the snippet text has been copied
- **THEN** the control shows that the text was copied, and the copied text stays available for pasting into a build file

## MODIFIED Requirements

### Requirement: The main page organizes its content into named sections
The main page SHALL present the project content in five sections reachable by anchor — Getting the library, Overview, Usage, Logging Formats and Migrating to 2.0 — each introduced by a visible section label.

#### Scenario: Section link is followed

- **WHEN** a visitor follows a navigation item pointing at a section of the main page
- **THEN** the browser moves to that section and its label is visible

#### Scenario: Section is opened directly

- **WHEN** a visitor opens the main page with a section anchor in the address
- **THEN** the page opens with that section in view
