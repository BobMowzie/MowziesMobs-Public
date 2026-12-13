#!/bin/sh
# Runs Gradle in a JDK 25 container; host has no Java.
exec docker run --rm \
  -u "$(id -u):$(id -g)" \
  -e GRADLE_USER_HOME=/gradle-home \
  -v "$HOME/.gradle-mowzie:/gradle-home" \
  -v "$(cd "$(dirname "$0")" && pwd):/work" \
  -w /work \
  eclipse-temurin:25-jdk \
  ./gradlew --no-daemon "$@"
