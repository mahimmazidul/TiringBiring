# Changelogs

F-Droid reads `changelogs/<versionCode>.txt`, where `versionCode` is the commit count of the
release commit (see `versionCode` in the release workflow). One file per release, plain text,
under 500 characters.

The current release, 0.9.0, carries the file named after its own versionCode; when a release
bumps the count, add a file for the new number before tagging.
