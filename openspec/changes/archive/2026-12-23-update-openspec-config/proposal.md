# Proposal

## Why

`openspec/config.yaml` is still the commented-out scaffold. It feeds `openspec instructions` — the context and per-artifact rules shown to agents creating change artifacts — yet it says nothing about structlog4j (Java 8, SLF4J, Gradle multi-module) and enforces none of this repo's agent-workflow standards (grilling design review, ponytail reuse discipline, security review). Every new change re-derives that context from `AGENTS.md` or not at all.

## What Changes

- Fill `context:` with the project's purpose, modules, tech stack, and build/test commands (sourced from `AGENTS.md`).
- Add per-artifact `rules:` in `openspec/config.yaml`:
  - **proposal** and **design** (covers the explore and propose workflows, which both write these artifacts): run the **grilling skill** (`grill-me`) for detailed design review before finalizing.
  - **design** and **tasks**: apply **ponytail** — reuse code already available in this repo, its libraries, or the standard SDK before writing new code; never add a dependency for a few lines.
  - **proposal**, **design**, **tasks** (covers the propose and apply workflows): use the **OWASP secure-agent-playbook and Cloudflare security-audit-skill** review skills (deployed as the shared `security-audit` skill) to enforce secure coding at source. Every tasks.md ends with a final task running the full security audit; unresolved findings block completion.

## Capabilities

### New Capabilities

None — agent-workflow configuration only, no runtime behavior.

### Modified Capabilities

None.

## Impact

- `openspec/config.yaml` only. It is consumed by `openspec instructions <artifact> --change <name>`, which injects `context` and `rules` into artifact-creation prompts for all future changes (explore, propose, continue, apply).
