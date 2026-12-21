# Android build evidence

The delivered APKs come from [GitHub Actions run 50865282625](https://github.com/lanray07/Puzzlevado/actions/runs/50865282625) at [fb19886](https://github.com/lanray07/Puzzlevado/commit/fb19886536e1610ab7e54c9642681fe6dc97d413). The Linux runner used JDK 17 and the committed Gradle wrapper. Build command follows.

```sh
bash gradlew testDebugUnitTest assembleDebug assembleDebugAndroidTest assembleRelease
```

**PASS** for CI build and unit suite. The working directory also completed the four tasks with Gradle 8.13 in offline mode after clearing a stale incremental resource index. The initial development runs include an overlapping KSP output conflict, Kotlin compilation failures and an incremental resource error. Local logs are in deliverables/android/build-logs. The successful local rerun is recheck.log. The packaged artifacts use the clean CI checkout so their contents can be tied to a commit. The Amazon SDK reported D8 stack map warnings during packaging. Confirm SDK compatibility on Fire hardware.

| Variant | Local bundle path | SHA-256 |
|---|---|---|
| Debug | android/debug/app-debug.apk | 9c6bcdded6331145e339e9a3fa7e8869f8812882df6c3f633143c7b216eb1e37 |
| Release | android/release/app-release-unsigned.apk | 8476b74680cc24e1e0b9b8b9524d1f267b22486c2a47fc8d2c016fadcecf584a |

**PASS** for ZIP integrity, alignment, manifest inspection and all 220 gallery entries against the source register for both files. Debug signature verified using APK Signature Scheme v2. **BLOCKED** for production signing. The release artifact cannot be installed as supplied. Debug builds from different CI jobs may use different development keys. Use a disposable Android emulator to avoid losing local saves.

**PASS** for two instrumented tests on the API 36 emulator. The final run took 152.184 seconds. See tablet-review.log and review-artifacts.log locally. Earlier development logs include a photo decoding failure caused by an uninitialised sample factor. The final test verifies the correction.

**PASS** for 198 app-only captures, nine screens per configuration at 1280 × 800. Each locale includes the requested eight views plus Mystery Reveal. Companion headlines are in the store metadata and audit.csv. The UK English home and album views were recaptured after asynchronous image loading. Automated checks verify dimensions and readable image data. Regional variants sometimes have identical wording. Independent proofreading, device suitability and final listing approvals are **NOT TESTED**.

The local bundle includes build evidence and Android tablet screenshots. Those binaries and generated screenshots are excluded from Git. Use tools/package.ps1 with the extracted CI outputs/apk folder or a local build to recreate the APK bundle. The profile name in QA is a test label. No real family photographs were used.
