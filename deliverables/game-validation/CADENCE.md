# Fire tablet drag cadence

Tested on an Amazon KFTRWI, API 28, 1920 × 1200 landscape. Android reports a 59.93 Hz display. This comparison uses local debug builds of com.puzzlevado.game.qa on one saved 8 × 8 lighthouse puzzle. The production package and player saves were left alone.

## Short drags

Each row covers 12 synthetic 1.65 second swipes, alternating direction. The first four input-bearing frames define pickup. Release includes the last input-bearing frame and rendered frames starting within 180 ms afterward. Each timing is the median of the worst frame in that phase per swipe, measured from intended vsync to Android frame completion. These timings are proxies for phase cost. They do not measure finger-to-screen latency.

| Version | Pickup | Release | Missed refreshes during movement | Presentation intervals |
|---|---:|---:|---:|---:|
| 68c5275 baseline | 18.14 ms | 38.40 ms | 10 | 1,070 |
| e9ed052 | 12.00 ms | 16.44 ms | 1 | 1,083 |

Release peak time fell by 57% at the median. The first swipe after updating the final APK still recorded a 54.75 ms pickup frame and a 36.77 ms release frame. The original control had already been running. Initial compilation, the Undo button state, thermal conditions and background activity were not controlled. Avoid inferring that a specific change caused the full difference.

[Short-swipe data](cadence-short.csv) includes each experiment. before is the starting build. room isolates Room updates. scope separates the counter and tray and caches accessibility labels. layer reuses the sprite and encoded save. timer isolates time text. counter draws both counters and reuses gesture membership. restart60 follows a process restart on acadab4. undo60 and undomore are the final two comparison sets with the Undo button in a fixed location.

## Sustained movement on e9ed052

**PASS** for near-refresh-rate movement on this test device. **FAIL** for eliminating every spike. In six 10-second samples, five recorded no skipped presentation and one recorded a single 33.2 ms gap. The observed rate ranged from 59.88 to 59.98 FPS with 3,587 measured presentation intervals. These were separate ten-second windows. The baseline measured 59.78 FPS with two skipped refreshes in each of two windows. Baseline duration is shorter and the absolute difference is small. Further tests should focus on first-interaction latency and real touch input.

[Long-swipe data](cadence-long.csv) uses sustainedbase for the starting APK, sustainedlayer for the reusable layer, sustainedtimer for the first clock experiment, sustainedfinal for interim commit acadab4 and sustainedundo for the final build e9ed052.

The optimized board retains a bounded moving layer. An ordinary unconnected move invalidates only the board and counter. Tray order stays stable while the piece moves to the top of the board. The app still commits each move to Room and keeps Undo available in the same location. The active screen no longer observes full session history during play. Both counters keep their measured width between digit-count changes and retain localized semantics. Screen reader behavior and oversized text across locales still require separate device testing.

## Functional checks

On the final build the test captured [pickup, movement and release](drag-sequence.jpg). Undo restored a pixel-identical 1265 × 1081 board crop. After a force-stop and resume, the serialized 118-move puzzle matched with the advancing clock excluded (SHA-256 d939dad3bde48b5a9e766465e56ea1e6fabc6c3f02468381e157861b744b84cc). The test used synthetic input on a disposable QA profile. Touch automation read the test session to select coordinates and did not edit the game database.

The comparison table uses only the two matched 12-swipe series. Additional final-build checks are in the same short-swipe CSV. After a process restart (undorestart), one of six swipes showed an 83.35 ms presentation gap. The six missed refreshes in that set are additional to the comparison above. There was no equivalent baseline restart series. With seven pieces remaining (nearend), all six swipes showed zero skipped presentations and the median release peak was 14.03 ms. The game completed at 194 moves and Room recorded zero unlocked pieces.

## Reproduction

Use a disposable tablet profile. Build with the same Gradle wrapper and JDK 17 as the Android checks. Install the QA APK and open a lighthouse puzzle. Confirm that an unlocked piece covers (570, 520), the app is in landscape, and the route is unobstructed. Keep the tablet connected and in the foreground.

~~~sh
./gradlew --offline -PfireQa assembleDebug testDebugUnitTest
adb -s SERIAL install -r app/build/outputs/apk/debug/app-debug.apk
python tools/fire_cadence.py SERIAL short.csv --pairs 6
python tools/fire_cadence.py SERIAL long.csv --sustained --pairs 3
~~~

The tool uses API 28 gfxinfo field positions and the specific QA SurfaceFlinger layer. The display intervals use the second timestamp column from SurfaceFlinger. A gap is counted as the nearest number of refresh periods minus one, floored at zero. Short-swipe rates include only presentations within the input window, so waiting for the first visible movement is excluded. The sustained test merges overlapping presentation histories and measures a ten-second window ending 250 ms before the last input frame of each 12-second swipe. Small variations around the nominal refresh rate are expected. ADB input and polling add their own overhead. Collect human touch traces on additional hardware and profile a release build before making a general frame-rate claim.
