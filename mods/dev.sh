#!/usr/bin/env bash
set -euo pipefail

betterpets_root="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
betterpets_java="$betterpets_root/.tools/jdk-21/Contents/Home"

if [[ -x "$betterpets_java/bin/java" ]]; then
    export JAVA_HOME="$betterpets_java"
    export PATH="$JAVA_HOME/bin:$PATH"
elif [[ -z "${JAVA_HOME:-}" ]] && [[ -x /usr/libexec/java_home ]]; then
    if betterpets_java="$(/usr/libexec/java_home -v 21 2>/dev/null)"; then
        export JAVA_HOME="$betterpets_java"
        export PATH="$JAVA_HOME/bin:$PATH"
    fi
fi

export GRADLE_USER_HOME="${GRADLE_USER_HOME:-$betterpets_root/.gradle-user-home}"
cd "$betterpets_root"
exec ./gradlew "$@"
