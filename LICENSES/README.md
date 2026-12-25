# Third-party licenses

TiringBiring is GPL-3.0. Every dependency must remain compatible with GPL-3.0
and must not drag in proprietary or Play Services components.

## Bundled assets

| Asset | License | File |
|---|---|---|
| Nunito (font) | SIL Open Font License 1.1 | `OFL-Nunito.txt` |
| Fraunces (font) | SIL Open Font License 1.1 | `OFL-Fraunces.txt` |

## Dependency compatibility (current)

| Dependency | Version | License | GPL-3.0 compatible |
|---|---|---|---|
| AndroidX / Jetpack Compose | BOM 2026.12.00 | Apache-2.0 | Yes |
| Kotlin, kotlinx | 2.5.0 / 1.13.0 | Apache-2.0 | Yes |
| Hilt / Dagger | 2.61 | Apache-2.0 | Yes |
| Room | 2.8.5 | Apache-2.0 | Yes |
| Lottie Compose | 6.7.1 | Apache-2.0 | Yes |
| Coil | 3.7.0 | Apache-2.0 | Yes |
| Detekt | 1.23.8 | Apache-2.0 | Yes |
| JUnit 5 / MockK / Turbine / Truth | see catalog | EPL-2.0 / Apache-2.0 | Yes (test only) |

This table is maintained by hand until the OSS-licenses Gradle plugin lands in
the Settings module step. Any dependency with an incompatible license must be
rejected at review time, not after merge.
