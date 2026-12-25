# Android build evidence

The standard debug and unsigned release APKs come from [GitHub Actions run 51832788869](https://github.com/lanray07/Puzzlevado/actions/runs/51832788869) at [68c5275](https://github.com/lanray07/Puzzlevado/commit/68c5275d206c288318591cffc0a987042fedb07e). The Linux runner used JDK 17 and the committed Gradle wrapper. Build command follows.

```sh
bash gradlew testDebugUnitTest assembleDebug assembleDebugAndroidTest assembleRelease
```

**PASS** for CI build and 12 JVM tests. On an earlier revision the working directory completed the four tasks with Gradle 8.13 in offline mode after clearing a stale incremental resource index. The initial development runs include an overlapping KSP output conflict, Kotlin compilation failures and an incremental resource error. Local logs are in deliverables/android/build-logs. The successful local rerun is recheck.log. The packaged artifacts use the clean CI checkout so their contents can be tied to a commit. The Amazon SDK reported D8 stack map warnings during packaging. Confirm SDK compatibility on Fire hardware.

| Variant | Local bundle path | SHA-256 |
|---|---|---|
| Debug | android/debug/app-debug.apk | c27d9b78156a53182314afebe5e20b002c1cb155d8d2858a8c89615731e216dc |
| Release | android/release/app-release-unsigned.apk | 7725ea88aa57ba609ca980dd92fd4e79902e93417706b7af1f7c7c429030b824 |

The separate local test APK at android/fire-qa/puzzlevado-qa.apk was built offline with -PfireQa on 68c5275. Its package ID is com.puzzlevado.game.qa and its SHA-256 is 28e161e9d9f59060646fc05aeeefc3ff1c32d790d021817b924f03f94b4435d2. This is the binary used for the final Fire checks.

**PASS** for ZIP integrity, alignment, manifest inspection and all 22 language files and 220 gallery entries against the source register for both files. Debug signature verified using APK Signature Scheme v2. **BLOCKED** for production signing. The release artifact cannot be installed as supplied. Debug builds from different CI jobs may use different development keys. Use a disposable Android emulator to avoid losing local saves.

**PASS** for two instrumented tests on the API 36 emulator on fb19886. The earlier run took 152.184 seconds. See tablet-review.log and review-artifacts.log locally. Earlier development logs include a photo decoding failure caused by an uninitialised sample factor. The earlier test verifies the correction.

See [Fire test results](../game-validation/FIRE.md) for the physical device checks. The instrumentation suite was not rerun on 68c5275.

**PASS** for 198 earlier app-only captures, nine screens per configuration at 1280 × 800. Each locale includes the requested eight views plus Mystery Reveal. Companion headlines are in the store metadata and audit.csv. The UK English home and album views were recaptured after asynchronous image loading. Automated checks verify dimensions and readable image data. Regional variants sometimes have identical wording. Independent proofreading, device suitability and final listing approvals are **NOT TESTED**.

The local bundle includes build evidence and Android tablet screenshots. Those binaries and generated screenshots are excluded from Git. Use tools/package.ps1 with the extracted CI outputs/apk folder or a local build to recreate the APK bundle. The profile name in QA is a test label. No real family photographs were used.
