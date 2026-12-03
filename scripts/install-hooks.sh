#!/bin/sh
# Installs a Git pre-push hook that runs ktlint and detekt before every push.
# Usage, from the repository root: sh scripts/install-hooks.sh
set -e

root="$(git rev-parse --show-toplevel)"
hooks="$(git rev-parse --git-path hooks)"
mkdir -p "$hooks"

cat > "$hooks/pre-push" <<'HOOK'
#!/bin/sh
# Installed by scripts/install-hooks.sh. Skip once with: git push --no-verify
cd "$(git rev-parse --show-toplevel)" || exit 1
echo "pre-push: running ktlintCheck and detekt..."
./gradlew ktlintCheck detekt --quiet || {
  echo "pre-push: fix the issues above (./gradlew ktlintFormat helps), then push again."
  exit 1
}
HOOK

chmod +x "$hooks/pre-push"
echo "pre-push hook installed in $hooks (repository: $root)."
