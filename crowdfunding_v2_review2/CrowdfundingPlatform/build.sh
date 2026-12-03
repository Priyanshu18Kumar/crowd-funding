#!/usr/bin/env bash
# Builds CrowdFund.jar. Run this from the project folder:
#     ./build.sh          (or, if it is not executable: bash build.sh)
set -e

JAVAC="javac"
JAR="jar"
if [ -n "$JAVA_HOME" ]; then
  JAVAC="$JAVA_HOME/bin/javac"
  JAR="$JAVA_HOME/bin/jar"
fi

rm -rf out
"$JAVAC" -cp "lib/*" -d out $(find src -name "*.java")
"$JAR" cfm CrowdFund.jar manifest.mf -C out .

echo "Built CrowdFund.jar"
echo "Run it with:  java -jar CrowdFund.jar"
