# Release readiness

**BLOCKED** for public distribution. No release signing, console submission, marketplace commitments or paid services are authorised by the development workflow.

## Evidence and next checks

See [build evidence](BUILD.md), the [40-case test matrix](../game-validation/TEST_MATRIX.md), [privacy review](PRIVACY_AND_FAMILY.md) and [market and voice report](MARKET_AND_VOICE.md).

* **PASS** for 20 JVM tests on d83cadd and two earlier instrumentation tests on Android 16 on fb19886. The device test run completed in 152.184 seconds. It exercised sampled JPEG decode, a rotated crop, source preservation, Room persistence, a local backup round trip and rejection of an invalid backup. The second test navigated all four game screens and exercised pause, resume, hints and locale changes.
* **FAIL** for smooth rendering in the observed software-emulated session. For the separate physical device measurements see [Fire results](../game-validation/FIRE.md).

* **PASS** for independent Kotlin engine checks. Twenty JUnit cases exercise geometry, group snapping, rotation, incorrect placement, duplicate input after completion, deterministic state, memory pairs, undo, sliding and reveal restoration. The tests include 228 size and seed combinations through 20 × 20 geometry and 500 sliding boards from 2 × 2 through 6 × 6. The UI deliberately caps jigsaws at 8 × 8. JVM checks cannot establish a device limit.
* **PASS** for asset inventory and image decoding. 220 images with unique file hashes. Twenty painted panels and 200 seeded illustrations across alpine, orbital, flower, village and reef themes. Repeating styles are intentional. No claim of 220 hand-painted works. Commercial art and audio rights review remains **NOT TESTED**.
* **NOT TESTED** for native-speaker acceptance, screen reader navigation, Fire accessibility, long play sessions, memory pressure, small phone layouts, battery consumption and crash-free operation. Confirm card labels, colour contrast, switch access and touch targets on hardware.
* **PASS** for 4 and 64-piece completion and a 24-move save after force-stop on KFTRWI. See the [latest 64-piece drag measurements](../game-validation/RESTARTS.md) for non-debuggable release performance after APK installation and process restart. **NOT TESTED** for the full Fire matrix. KFTRWI was used for targeted gameplay checks. Test Fire 7, HD 8 and HD 10 hardware by OS, RAM and display. Minimum Android API 26 excludes older OS versions. Measure cold start, peak RAM, frame latency during group dragging, offline operation and restore after process death. The 64-piece drag test alone cannot qualify a device.
* **BLOCKED** for Amazon billing. Obtain an approved application identity, matching SDK public key material, registered entitlement, local price configuration, signing and Amazon App Tester on an isolated Fire device. Verify sandbox cancellation, pending and failed requests, repeated callbacks, account switching, offline ownership, refunds and restoration. Add server receipt verification before release. The existing local entitlement cache and SDK checks alone are insufficient for commercial validation.
* **BLOCKED** for distribution until the owner approves name clearance, target age and markets, legal disclosures, listing languages, artwork rights, store billing and signed binaries.

## Remaining product work

The current release candidate uses square crops and square play grids. Rectangular grids, a separate contrast editor, advanced progression, extra board themes, additional sound controls, comprehensive accessibility navigation, encrypted portable backups and full corruption recovery remain open. Local profiles are labels on one shared device. Backups contain images and games, not unused profiles, system settings or purchase receipts. Album matching supports two or eight selected photos. Reminder timing is approximate. The on-device helper selects less-played modes and pictures and uses exact localised command labels. It is not a conversational model.

## Distribution checklist

[Offline Amazon listing drafts](AMAZON_DRAFTS.md) include app-only exports from 198 earlier captures. Console entry and upload are outstanding.

1. Validate application ID, support details and content rating. Confirm supported Fire devices, countries and listing locales in the console. Confirm applicable SDK versions and privacy obligations.
2. Run tests on isolated emulators and physical devices. Review each locale and capture the real app after fixes. Keep headlines in companion copy. Amazon requests app-only screens and allows 3–10 images per tablet listing.
3. Test Amazon App Tester and Live App Testing with the registered SKU. No price is hardcoded. The proposed £4.99 is a hypothesis.
4. Run the Gradle verification tasks, resolve lint findings and use Android Studio or approved secure signing infrastructure. Verify signature, certificate, version code and update compatibility. Do not upload the unsigned APK.
5. Get explicit approval for submission. Monitor support reports and opt-in diagnostics after launch. No tracking service is active.

References are [Amazon tablet listing guidance](https://developer.amazon.com/docs/app-submission/add-store-listing-information.html), [international distribution](https://developer.amazon.com/docs/app-submission/distribute-your-app-internationally.html), and [App Tester](https://developer.amazon.com/docs/in-app-purchasing/iap-install-and-configure-app-tester).
