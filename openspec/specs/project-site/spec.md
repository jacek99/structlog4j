# project-site Specification

## Purpose

Defines how the StructLog4J project website is built, previewed and published: the content the main page carries, the navigation it exposes, the design language it follows, and the workflow that puts it online.

## Requirements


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
The main page SHALL present the project content in five sections reachable by anchor — Getting the library, Overview, Usage, Logging Formats and Migrating to 2.0 — each introduced by a visible section label.

#### Scenario: Section link is followed
- **WHEN** a visitor follows a navigation item pointing at a section of the main page
- **THEN** the browser moves to that section and its label is visible

#### Scenario: Section is opened directly
- **WHEN** a visitor opens the main page with a section anchor in the address
- **THEN** the page opens with that section in view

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

### Requirement: The Usage section shows the log output each sample produces
Each code sample of the main page's Usage section SHALL be followed by a block titled "Log output:" showing the log entry that sample produces, rendered the way the logging runtime renders it — the message first, then the key/value pairs. The output SHALL reflect what the library actually emits: the pairs in the order the code passes them, the exception's message among them, and any mandatory context pairs.

#### Scenario: Sample output is found
- **WHEN** a visitor reads the Usage section of the main page
- **THEN** every code sample is followed by a "Log output:" block showing the log entry that sample produces

#### Scenario: Output matches the code above it
- **WHEN** a visitor compares a "Log output:" block with the code sample above it
- **THEN** the block shows the message the code logs and the pairs the code passes, in the order the code passes them

#### Scenario: Exception output is trimmed
- **WHEN** a code sample logs an exception
- **THEN** its "Log output:" block shows the log entry and an ellipsis beneath it standing in for the trimmed stack trace

#### Scenario: Mandatory context output is shown
- **WHEN** a code sample registers a mandatory context supplier
- **THEN** its "Log output:" block shows a log entry that carries the mandatory pairs

#### Scenario: Output stays inside the sample's column
- **WHEN** a "Log output:" entry is longer than the code sample above it
- **THEN** the entry wraps within the column, the block stays as wide as the code sample above it, and the page does not grow wider than the browser window

### Requirement: The Usage section's samples read as a single column
The Usage section's three feature blocks (Exceptions, Your own objects, Mandatory context) SHALL place their heading above their text, their code sample and their log output, in one column, like the section's main sample, instead of a two-column layout with a separate heading column.

#### Scenario: Heading sits above its text and samples
- **WHEN** a visitor reads one of the three blocks
- **THEN** the block shows its heading, then its text, then its code sample and its log output, in that order, in one column

#### Scenario: Prose keeps a readable measure
- **WHEN** a block's text sits in the wider column
- **THEN** the text still wraps within the measure it had in the two-column layout

#### Scenario: The other sections keep their layout
- **WHEN** a visitor reads the other sections' feature rows
- **THEN** those rows keep the two-column layout they had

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
The project SHALL provide a task runner command that assembles the site's files into a temporary directory and opens the main page from the file system, so a contributor can preview the site without a server and without a port.

#### Scenario: Local preview is started
- **WHEN** a contributor runs the local site command
- **THEN** the site is assembled into a temporary directory and the main page is opened from it

### Requirement: The site is published by a dedicated workflow
The project SHALL publish the site through a GitHub Actions workflow that assembles the site's files into the deployed artifact.

#### Scenario: Publication runs
- **WHEN** a publication run starts
- **THEN** the deployed artifact contains the site's files, and the site is published to GitHub Pages

#### Scenario: Workflow permissions are inspected
- **WHEN** a reviewer inspects the publication workflow
- **THEN** it requests read access to repository contents and the permissions needed to deploy to GitHub Pages, and no write access to repository contents

### Requirement: Publication runs on site changes to develop and can be started manually
The publication workflow SHALL run for pushes to `develop` that change the site, SHALL NOT run for pushes to other branches, and SHALL be startable manually.

#### Scenario: Site change is pushed to develop
- **WHEN** a commit touching the site is pushed to `develop`
- **THEN** a publication run starts for that push

#### Scenario: Unrelated change is pushed to develop
- **WHEN** a commit that does not touch the site is pushed to `develop`
- **THEN** no publication run starts

#### Scenario: Manual run
- **WHEN** the publication workflow is started manually
- **THEN** the site is assembled and published to GitHub Pages
