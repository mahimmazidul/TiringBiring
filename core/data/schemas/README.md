# Exported Room schemas

The exact schema of every version of `TiringBiringDatabase`, written here by
`room.schemaLocation` in `core/data/build.gradle.kts` and committed so that

- a migration test can build the *old* database from the JSON rather than from a guess,
- the generated code does not depend on which machine compiled it,
- and a reviewer can diff two versions of the schema in a pull request.

Versions **7** and **8** exist here. Versions 1–6 were never exported (the schemas were not committed
at the time), so a `MigrationTestHelper` run from 6 → 7 would need `6.json` first: check out the
commit before `spent_millis` landed, build once, and copy the exported file in. Every version from
here on is exported by CI and uploaded as the `room-schemas` artifact, so this folder should
never fall behind again.

Do not hand-edit these files.
