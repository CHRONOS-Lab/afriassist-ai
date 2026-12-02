# CI setup (for the repository admin)

Two workflows run on every pull request to `main` or `dev`:

* `strict-ci.yml` runs `secret-and-hygiene-scan`, `code-quality-and-lint`, `unit-tests` and `build-verification`. It also runs on every push to `dev`.
* `security-gate.yml` runs `claude-ai-security-gate`, a security review of the pull request's changes. It fails on any CRITICAL or HIGH finding.

## 1. Add the `ANTHROPIC_API_KEY` secret

Until this secret exists, `claude-ai-security-gate` fails on purpose with "ANTHROPIC_API_KEY is missing".

1. Create an API key in the Claude Console at https://platform.claude.com (API keys page). Set a monthly spend limit there: every pull request scan is billed.
2. On GitHub, open the repository, then **Settings > Secrets and variables > Actions**.
3. Click **New repository secret**. Name: `ANTHROPIC_API_KEY`. Value: the key. Save.
4. Re-run the security gate on an open pull request to check that it passes.

Keep **Settings > Actions > General > "Send secrets to workflows from fork pull requests"** off. A pull request from a fork fails the security gate by design: ask the contributor to push a branch to this repository instead.

## 2. Protect `main` and `dev` with a branch ruleset

1. Open **Settings > Rules > Rulesets > New ruleset > New branch ruleset**.
2. Name: `protect-main-dev`. Enforcement status: **Active**.
3. **Target branches > Add target > Include by pattern**: add `main`, then `dev`.
4. Turn on these rules:
   * **Restrict deletions**
   * **Block force pushes**
   * **Require a pull request before merging**, with **Required approvals: 1** and **Dismiss stale pull request approvals when new commits are pushed**.
   * **Require status checks to pass**, with **Require branches to be up to date before merging**. Click **Add checks** and add each of these:
     * `secret-and-hygiene-scan`
     * `code-quality-and-lint`
     * `unit-tests`
     * `build-verification`
     * `claude-ai-security-gate` (add it only after step 1, or every pull request stays blocked)
5. Leave **Bypass list** empty so the rules apply to everyone, admins included.
6. Click **Create**.

A check appears in the **Add checks** list only after it has run once. Open a pull request first if a name is missing.

## 3. Optional: code owners

`.github/CODEOWNERS` is fully commented out. Put real GitHub usernames in it, uncomment the lines, then turn on **Require review from Code Owners** in the ruleset.
