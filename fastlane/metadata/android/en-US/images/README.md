# Images

`phoneScreenshots/1.png` … `6.png` are the six shipping screens, rendered from the real
composables by `:screenshots` (`./gradlew :screenshots:recordPaparazziDebug
-Ppaparazzi.test.record=true`) and copied here and into `docs/screenshots/`. They are 461 × 1000,
which is the Pixel 5 framebuffer Paparazzi draws into.

If a screen changes, re-record and copy the new files; do not hand-edit them.

Nothing in this folder ships inside the APK.
