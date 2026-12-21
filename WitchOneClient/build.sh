#!/usr/bin/env bash
set -euo pipefail

if ! command -v java >/dev/null 2>&1; then
  echo "Java 8 JDK is required."
  exit 1
fi

if ! command -v gradle >/dev/null 2>&1; then
  echo "Gradle 2.14.1 is required. Install it or use the GitHub Actions workflow."
  exit 1
fi

java -version
gradle --version
gradle --no-daemon clean build
