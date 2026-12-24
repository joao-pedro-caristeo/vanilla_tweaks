#!/usr/bin/env bash
set -euo pipefail

repo_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$repo_dir"

: "${JAVA21_HOME:?Set JAVA21_HOME to a JDK 21 installation}"
: "${JAVA25_HOME:?Set JAVA25_HOME to a JDK 25 installation}"
for java_home in "$JAVA21_HOME" "$JAVA25_HOME"; do
    if [[ ! -x "$java_home/bin/java" ]]; then
        printf 'Missing Java executable: %s/bin/java\n' "$java_home" >&2
        exit 1
    fi
done

version="$(sed -n 's/^mod_version=//p' gradle.properties)"
if [[ -z "$version" ]]; then
    printf 'Missing mod_version in gradle.properties\n' >&2
    exit 1
fi

targets=(
    forge-1.20.1
    fabric-1.20.1
    fabric-1.21.1
    forge-1.21.11
    fabric-1.21.11
    neoforge-1.21.11
    forge-26.2
    fabric-26.2
    neoforge-26.2
    forge-26.3
    fabric-26.3
    neoforge-26.3
    forge-26.4
    fabric-26.4
    neoforge-26.4
)

export JAVA_HOME_21="$JAVA21_HOME"
export JAVA_HOME_25="$JAVA25_HOME"

JAVA_HOME="$JAVA21_HOME" ./gradlew build "$@"
for target in "${targets[@]}"; do
    JAVA_HOME="$JAVA25_HOME" ./targets/gradlew -p targets "-Ptarget=$target" ":$target:build" "$@"
done

# Check the exact release artifacts before collecting any files.
root_jar="build/libs/vanillatweaks-$version.jar"
release_jars=("$root_jar")
release_names=("vanillatweaks-neoforge-1.21.1-$version.jar")

for target in "${targets[@]}"; do
    name="vanillatweaks-$target-$version"
    classifier=""
    if [[ "$target" == "forge-1.20.1" ]]; then
        classifier="-srg"
    fi
    release_jars+=("targets/$target/build/libs/$name$classifier.jar")
    release_names+=("$name.jar")
done

for jar in "${release_jars[@]}"; do
    if [[ ! -s "$jar" ]]; then
        printf 'Missing release JAR: %s\n' "$jar" >&2
        exit 1
    fi
done

mkdir -p dist
for index in "${!release_jars[@]}"; do
    cp "${release_jars[$index]}" "dist/${release_names[$index]}"
done

printf 'Collected %s Vanilla Tweaks %s release JARs in %s/dist\n' "${#release_jars[@]}" "$version" "$repo_dir"
