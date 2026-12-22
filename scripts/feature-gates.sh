#!/usr/bin/env bash
# Show FeatureLevel gates, excluding permanent infrastructure.
# If a level is given, show only gates at that level. If a revision is given, read the
# tree at that revision instead of the working tree; the output has no revision prefix,
# so two revisions can be compared with diff.
#
# Usage:
#   ./scripts/feature-gates.sh               # all FeatureLevel gates
#   ./scripts/feature-gates.sh beta          # only BETA gates
#   ./scripts/feature-gates.sh ga            # only GA gates
#   ./scripts/feature-gates.sh beta <rev>    # BETA gates at <rev>
#   ./scripts/feature-gates.sh all <rev>     # all gates at <rev>

set -euo pipefail

# Permanent infrastructure — these are NOT gates to remove when promoting β → GA.
PERMANENT=(
    "ModernFixMixinPlugin\.java.*!= FeatureLevel\.GA"
    "ModernFixEarlyConfig\.java.*return FeatureLevel\.GA"
    "ModernFixEarlyConfig\.java.*FeatureLevel requiredLevel = FeatureLevel\.GA"
)

join() { local IFS='|'; echo "$*"; }

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"

cd "$REPO_ROOT"

LEVEL="${1:-all}"
if [ "${LEVEL,,}" = all ]; then
    PATTERN="FeatureLevel\.[A-Z]+"
else
    PATTERN="FeatureLevel\.${LEVEL^^}"
fi

if [ $# -ge 2 ]; then
    REV="$2"
    git grep -E "$PATTERN" "$REV" -- src/ | sed "s|^$REV:||" | grep -v -E "$(join "${PERMANENT[@]}")" || true
else
    git grep -rE "$PATTERN" src/ | grep -v -E "$(join "${PERMANENT[@]}")" || true
fi
