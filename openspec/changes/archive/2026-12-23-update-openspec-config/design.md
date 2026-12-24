# Design

## Context

`openspec/config.yaml` is the commented-out scaffold (schema line + comments only). `openspec instructions <artifact> --change <name>` therefore injects no project context and no rules into artifact prompts. All project knowledge currently lives in `AGENTS.md`, which artifact-creating agents may or may not read. See proposal.md - Why.

Decisions below were hardened in a grilling session (grill-me) with the user; three branches were resolved explicitly and one was closed by taking the user's literal pick.

## Goals / Non-Goals

**Goals:**

- `context:` gives every artifact-creating agent the project's purpose, modules, stack, and build commands without re-reading `AGENTS.md`.
- `rules:` enforce, at the artifact level: grilling design review, ponytail reuse discipline, and OWASP/Cloudflare security review.
- Stay on the package `spec-driven` schema — pure YAML content change, no schema fork.

**Non-Goals:**

- No edits to `AGENTS.md`, apm manifest, or installed skills.
- No rules on the `specs` artifact — specs are behavior contracts; the directives target the artifacts where scope, code choices, and implementation are decided (proposal, design, tasks).
- No enforcement tooling beyond what `openspec instructions` already provides (rule text is advisory to the agent reading it).

## Decisions

1. **Context = summary of AGENTS.md, not a copy.** Purpose, module list, stack (Java 8, Gradle, SLF4J, Lombok, javax.json/JSR 353, SnakeYAML, FindBugs), and `./gradlew build`/`test`. Alternative: copy AGENTS.md wholesale — rejected: two copies drift; context stays a summary and points to AGENTS.md as source of truth.
2. **Grilling: always, on proposal AND design (user-confirmed).** Config rules are per-artifact; explore and propose workflows both write `proposal.md` and `design.md`, so rules on those two artifacts cover both workflows without workflow-level config (which config.yaml does not support). Alternative: design-only, or non-trivial-only — rejected by user; zero exemptions is also the simplest rule to state.
3. **Rules placement: per-artifact only (user-confirmed).** Rules are injected into exactly the artifact prompts that need them; no blanket "always apply X" line inside `context:`. Context stays purely descriptive.
4. **Security: two stages (user-confirmed "full audit every change"; placement confirmed: the audit is the literal last task of every tasks.md).**
   - Propose phase — `proposal` and `design` rules: apply OWASP secure-agent-playbook / Cloudflare security-audit-skill guidance (deployed as the shared `security-audit` skill) to harden the plan at source. A full 6-phase audit is impossible here: there is no code diff yet.
   - Apply phase — `tasks` rule: every tasks.md must **end with a final task** that runs the full security-audit workflow over the completed change's diff; unresolved findings block completion of that last task, and so of the change.
5. **"Every change" means every change, including docs/config-only (literal reading of the user's pick).** Consequence: this very change's apply phase runs the full audit on its own diff. Zero exemptions = simplest rule to enforce. Alternative (trust-boundary trigger, docs exemption) was offered and declined.
6. **Ponytail: rules on design + tasks.** Reuse existing repo code, installed libraries, or the standard SDK (java.util, javax.json, SLF4J API) before writing new code; never add a dependency for a few lines. Design decides reuse, tasks verify it.
7. **Skills referenced by exact deployed names:** `grill-me` / `grilling`, `ponytail`, `security-audit` (shared deployment of OWASP secure-agent-playbook + cloudflare/security-audit-skill per `apm.yml`), with purpose stated alongside each name so a renamed or missing skill still tells the agent what to do.
8. **`skip_specs: true` for this change.** Agent-workflow configuration only — no runtime behavior, zero spec deltas; do not invent requirements to satisfy validation.

## Risks / Trade-offs

- [Full-audit burden on every change, docs included] → Deliberate policy choice; the audit scopes to the change's diff, and the gate sits at tasks-completion so planning is never blocked.
- [Rule text is advisory; an agent may ignore it] → `openspec instructions` injects rules into every artifact prompt; this repo's openspec-propose skill already loads grill-me for design; AGENTS.md Hard Rules back the policy.
- [Context duplicates AGENTS.md content and can drift] → Summary-level only; context itself names AGENTS.md as source of truth.
- [Skill renames via `apm update` would stale the directives] → Each rule states the skill's purpose next to its name (see decision 7).

## Open Questions

None — all branches resolved in the grilling session.
