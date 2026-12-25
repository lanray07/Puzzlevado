# Android build evidence

The delivered APKs come from [GitHub Actions run 51827538490](https://github.com/lanray07/Puzzlevado/actions/runs/51827538490) at [e4144ce](https://github.com/lanray07/Puzzlevado/commit/e4144ce317f0fc76ef84e685bd891112d85d9e94). The Linux runner used JDK 17 and the committed Gradle wrapper. Build command follows.

```sh
bash gradlew testDebugUnitTest assembleDebug assembleDebugAndroidTest assembleRelease
```

**PASS** for CI build and 11 JVM tests. On an earlier revision the working directory completed the four tasks with Gradle 8.13 in offline mode after clearing a stale incremental resource index. The initial development runs include an overlapping KSP output conflict, Kotlin compilation failures and an incremental resource error. Local logs are in deliverables/android/build-logs. The successful local rerun is recheck.log. The packaged artifacts use the clean CI checkout so their contents can be tied to a commit. The Amazon SDK reported D8 stack map warnings during packaging. Confirm SDK compatibility on Fire hardware.

| Variant | Local bundle path | SHA-256 |
|---|---|---|
| Debug | android/debug/app-debug.apk | 89a905de5b251bc54c43e6861b291d9f128c918a5f0cecfbd6bb806de856cc86 |
| Release | android/release/app-release-unsigned.apk | ada0d0d36a762ed0c990c000f729dce96db7648f563288c36edeae4837f30760 |

**PASS** for ZIP integrity, alignment, manifest inspection and all 22 language files and 220 gallery entries against the source register for both files. Debug signature verified using APK Signature Scheme v2. **BLOCKED** for production signing. The release artifact cannot be installed as supplied. Debug builds from different CI jobs may use different development keys. Use a disposable Android emulator to avoid losing local saves.

**PASS** for two instrumented tests on the API 36 emulator on fb19886. The earlier run took 152.184 seconds. See tablet-review.log and review-artifacts.log locally. Earlier development logs include a photo decoding failure caused by an uninitialised sample factor. The earlier test verifies the correction.

See [Fire test results](../game-validation/FIRE.md) for the physical device checks. The instrumentation suite was not rerun on e4144ce.

**PASS** for 198 earlier app-only captures, nine screens per configuration at 1280 × 800. Each locale includes the requested eight views plus Mystery Reveal. Companion headlines are in the store metadata and audit.csv. The UK English home and album views were recaptured after asynchronous image loading. Automated checks verify dimensions and readable image data. Regional variants sometimes have identical wording. Independent proofreading, device suitability and final listing approvals are **NOT TESTED**.

The local bundle includes build evidence and Android tablet screenshots. Those binaries and generated screenshots are excluded from Git. Use tools/package.ps1 with the extracted CI outputs/apk folder or a local build to recreate the APK bundle. The profile name in QA is a test label. No real family photographs were used.
