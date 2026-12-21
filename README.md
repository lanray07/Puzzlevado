# Puzzlevado

Native offline photo puzzles for Android tablets and phones. The first distribution target is the Amazon Appstore on Fire tablets. This is a development build. Store submission and device certification are blocked.

![Puzzlevado family artwork](deliverables/brand-assets/promotional.png)

## Run locally

Install JDK 17, Android SDK 36, platform tools and Android build tools 35. Use Android Studio or set ANDROID_HOME. No API key is needed. On Windows run the following from this directory.

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug assembleDebugAndroidTest assembleRelease
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

On macOS or Linux use `bash gradlew` with the same tasks. Run one Gradle invocation at a time because KSP generates shared Room files. Release output is unsigned. Never commit signing keys or Amazon account credentials.

## Play

Choose a game on Home, or use Create to import a picture. Select an image through the system picker or capture a new one on compatible devices. Drag to frame it, pinch to zoom and adjust brightness. Save a square copy in an album. The original stays untouched. Choose a saved picture for any game. Select two or eight pictures in Family albums to make a matching board.

* Drag jigsaw pieces into place or choose a tray piece and tap the board. Matching neighbours move together. With rotation enabled, select a piece and tap it again to turn. Pinch to zoom and use two fingers to pan.
* Flip cards in pairs. The numbers distinguish visually similar crops.
* Move a tile beside the gap. The hint follows a legal route to the solution and does not promise the shortest path.
* In Mystery, find the numbers in sequence to uncover a picture.

Use More for saved games, profiles, accessibility, audio, language, child mode, local backups and voice. Speech is optional and depends on installed Android services. Voice input can involve the device speech provider's network. No microphone permission is needed for touch play.

## Structure

| File under app/src/main/java/com/puzzlevado/game | Responsibility |
|---|---|
| Engine.kt | Seeded rules, group offsets, complementary edge signs, legal moves and versioned snapshots |
| Board.kt | Native Android Canvas clipping, hit regions, gestures and highlights |
| Play.kt | Photo editor, gameplay controls, undo, countdown-free timer and pause |
| Storage.kt | AndroidViewModel, Room transactions, DataStore, sampled decode and backup streams |
| Services.kt | Locale catalogues, speech, reminders, audio and Amazon IAP |
| MainActivity.kt | Adaptive Compose navigation, creation, collections and local player flows |

## Verification and content

The JUnit suite is in app/src/test. Run instrumented tests only on a disposable emulator. They create synthetic profiles and album data. The Windows capture helper expects an isolated AVD named Puzzlevado. `tools/tablet.ps1 -Serial emulator-5580 -Locales en-GB` adjusts the virtual display, installs both APKs and pulls screenshots. The tests do not need personal photos.

The runtime bundles 220 WebP images, a vector icon and three synthesized sounds. See the asset registers in deliverables. The twenty original panels in the two gallery masters were generated for this project. The remaining illustrations use independent geometric compositions. Regeneration uses Python 3.10+, Pillow and NumPy in tools/art.py. The store export script uses PyMuPDF and the Windows Georgia font. Review licensing before commercial distribution.

For localisation, run tools/translate.py with a local CTranslate2 M2M100 model directory containing sentencepiece.bpe.model. The model is external and is unnecessary for building. Existing translations are cached. Apply tools/glossary.py with OpenCC, tools/camera.py, tools/terms.py, tools/review.py and tools/listings.py in that order. Review regional wording and speech prompts with native speakers. No personal photos or album names enter translation.

## Build and QA evidence

[Android verification](https://github.com/lanray07/Puzzlevado/actions/runs/50865282625) produced the development APKs. Open [build details](deliverables/reports/BUILD.md) and [the gameplay test matrix](deliverables/game-validation/TEST_MATRIX.md) for scope and limitations. Run tools/verify.py with Pillow to check the gallery, resources and paired APKs. Use tools/check_capture.py with NumPy and Pillow after pulling a full 1280 × 800 screenshot run.

## Commercial and release boundaries

Free play includes 44 pictures, all four modes and up to three stored photo sources. The optional one-time entitlement is `puzzlevado_premium_lifetime`. Display the Amazon price returned by the SDK. No purchase success is simulated. The SDK integration needs account setup, verification and testing before use in production. No advertising, external analytics or remote AI service is configured. Recommendations are local rules using completion history. See [release notes](deliverables/reports/RELEASE_READINESS.md).
