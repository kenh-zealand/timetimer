#!/usr/bin/env bash
# Installerer værktøjer lokalt i projektet og bygger en debug-APK.
set -euo pipefail
cd "$(dirname "$0")"
project_dir="$PWD"
tools_dir="$project_dir/.tools"
mkdir -p "$tools_dir" "$project_dir/.gradle-home"
for cmd in curl unzip tar; do
  command -v "$cmd" >/dev/null || { printf 'Manglende værktøj: %s. Installér det med apt.\n' "$cmd" >&2; exit 1; }
done
if ! command -v javac >/dev/null; then
  if [[ ! -x "$tools_dir/jdk/bin/javac" ]]; then
    echo 'Henter JDK 21 fra Eclipse Adoptium...'
    curl --fail --location --retry 3 'https://api.adoptium.net/v3/binary/latest/21/ga/linux/x64/jdk/hotspot/normal/eclipse' -o "$tools_dir/jdk.tar.gz"
    mkdir -p "$tools_dir/jdk"
    tar -xzf "$tools_dir/jdk.tar.gz" --strip-components=1 -C "$tools_dir/jdk"
    rm "$tools_dir/jdk.tar.gz"
  fi
  export JAVA_HOME="$tools_dir/jdk"
  export PATH="$JAVA_HOME/bin:$PATH"
fi
export ANDROID_HOME="$tools_dir/android-sdk"
export GRADLE_USER_HOME="$project_dir/.gradle-home"
if [[ ! -x "$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" ]]; then
  echo 'Henter Android SDK Command-line Tools...'
  mkdir -p "$ANDROID_HOME/cmdline-tools" "$tools_dir/sdk-unpack"
  curl --fail --location --retry 3 'https://dl.google.com/android/repository/commandlinetools-linux-13114758_latest.zip' -o "$tools_dir/android-tools.zip"
  unzip -q "$tools_dir/android-tools.zip" -d "$tools_dir/sdk-unpack"
  mv "$tools_dir/sdk-unpack/cmdline-tools" "$ANDROID_HOME/cmdline-tools/latest"
  rm -rf "$tools_dir/sdk-unpack" "$tools_dir/android-tools.zip"
fi
sdkmanager="$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager"
echo 'Acceptér Android SDK-licenserne, når du bliver spurgt.'
"$sdkmanager" --licenses
"$sdkmanager" 'platform-tools' 'platforms;android-35' 'build-tools;35.0.0'
if [[ ! -x "$tools_dir/gradle-8.9/bin/gradle" ]]; then
  echo 'Henter Gradle 8.9...'
  curl --fail --location --retry 3 'https://services.gradle.org/distributions/gradle-8.9-bin.zip' -o "$tools_dir/gradle.zip"
  unzip -q "$tools_dir/gradle.zip" -d "$tools_dir"
  rm "$tools_dir/gradle.zip"
fi
mkdir -p "$tools_dir/test-classes"
javac -d "$tools_dir/test-classes" app/src/main/java/dk/keha/visueltimer/TimerMath.java tests/TimerMathTest.java
java -cp "$tools_dir/test-classes" TimerMathTest
"$tools_dir/gradle-8.9/bin/gradle" --no-daemon :app:assembleDebug
apk='app/build/outputs/apk/debug/app-debug.apk'
"$ANDROID_HOME/build-tools/35.0.0/apksigner" verify --verbose "$apk"
printf '\nAPK klar: %s/%s\n' "$project_dir" "$apk"
