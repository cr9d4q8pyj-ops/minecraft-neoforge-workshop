#!/usr/bin/env bash
set -euo pipefail
spherefix_dir="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
if [[ -x "$spherefix_dir/../dev.sh" ]]; then
    spherefix_runner="$spherefix_dir/../dev.sh"
else
    spherefix_runner="$spherefix_dir/gradlew"
fi
exec "$spherefix_runner" -p "$spherefix_dir/sphere-fix" build --console=plain "$@"
