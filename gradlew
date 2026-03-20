#!/bin/sh

DIRNAME=$(dirname "$0")
APP_HOME=$(cd "$DIRNAME" && pwd -P)
CLASSPATH="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"

if ! command -v java >/dev/null 2>&1; then
  echo "ERROR: java not found in PATH." >&2
  exit 1
fi

exec java -Xmx64m -Xms64m -Dorg.gradle.appname=gradlew -classpath "$CLASSPATH" org.gradle.wrapper.GradleWrapperMain "$@"
