#!/bin/sh
# Downloads Gradle plugins and loads the build configuration, with retries.
# The Gradle plugin portal sometimes fails for a moment on GitHub runners.
# This step only retries the download: builds and tests still run once,
# so a real failure is never hidden by a retry.
# Usage, from the repository root: sh scripts/ci-warmup-gradle.sh

attempts=3
delay="${CI_RETRY_DELAY:-20}"
i=1
while [ "$i" -le "$attempts" ]; do
  echo "Gradle warm-up, attempt $i/$attempts"
  if ./gradlew help --quiet; then
    exit 0
  fi
  if [ "$i" -lt "$attempts" ]; then
    wait=$((delay * i))
    echo "Download failed, retrying in ${wait}s..."
    sleep "$wait"
  fi
  i=$((i + 1))
done

echo "::error::Gradle could not download its plugins after $attempts attempts. Use Re-run failed jobs later."
exit 1
