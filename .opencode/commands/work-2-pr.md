Ship the finished work in this checkout as a pull request, in this order:

1. Never operate on the default branch. Resolve it with `gh repo view --json defaultBranchRef --jq .defaultBranchRef.name`. If the current branch IS the default branch, stop and tell the user to run this from a feature branch or worktree.
2. Run the quality gates and abort on any failure — never push red. Record exact results (pass/fail counts) for the PR body:
   - `openspec validate --all` at the repo root
3. `git add .`, then commit in caveman-commit style, Conventional Commits format (`https://www.conventionalcommits.org/en/v1.0.0/`): `<type>(<scope>): <imperative summary>` — subject ≤50 chars, no trailing period; body only when the why is not obvious from the diff, wrapped at 72; end with `Closes #N` when an issue number is known.
4. `git push -u origin HEAD`.
5. Create the PR: `gh pr create --base <default-branch> --head <current-branch>`.
   - Title: the Conventional Commits subject (same shape as the commit subject).
   - Body sections:
     - `## Summary` — a detailed description of the work done, file by file, what and why, read from the actual diff and commits.
     - `## Gates` — every command from step 2 with its exact result.
     - `## Merge Danger` — one-way or two-way door plus blast radius.
   - Link the issue with `Closes #N` when one exists.
   Print the PR URL when done.

Extra context or issue number: $ARGUMENTS
