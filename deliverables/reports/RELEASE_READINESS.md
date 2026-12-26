# Release readiness

**Private testing only.** Neither the app nor the entitlement has been submitted for public review. Test 1 and the public draft both use 0.1.3 (4). After replacement and reload the draft showed Puzzlevado-0.1.3-4.apk, code 4, 12 selected tablets and 1,090 characters of reviewer instructions. See the [privacy audit](PRIVACY_AND_FAMILY.md) for the four additional declarations.

## Historical Build 3 draft audit — 26 December 2026

* Amazon shows com.puzzlevado.game, version 0.1.2, minimum SDK 26, target SDK 36. All 12 selectable Fire tablets are selected. The other 28 tablet entries are disabled. No Fire TV or automotive devices are selected.
* Local APK SHA-256 is d387bac9581669d128bd2a964298ca69f82a6d3054c7165731baf62d257dac54. Android v2 and v3 signatures verified. The release build passed 24 unit tests, with 17 lint warnings and no lint errors. [Build checks](https://github.com/lanray07/Puzzlevado/actions/runs/51919078731) passed.
* Free game, Brain & Puzzle, Casual, all Amazon sales regions and all age bands including children. Content rating questionnaire complete. Privacy questionnaire saved for review. The [public policy](https://lanray07.github.io/Puzzlevado/) loaded. The console masks the support field in the audit view. The export box was already checked and was left unchanged.
* [Reviewer instructions](AMAZON_REVIEWER_NOTES.md) matched all 1,090 characters in an independently loaded release after autosave. Wait for the updated save indicator before navigating away after edits.
* The one-time entitlement puzzlevado_premium_lifetime matches the app SKU. UK and base price are both GBP 4.99. All 12 purchase title and description pairs were compared after reload. The item was submitted to Test only and showed TEST, Approved and GBP 4.99. The US item has 512 and 114 pixel icons. No localized purchase icons were added.
* The isolated Fire App Tester build exercised cancellation, retry, purchase, automatic restoration and refund detection on resume. Tablet settings were restored. The signed production build was verified separately. See Test 1 below for the Amazon-delivered build. Live refund timing remains unverified.

## Live App Testing — Test 1, 26 December 2026

### Build 4 results

Amazon activated 0.1.3 (4) in the existing private test for the same tester group. The [source checks](https://github.com/lanray07/Puzzlevado/actions/runs/51927298551) passed for 5597914. The signed APK SHA-256 is 7f5e17b86bccdeeb08240566b99b48b85b2d99da42ba4f0a53afb12390447c21. All 24 release unit tests passed. Lint reported 0 errors and 17 warnings.

* KFTRWI updated in place via Amazon Appstore (com.amazon.venezia), with sandbox mode off. First checkout opened directly after the update and again after process restart. Cancellation left Premium locked and showed the incomplete purchase message. The Build 3 stall did not recur.
* Amazon confirmed the £4.99 lifetime [test purchase](https://developer.amazon.com/docs/app-testing/live-app-testing-faq). Premium unlocked and persisted after force-stop and relaunch. Two manual restores returned “Saved”. This requires an active matching entitlement from purchase history. App data was retained throughout.
* The Amazon SDK also logged a receipt parsing error during both successful restores. The affected receipt is unknown. Keep validation intact and recheck on a clean profile before release. Live refunds and recovery after erasing local data remain unverified.
* Before public review, resolve the receipt issue and obtain authorization. Keep [test-only items](https://developer.amazon.com/docs/in-app-purchasing/iap-lat) separate from live promotion.

### Receipt investigation

On KFTRWI, two isolated manual restores each logged one parse failure. A single purchase history call reached Amazon SDK 3.0.9. Its production history parser catches an individual entry error, logs it and continues to the next entry before the app receives the response. A separate active receipt can still produce a successful restore. The SDK does not expose the rejected entry in the public callback. The message alone does not identify its SKU or prove that a cancellation caused it.

Amazon confirmed a Test 1 entitlement reset for the single tester. The first post-reset restores still returned an active entitlement and the parser error. A cold launch and Appstore library refresh also retained Premium. After restarting the tablet, Premium was locked. A manual restore correctly left it locked. Amazon confirmed the fresh £4.99 test purchase. Premium unlocked, persisted after process restart and manual restores returned “Saved” both before and after that restart. Each of those three manual checks showed exactly one history response, one parse error and zero reported verification failures. Reset propagation was observed after restart, but the cause of the delay is unknown.

The SDK error is unresolved. Do not bypass validation, suppress the message or switch manual restores to incremental updates. A [redacted support report](AMAZON_RECEIPT_REPORT.md) is ready for the developer to send. No support case has been filed.

To repeat, connect the Fire tablet, select the intended ADB device, open Premium in the Amazon build and wait for startup requests to finish. Run `python tools/fire_restore.py` and tap Restore purchases once within 15 seconds. Exit 1 flags an SDK parse or verification failure. Exit 2 means history was missing, repeated or interrupted. Exit 0 only confirms a single history response without those errors. Check the resulting ownership state and message separately. The observer never stores raw logs or modifies billing settings.

### Historical Build 3 results

Amazon received the private Fire OS test for build 3 using the existing release APK. Only a group with one verified tester was selected. Avoid adding other testers to that group. Its membership is shared with another app.

A direct installation of the production-signed APK on KFTRWI launched and completed a four-piece puzzle in five moves. The sideload showed unavailable billing and logged AUTH_TOKEN_VERIFICATION_FAILURE. Its embedded public key matched a fresh console download byte for byte. The sideload was removed to allow delivery through Amazon. No real order was placed.

On 26 December, the Fire tablet received the Test 1 invitation. The Test 1 badge, installer com.amazon.venezia, version 0.1.2 (3) and blank sandbox property were verified. The SKU loaded at £4.99. Cancelling checkout left Premium locked and displayed the incomplete purchase message. Retry reopened checkout. A manual restore with no purchase completed and left the app locked. Checkout showed a one-click Verify and Pay screen without a zero-charge confirmation. No payment was confirmed. Premium unlock, persistence and restore with a purchased entitlement were first verified on Build 4.

### Build 3 checkout stall and Build 4 lifecycle change

The first checkout stayed on Loading on two fresh process launches, including the initial launch after installing from Amazon. Switching to Home and returning opened the waiting checkout. Later attempts in that process worked. Build 4 registers the listener in onCreate before the first start, keeping account, product and receipt refresh in onResume per [Amazon's lifecycle guidance](https://developer.amazon.com/docs/in-app-purchasing/iap-implement-iap.html).

## Evidence and next checks

See [build evidence](BUILD.md), the [40-case test matrix](../game-validation/TEST_MATRIX.md), [privacy review](PRIVACY_AND_FAMILY.md) and [market and voice report](MARKET_AND_VOICE.md).

* **PASS** for 20 JVM tests on d83cadd and two earlier instrumentation tests on Android 16 on fb19886. The device test run completed in 152.184 seconds. It exercised sampled JPEG decode, a rotated crop, source preservation, Room persistence, a local backup round trip and rejection of an invalid backup. The second test navigated all four game screens and exercised pause, resume, hints and locale changes.
* **FAIL** for smooth rendering in the observed software-emulated session. For the separate physical device measurements see [Fire results](../game-validation/FIRE.md).

* **PASS** for independent Kotlin engine checks. Twenty JUnit cases exercise geometry, group snapping, rotation, incorrect placement, duplicate input after completion, deterministic state, memory pairs, undo, sliding and reveal restoration. The tests include 228 size and seed combinations through 20 × 20 geometry and 500 sliding boards from 2 × 2 through 6 × 6. The UI deliberately caps jigsaws at 8 × 8. JVM checks cannot establish a device limit.
* **PASS** for asset inventory and image decoding. 220 images with unique file hashes. Twenty painted panels and 200 seeded illustrations across alpine, orbital, flower, village and reef themes. Repeating styles are intentional. No claim of 220 hand-painted works. Commercial art and audio rights review remains **NOT TESTED**.
* **NOT TESTED** for native-speaker acceptance, screen reader navigation, Fire accessibility, long play sessions, memory pressure, small phone layouts, battery consumption and crash-free operation. Confirm card labels, colour contrast, switch access and touch targets on hardware.
* **PASS** for 4 and 64-piece completion and a 24-move save after force-stop on KFTRWI. See the [latest 64-piece drag measurements](../game-validation/RESTARTS.md) for non-debuggable release performance after APK installation and process restart. **NOT TESTED** for the full Fire matrix. KFTRWI was used for targeted gameplay checks. Test Fire 7, HD 8 and HD 10 hardware by OS, RAM and display. Minimum Android API 26 excludes older OS versions. Measure cold start, peak RAM, frame latency during group dragging, offline operation and restore after process death. The 64-piece drag test alone cannot qualify a device.
* **Remaining billing risks.** The app relies on SDK receipts and a local entitlement cache. There is no independent server-side receipt verification. Exercise pending and failed requests, repeated callbacks, account switching and offline ownership before wider rollout.
* **Owner review.** Verify distribution rights, commercial artwork and audio rights, child-directed disclosures and the existing export certification before submission. This audit does not establish legal compliance.

## Remaining product work

The current release candidate uses square crops and square play grids. Rectangular grids, a separate contrast editor, advanced progression, extra board themes, additional sound controls, comprehensive accessibility navigation, encrypted portable backups and full corruption recovery remain open. Local profiles are labels on one shared device. Backups contain images and games, not unused profiles, system settings or purchase receipts. Album matching supports two or eight selected photos. Reminder timing is approximate. The on-device helper selects less-played modes and pictures and uses exact localised command labels. It is not a conversational model.

## Distribution checklist

See [Amazon listing coverage](AMAZON_DRAFTS.md). Recheck the draft if the binary, data flows or country settings change. Obtain explicit approval before submitting either item.

References are [Amazon tablet listing guidance](https://developer.amazon.com/docs/app-submission/add-store-listing-information.html), [international distribution](https://developer.amazon.com/docs/app-submission/distribute-your-app-internationally.html), and [App Tester](https://developer.amazon.com/docs/in-app-purchasing/iap-install-and-configure-app-tester).
