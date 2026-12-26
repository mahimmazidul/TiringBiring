# Changelogs

F-Droid reads `changelogs/<versionCode>.txt`, and `versionCode` here is the commit count of the
release commit (see the `versionCode` step in `.github/workflows/release.yml`), not something
hand-maintained in Gradle.

So a changelog file cannot be written until the release commit exists. The order is:

1. Commit everything the release contains.
2. `git rev-list --count HEAD` — that number is the new versionCode.
3. Add `changelogs/<that number>.txt`, plain text, under 500 characters.
4. Commit that file, then tag; the tag adds no commits, so the count still matches.
