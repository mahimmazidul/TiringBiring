#!/usr/bin/env python3
"""
The body of a GitHub release: the changelog entry for that version, and nothing else.

A release page is the only place most people read about a new version, so it is not allowed to be a
list of commit subjects or a generated summary of one. It is the section of `CHANGELOG.md` written
for whoever is deciding whether to update, in the same words as the file in the repository — so the
two cannot disagree. A version with no entry fails the release instead of shipping a page that says
nothing.
"""
from __future__ import annotations

import re
import sys
from pathlib import Path

CHANGELOG = Path(__file__).resolve().parent.parent / "CHANGELOG.md"


def section(version: str) -> str:
    text = CHANGELOG.read_text(encoding="utf-8")
    pattern = re.compile(
        rf"^## \[{re.escape(version)}\][^\n]*\n(.*?)(?=^## \[|\Z)",
        re.S | re.M,
    )
    match = pattern.search(text)
    if match is None:
        raise SystemExit(
            f"CHANGELOG.md has no '## [{version}]' section — write what changed for a person "
            f"before tagging, so the release page can say it"
        )
    return match.group(1).strip()


def main() -> int:
    if len(sys.argv) != 2:
        raise SystemExit("usage: release_notes.py <version>")
    print(section(sys.argv[1]))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
