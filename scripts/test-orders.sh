#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
: "${JAVA_HOME:?Configure JAVA_HOME}"
: "${JSON_TEST_JAR:?Provide official org.json test jar}"
mkdir -p build/order-tests
"$JAVA_HOME/bin/javac" -encoding UTF-8 -cp "$JSON_TEST_JAR" -d build/order-tests tests/jvm/android/content/Context.java tests/jvm/android/content/SharedPreferences.java tests/jvm/android/content/res/AssetManager.java app/src/main/java/com/neonshift/app/OrderCounter.java tests/jvm/com/neonshift/app/OrderCounterTest.java
"$JAVA_HOME/bin/java" -cp "build/order-tests:$JSON_TEST_JAR" com.neonshift.app.OrderCounterTest
