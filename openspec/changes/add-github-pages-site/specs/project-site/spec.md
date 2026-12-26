# Spec Delta

## Purpose

Defines how the StructLog4J project website is built, previewed and published: the content the main page carries, the navigation it exposes, the design language it follows, and the workflow that puts it online.

## ADDED Requirements

### Requirement: The site is published as static files from the repository
The website SHALL be publishable as static files kept in this repository, requiring no compilation, bundling or server-side component to produce the deployed site.

#### Scenario: Site source is inspected
- **WHEN** a contributor looks at the repository
- **THEN** the site's source files are present as static HTML, CSS and JavaScript under the site's directory in the repository

### Requirement: The main page presents the project identity and a call to action
The main page SHALL show the StructLog4J wordmark, a statement of what the project is, and a call to action linking to the GitHub repository.

#### Scenario: Main page is opened
- **WHEN** a visitor opens the main page
- **THEN** the page shows the project wordmark, a one-line description of the project, and a link to the GitHub repository

### Requirement: The main page organizes its content into named sections
The main page SHALL present the project content in four sections reachable by anchor — Overview, Usage, Logging Formats and Migrating to 2.0 — each introduced by a visible section label.

#### Scenario: Section link is followed
- **WHEN** a visitor follows a navigation item pointing at a section of the main page
- **THEN** the browser moves to that section and its label is visible

#### Scenario: Section is opened directly
- **WHEN** a visitor opens the main page with a section anchor in the address
- **THEN** the page opens with that section in view

### Requirement: The site exposes a top navigation with descriptive subtitles
Every page of the site SHALL present a header containing the project wordmark and navigation items for each section of the main page plus links to the GitHub repository and to the author's LinkedIn profile, each navigation item carrying a short descriptive subtitle.

#### Scenario: Header is rendered
- **WHEN** a visitor views any page of the site
- **THEN** the header shows the wordmark and the navigation items, each with its subtitle

#### Scenario: External link is followed
- **WHEN** a visitor follows the GitHub or LinkedIn navigation item
- **THEN** the corresponding page opens in a new tab without handing the opener to the target

### Requirement: The navigation collapses behind a menu control on narrow viewports
On a narrow viewport the site SHALL collapse its navigation items behind a single menu control that reports its expanded state to assistive technology, and the navigation SHALL close once a destination is chosen.

#### Scenario: Menu control is pressed
- **WHEN** a visitor on a narrow viewport presses the menu control
- **THEN** the navigation items become visible and the control reports the expanded state

#### Scenario: Destination is chosen
- **WHEN** a visitor on a narrow viewport chooses a navigation item
- **THEN** the navigation collapses again

### Requirement: The site follows the Anthropic design language
The site's colors, typography, spacing and depth treatment SHALL follow the Anthropic design language captured in the design document kept in this repository: an ivory canvas with oat surfaces, hairline rules instead of shadows, an 8px spacing base, and the Inter, Source Serif 4 and JetBrains Mono font substitutes.

#### Scenario: Design document is consulted
- **WHEN** a contributor changes the site's colors, spacing or typography
- **THEN** the design document in the repository states the value to use

#### Scenario: Site is rendered
- **WHEN** a visitor views the site
- **THEN** the page renders on an ivory canvas with hairline-ruled elements and no drop shadows

### Requirement: A local command assembles and opens the site
The project SHALL provide a task runner command that assembles the site's files and its image assets into a temporary directory and opens the main page from the file system, so a contributor can preview the site without a server and without a port.

#### Scenario: Local preview is started
- **WHEN** a contributor runs the local site command
- **THEN** the site is assembled into a temporary directory and the main page is opened from it

### Requirement: The site is published by a dedicated workflow
The project SHALL publish the site through a GitHub Actions workflow that assembles the site's files and the repository's `img/` assets into the deployed artifact.

#### Scenario: Publication runs
- **WHEN** a publication run starts
- **THEN** the deployed artifact contains the site's files and the repository's image assets, and the site is published to GitHub Pages

#### Scenario: Workflow permissions are inspected
- **WHEN** a reviewer inspects the publication workflow
- **THEN** it requests read access to repository contents and the permissions needed to deploy to GitHub Pages, and no write access to repository contents

### Requirement: Publication runs on site changes to develop and can be started manually
The publication workflow SHALL run for pushes to `develop` that change the site or the image assets it uses, SHALL NOT run for pushes to other branches, and SHALL be startable manually.

#### Scenario: Site change is pushed to develop
- **WHEN** a commit touching the site or its image assets is pushed to `develop`
- **THEN** a publication run starts for that push

#### Scenario: Unrelated change is pushed to develop
- **WHEN** a commit touching neither the site nor its image assets is pushed to `develop`
- **THEN** no publication run starts

#### Scenario: Manual run
- **WHEN** the publication workflow is started manually
- **THEN** the site is assembled and published to GitHub Pages
