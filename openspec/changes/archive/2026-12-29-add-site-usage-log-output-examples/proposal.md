# Proposal
## Why
The site's Usage section shows what to write but never what comes out: a visitor cannot connect a code sample to the log entry it produces. The README already closes that gap — its Usage section prints the resulting log line after every sample — but the site is the project's landing page and carries the same samples without the same output. The site should show the output too, so a first-time visitor sees the effect of each snippet without leaving for the README.

## What Changes
- `site/index.html`: the Usage section gains four output blocks — one under the main key/value sample, one under each of the three feature rows (Exceptions, Your own objects, Mandatory context). Each is a `Log output:` caption followed by a code block showing the log entry the sample above it produces, rendered in the plain-text Logback form the Overview section and the README already use (message first, then the key/value pairs, values in double quotes).
- The Exceptions output block shows the entry line, the exception's first line and `...` beneath it, standing in for the trimmed stack trace.
- The Mandatory context output block shows the main sample's log entry with the mandatory pairs appended, since the mandatory context supplier adds them to every entry.
- `site/style.css`: one new small caption rule for the `Log output:` label; the output itself reuses the existing `.code-block`.

## Capabilities
### New Capabilities
None.

### Modified Capabilities
- `project-site`: the main page's Usage section gains a requirement that every code sample is followed by the log output it produces.

## Impact
- **Files**: `site/index.html` (four output blocks plus their captions) and `site/style.css` (the caption rule). `site/site.js` is untouched — no behaviour is added, and the output blocks carry no copy control.
- **Content**: the output text is derived from the library's actual emission order — parameter order for the pairs, `errorMessage` where the exception sits in the parameter list, and the mandatory context pairs last — and from the values the README already uses. The README's own IToLog example prints `user=` where the object's `toLog()` returns `userName`; the site prints the key the code actually produces (`userName=`). That README line is left alone (out of scope) and is flagged for the maintainer.
- **Dependencies**: none. No new asset, script, external request or library.
- **Publication**: live on the next merge to `develop` through the existing Pages workflow; the `site/**` path filter already covers the changed files.
- **Unaffected**: the published artifact, the public `ILogger` / `SLoggerFactory` API, the library's behaviour and the site's other sections.
