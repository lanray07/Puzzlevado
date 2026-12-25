# Android build evidence

The standard debug and unsigned release APKs come from [GitHub Actions run 51851028421](https://github.com/lanray07/Puzzlevado/actions/runs/51851028421) at [d83cadd](https://github.com/lanray07/Puzzlevado/commit/d83cadd21f0b946ef3ccc643b3f6d73519f33050). The Linux runner used JDK 17 and the committed Gradle wrapper. Build command follows.

```sh
bash gradlew testDebugUnitTest assembleDebug assembleDebugAndroidTest assembleRelease
```

**PASS** for CI build and 20 JVM tests. On an earlier revision the working directory completed the four tasks with Gradle 8.13 in offline mode after clearing a stale incremental resource index. The initial development runs include an overlapping KSP output conflict, Kotlin compilation failures and an incremental resource error. Local logs are in deliverables/android/build-logs. The successful local rerun is recheck.log. The packaged artifacts use the clean CI checkout so their contents can be tied to a commit. The Amazon SDK reported D8 stack map warnings during packaging. Confirm SDK compatibility on Fire hardware.

| Variant | Local bundle path | SHA-256 |
|---|---|---|
| Debug | android/debug/app-debug.apk | dffeac3709a7a35cbc16f460e122dca66df7d450235a4b32a6492959e5f835c0 |
| Release | android/release/app-release-unsigned.apk | 31d32408c97300f25cf2c7c423ae0ce0d54d3dcfe8961b187b213bbcda788486 |

The separate local test APK at android/fire-qa/puzzlevado-qa.apk was built offline with -PfireQa on e9ed052. Its package ID is com.puzzlevado.game.qa and its SHA-256 is 53d33e9d2d809e66904c4e4c45ba158f2d6cb0d8266d38c0f18f1ccdf747801b. That debug binary was used for the earlier cadence checks.

The [release installation checks](../game-validation/RESTARTS.md) use the locally built android/fire-release-qa/puzzlevado-release-qa.apk from d83cadd. Its SHA-256 is b43df3a8518d132ada4b113e8ae8ba3e92393e5efade5716d46356fbd8080ac1.

**PASS** for ZIP integrity, alignment, manifest inspection and all 22 language files and 220 gallery entries against the source register for both files. Debug signature verified using APK Signature Scheme v2. **BLOCKED** for production signing. The release artifact cannot be installed as supplied. Debug builds from different CI jobs may use different development keys. Use a disposable Android emulator to avoid losing local saves.

**PASS** for two instrumented tests on the API 36 emulator on fb19886. The earlier run took 152.184 seconds. See tablet-review.log and review-artifacts.log locally. Earlier development logs include a photo decoding failure caused by an uninitialised sample factor. The earlier test verifies the correction.

See [Fire test results](../game-validation/FIRE.md) for the physical device checks. The instrumentation suite was not rerun on d83cadd.

**PASS** for 198 earlier app-only captures, nine screens per configuration at 1280 × 800. Each locale includes the requested eight views plus Mystery Reveal. Companion headlines are in the store metadata and audit.csv. The UK English home and album views were recaptured after asynchronous image loading. Automated checks verify dimensions and readable image data. Regional variants sometimes have identical wording. Independent proofreading, device suitability and final listing approvals are **NOT TESTED**.

The local bundle includes build evidence and Android tablet screenshots. Those binaries and generated screenshots are excluded from Git. Use tools/package.ps1 with the extracted CI outputs/apk folder or a local build to recreate the APK bundle. The profile name in QA is a test label. No real family photographs were used.
