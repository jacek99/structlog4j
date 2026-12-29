# Spec Delta
## ADDED Requirements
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
