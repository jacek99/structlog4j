# Proposal

## Why

The repo has no project-level documentation for AI coding agents. The existing `AGENTS.md` covers only the code-review-graph MCP tooling, so any agent working here must reconstruct the project's purpose, tech stack, and workflow rules from scratch — and nothing in the repo authoritatively states the two hard workflow rules the developer wants enforced (agents never commit; non-trivial changes go through OpenSpec).

## What Changes

- Extend the root `AGENTS.md` with a project overview: StructLog4J is a structured-logging library for Java built on the SLF4J API, emitting easily parsable key/value, JSON, or YAML log entries for log-aggregation services (Logstash, Splunk, ElasticSearch).
- Document the core technologies: Java 8, Gradle (multi-module: `structlog4j-api`, `structlog4j-json`, `structlog4j-yaml`, `structlog4j-test`), SLF4J, Lombok, javax.json (JSR 353), SnakeYAML, FindBugs static analysis.
- Add a hard rule: **the agent must never run `git commit` (or push/merge/tag) — only the developer commits.**
- Add a workflow rule: any change outside trivial ones (docs fixes, typos, small comments) must be made as an OpenSpec proposal (`openspec new change` → artifacts → apply → archive). OpenSpec is the primary mechanism for developing new features in this repo.
- Preserve the existing code-review-graph MCP section in `AGENTS.md` unchanged.

## Capabilities

Docs-only change — no system behavior changes, so `skip_specs: true` is set in `.openspec.yaml`.

### New Capabilities

None.

### Modified Capabilities

None.

## Impact

- Files: root `AGENTS.md` only (content prepended; existing MCP section kept).
- No code, build, dependency, or runtime impact.
- Future effect: agents reading `AGENTS.md` follow the OpenSpec-first workflow and leave committing to the developer.
