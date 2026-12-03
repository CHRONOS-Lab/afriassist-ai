# CI setup (for the repository admin)

`.github/workflows/strict-ci.yml` runs on every pull request to `main` or `dev`, and on every push to `dev`. Its jobs are `secret-and-hygiene-scan`, `code-quality-and-lint` (ktlint, detekt, Android lint), `unit-tests` and `build-verification`. It needs no secret and no paid service: GitHub Actions minutes are free on public repositories.

## 1. Protect `main` and `dev` with a branch ruleset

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
5. Leave **Bypass list** empty so the rules apply to everyone, admins included.
6. Click **Create**.

A check appears in the **Add checks** list only after it has run once. Open a pull request first if a name is missing.

## 2. Optional: code owners

`.github/CODEOWNERS` is fully commented out. Put real GitHub usernames in it, uncomment the lines, then turn on **Require review from Code Owners** in the ruleset.

## 3. For developers: check style before pushing

`code-quality-and-lint` rejects badly formatted code (ktlint) and code smells (detekt, rules in `config/detekt/detekt.yml`). When it fails, download the `lint-report` artifact from the run to see each file and line.

To catch this before CI, install the pre-push hook once per clone:

```sh
sh scripts/install-hooks.sh
```

Every `git push` then runs `./gradlew ktlintCheck detekt` and stops on an error. `./gradlew ktlintFormat` fixes most style errors by itself. `git push --no-verify` skips the hook once.
