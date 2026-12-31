#!/usr/bin/env bash
set -euo pipefail

BRANCH="$(git symbolic-ref --short HEAD)"
git fetch origin "$BRANCH"
git rebase "origin/$BRANCH"
python3 scripts/visual_check.py generate
python3 scripts/visual_check.py validate
python3 scripts/visual_check.py report
