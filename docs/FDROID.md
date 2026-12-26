# F-Droid listing

Everything F-Droid needs about the app, in one place. The recipe lives in
[f-droid/fdroiddata](https://gitlab.com/fdroid/fdroiddata) under
`metadata/com.mahimmazidul.tiringbiring.yml`; this file is the draft of it.

## Identity

| Field | Value |
|---|---|
| Application ID | `com.mahimmazidul.tiringbiring` |
| Name | TiringBiring |
| Summary (80 chars max) | Offline tasks, focus timer, reminders and the people you keep close. |
| Licence | GPL-3.0-or-later |
| Category | Productivity |
| Anti-features | none |
| Website / Source | https://github.com/mahimmazidul/TiringBiring |
| Issue tracker | https://github.com/mahimmazidul/TiringBiring/issues |

No anti-features apply: no ads, no tracking, no network permission at all, no
non-free dependencies, no account. The app does not request `INTERNET`.

## Draft recipe

```yaml
Categories:
  - Productivity
License: GPL-3.0-or-later
AuthorName: Mahim Mazidul
WebSite: https://github.com/mahimmazidul/TiringBiring
SourceCode: https://github.com/mahimmazidul/TiringBiring
IssueTracker: https://github.com/mahimmazidul/TiringBiring/issues
Changelog: https://github.com/mahimmazidul/TiringBiring/blob/dev/CHANGELOG.md
Donate: https://github.com/sponsors/mahimmazidul

AutoName: TiringBiring
Summary: Offline tasks, focus timer, reminders and the people you keep close.
Description: |-
  TiringBiring keeps a day's worth of things in one place: tasks, a focus timer,
  reminders you can write the way you would say them, the people you keep
  meaning to call, and one quote that changes at midnight.

  It works entirely offline. There is no account, no sync server and no
  analytics; the app does not request the internet permission. Everything is
  stored in a local database, and the export produces a JSON file you can keep
  or import again.

RepoType: git
Repo: https://github.com/mahimmazidul/TiringBiring

Builds:
  - versionName: 0.8.0
    versionCode: 103
    commit: v0.8.0
    subdir: app
    gradle:
      - yes
    prebuild: echo "no prebuild step"

AutoUpdateMode: Version
UpdateCheckMode: Tags
CurrentVersion: 0.8.0
CurrentVersionCode: 103
```

Notes on the build: the release workflow passes `-PversionCode` and
`-PversionName`; without them the build falls back to `gradle/libs.versions.toml`,
which is why F-Droid's build needs nothing special. Signing is stripped by
F-Droid as usual — the app has no signature checks and no Play Integrity, so a
F-Droid build behaves identically to the GitHub one, apart from not being able
to update an install signed with the GitHub key in place.

## Where the store text comes from

* `fastlane/metadata/android/en-US/title.txt`
* `fastlane/metadata/android/en-US/short_description.txt` (the summary, ≤ 80 chars)
* `fastlane/metadata/android/en-US/full_description.txt`
* `fastlane/metadata/android/en-US/changelogs/<versionCode>.txt`
* `fastlane/metadata/android/en-US/images/phoneScreenshots/1.png` … `6.png`

F-Droid reads that fastlane tree first and only falls back to the recipe above
when a file is missing, so the text is edited in one place.

## Discovery

F-Droid has no tag field; apps are found through the category, the summary and
the search index. The terms the listing is written around — tasks, to-do,
reminders, Pomodoro / focus timer, quotes, personal CRM, offline, private — are
the ones people actually type. On GitHub the same words are set as repository
topics.
