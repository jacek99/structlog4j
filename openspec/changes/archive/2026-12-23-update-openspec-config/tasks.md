# Tasks

## 1. Project context

- [x] 1.1 Fill `context:` in `openspec/config.yaml` with structlog4j's purpose, module list, tech stack, and build/test commands (sourced from `AGENTS.md`, which stays the source of truth), and verify `openspec instructions proposal --change "update-openspec-config" --json` shows the populated context
- [x] 1.2 Delete the now-redundant scaffold comments under the `context:` key and verify the file still parses (`openspec instructions design --change "update-openspec-config" --json` exits 0)

## 2. Per-artifact rules

- [x] 2.1 Add `rules.proposal` and `rules.design`: mandatory grilling session (grill-me / grilling skill) before finalizing each artifact, plus OWASP/Cloudflare security-audit guidance applied to the plan at source, and verify `openspec instructions proposal --change "update-openspec-config" --json` and `... design ...` both show the rules
- [x] 2.2 Add `rules.design` and `rules.tasks` ponytail rules (reuse existing code, libraries, or standard SDK before writing new; no dependency for a few lines) and verify `openspec instructions tasks --change "update-openspec-config" --json` shows them
- [x] 2.3 Add the `rules.tasks` security gate — every tasks.md must end with a final task running the full security-audit workflow (shared `security-audit` skill: OWASP secure-agent-playbook + Cloudflare security-audit-skill) over the change's diff, unresolved findings blocking — and verify it appears in the `tasks` instructions JSON

## 3. Verification

- [x] 3.1 Verify `openspec validate "update-openspec-config"` passes with zero spec deltas (`skip_specs: true` honored)
- [x] 3.2 Run the full security-audit workflow on this change's diff and resolve or document its findings — literally the last task (per design decisions 4–5: every change, docs-only included, audit last)

## Workflow follow-up

- Run `code-review-graph update` after implementation (AGENTS.md Hard Rule 3)
- Remind the developer to commit (AGENTS.md Hard Rule 1 — agent never commits)
