#!/bin/sh
# Gradle start-up script for POSIX (bootstrap – run `gradle wrapper` once if jar missing)
APP_HOME=$(cd "$(dirname "$0")" && pwd)
WRAPPER_JAR="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"
if [ ! -f "$WRAPPER_JAR" ]; then
  echo "gradle-wrapper.jar not found."
  echo "Generate it with: gradle wrapper --gradle-version 8.9"
  exit 1
fi
exec java -jar "$WRAPPER_JAR" "$@"
