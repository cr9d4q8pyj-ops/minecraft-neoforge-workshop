#!/usr/bin/env bash
set -euo pipefail
simurail_dir="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
exec "$simurail_dir/../dev.sh" -p "$simurail_dir/highspeed-patch" build --console=plain "$@"
