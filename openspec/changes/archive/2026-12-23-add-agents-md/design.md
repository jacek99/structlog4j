# Design

## Context

See proposal.md — Why/What. Current state: root `AGENTS.md` contains only a code-review-graph MCP tools section. This change prepends project documentation above it, keeping that section byte-for-byte intact. No specs exist in `openspec/specs/` yet; `skip_specs: true` is set because docs changes carry no system behavior.

## Goals / Non-Goals

**Goals:**
- An agent opening `AGENTS.md` first learns: what StructLog4J is, its module layout, core technologies, how to build/test, and two hard workflow rules.
- The two rules are stated imperatively so they survive as instructions regardless of which agent harness reads the file.

**Non-Goals:**
- No developer/contributor documentation (README already covers usage).
- No changes to code, build files, or the existing MCP section.

## Decisions

1. **Prepend new content above the existing code-review-graph section** rather than rewriting the file. Alternative: restructure the whole file — rejected, it touches content this change doesn't own and inflates review diff.
2. **No-commit rule is absolute and covers all repo-mutating git actions** (`git commit`, `push`, `merge`, `tag`) — even when the user asks, the agent declines and reminds that committing is the developer's job. Alternative: allow explicit user override — rejected by developer decision (grilled, 2026-11-22): the rule must be unconditional so no agent can talk itself into committing.
3. **Trivial-change boundary includes small single-file docs corrections** (grilled, 2026-11-22): trivial = typo/comment/whitespace fixes and small corrections to existing docs content in one file. Anything that adds new sections/files or touches code or build files requires an OpenSpec proposal. Alternative: stricter boundary where every docs edit needs a proposal — rejected as bureaucracy that would slow the exact kind of fix agents make most.
4. **AGENTS.md names the concrete OpenSpec entry points** (`openspec new change`, `openspec status --change`, apply via tasks) so the "OpenSpec-first" rule is actionable, not aspirational. OpenSpec is documented as the primary mechanism for developing new features in this repo.
5. **Include a short build/test section** (grilled: yes): `./gradlew build` and `./gradlew test`, noting `check` (FindBugs + tests) gates `build`. Keeps it to a few lines; no CI docs (none exist in repo).

## Risks / Trade-offs

- [Rules drift out of date if tooling changes] → The file is short and root-level; update it in the same change that changes the tooling.
- [An agent may judge its change "trivial" to dodge OpenSpec] → The boundary names concrete examples and says code/build/new-section changes are never trivial; when unsure, the file says: make an OpenSpec proposal.
- [Absolute no-commit rule can annoy a user who genuinely wants the agent to commit] → Accepted trade-off by explicit developer decision; the agent's job ends at a clean working tree.

## Migration Plan

Single-file docs edit; no rollout or rollback beyond `git checkout -- AGENTS.md`.
