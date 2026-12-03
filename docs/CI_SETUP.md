# CI setup (for the repository admin)

`.github/workflows/strict-ci.yml` runs on every pull request to `main` or `dev`, and on every push to `dev`. Its jobs are `secret-and-hygiene-scan`, `code-quality-and-lint` (ktlint, detekt, Android lint), `unit-tests` and `build-verification`. It needs no secret and no paid service: GitHub Actions minutes are free on public repositories.

Each Gradle job first runs `scripts/ci-warmup-gradle.sh`, which downloads the Gradle plugins with up to 3 tries, because the Gradle plugin portal sometimes fails for a moment. Only this download is retried: lint, tests and builds run once, so a real error is never hidden.

`.github/workflows/release.yml` delivers the app: a tag `vX.Y.Z` on `main` publishes a signed APK as a GitHub Release. See section 3.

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

## 3. Continuous delivery: publish a new version

### One-time setup (admin)

1. Create the release key once, on a machine with a JDK (Android Studio ships one):

   ```sh
   keytool -genkeypair -v -keystore afriassist-release.keystore -alias afriassist      -keyalg RSA -keysize 4096 -validity 10000
   ```

   Keep this file and its passwords in a safe place (password manager plus an offline copy). **If it is lost, no phone can install an update of the app any more.** Never commit it.

2. Encode it in base64:
   * Linux or macOS: `base64 -w0 afriassist-release.keystore > keystore.b64` (on macOS: `base64 -i afriassist-release.keystore -o keystore.b64`)
   * Windows PowerShell: `[Convert]::ToBase64String([IO.File]::ReadAllBytes("afriassist-release.keystore")) > keystore.b64`

3. In **Settings > Secrets and variables > Actions**, add four repository secrets:
   * `RELEASE_KEYSTORE_BASE64`: the content of `keystore.b64`
   * `RELEASE_KEYSTORE_PASSWORD`: the keystore password
   * `RELEASE_KEY_ALIAS`: `afriassist`
   * `RELEASE_KEY_PASSWORD`: the key password

   Then delete `keystore.b64`.

### Each release

Merge `dev` into `main` through a pull request, then tag the merge commit:

```sh
git switch main && git pull
git tag v1.0.0
git push origin v1.0.0
```

The workflow checks that the tag is on `main`, builds the APK with `versionName` 1.0.0 and `versionCode` 10000 (major x 10000 + minor x 100 + patch), verifies its signature and publishes it under **Releases** with notes generated from the merged pull requests. Testers download the `.apk` from there. Each new tag must be higher than the last one, or phones refuse the update.

On pull requests that change the build files, the same workflow only checks that the release build compiles. It publishes nothing.

## 4. For developers: check style before pushing

`code-quality-and-lint` rejects badly formatted code (ktlint) and code smells (detekt, rules in `config/detekt/detekt.yml`). When it fails, download the `lint-report` artifact from the run to see each file and line.

To catch this before CI, install the pre-push hook once per clone:

```sh
sh scripts/install-hooks.sh
```

Every `git push` then runs `./gradlew ktlintCheck detekt` and stops on an error. `./gradlew ktlintFormat` fixes most style errors by itself. `git push --no-verify` skips the hook once.
