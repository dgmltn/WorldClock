#!/usr/bin/env bash
# Prints the latest stable version of each dependency/plugin used by this project,
# read live from Maven Central and Google Maven. Run before bumping libs.versions.toml.
set -euo pipefail

# Latest stable (no alpha/beta/rc/dev/eap/M) version from a Maven Central maven-metadata.xml
central() { # group/path artifact
  local path="$1" name="$2"
  local v
  v=$(curl -sf "https://repo1.maven.org/maven2/${path}/maven-metadata.xml" \
    | grep -oE '<version>[^<]+</version>' \
    | sed -E 's|</?version>||g' \
    | grep -viE 'alpha|beta|rc|dev|eap|snapshot|-M[0-9]' \
    | sort -V | tail -1) || v="?"
  printf '%-45s %s\n' "$name" "$v"
}

# Latest stable version of an artifact from a Google Maven group-index.xml
google() { # group artifact name
  local group_path="${1//.//}" artifact="$2" name="$3"
  local v
  v=$(curl -sf "https://dl.google.com/dl/android/maven2/${group_path}/group-index.xml" \
    | grep -oE "<${artifact} versions=\"[^\"]+\"" \
    | sed -E 's/.*versions="//; s/"$//' \
    | tr ',' '\n' \
    | grep -viE 'alpha|beta|rc|dev' \
    | sort -V | tail -1) || v="?"
  printf '%-45s %s\n' "$name" "$v"
}

echo "== Plugins / toolchain =="
central "org/jetbrains/kotlin/kotlin-stdlib" "kotlin"
central "com/google/devtools/ksp/com.google.devtools.ksp.gradle.plugin" "ksp"
google  "com.android.tools.build" "gradle" "agp"
central "org/jetbrains/compose/org.jetbrains.compose.gradle.plugin" "compose-multiplatform"
curl -sf https://services.gradle.org/versions/current | grep -oE '"version" *: *"[^"]+"' | head -1 | sed -E 's/.*"version" *: *"/gradle (wrapper)                              /; s/"//'

echo
echo "== KMP libraries (Maven Central) =="
central "org/jetbrains/kotlinx/kotlinx-coroutines-core" "kotlinx-coroutines"
central "org/jetbrains/kotlinx/kotlinx-serialization-json" "kotlinx-serialization"
central "org/jetbrains/kotlinx/kotlinx-datetime" "kotlinx-datetime"
central "io/insert-koin/koin-core" "koin"
central "io/insert-koin/koin-compose-viewmodel" "koin-compose-viewmodel"
central "io/ktor/ktor-client-core" "ktor"
central "io/coil-kt/coil3/coil-compose" "coil"
central "co/touchlab/kermit" "kermit"
central "dev/jamesyox/kastro" "kastro"
central "org/jetbrains/androidx/lifecycle/lifecycle-viewmodel-compose" "jb-lifecycle"
central "org/jetbrains/compose/ui/ui-tooling-preview" "jb-ui-tooling-preview (=CMP)"

echo
echo "== AndroidX (Google Maven) =="
google "androidx.room3" "room3-runtime" "room3"
google "androidx.room" "room-gradle-plugin" "room-gradle-plugin (2.x line)"
google "androidx.sqlite" "sqlite-bundled" "sqlite-bundled"
google "androidx.datastore" "datastore-preferences" "datastore"
google "androidx.activity" "activity-compose" "activity-compose"
google "androidx.core" "core-ktx" "core-ktx"
