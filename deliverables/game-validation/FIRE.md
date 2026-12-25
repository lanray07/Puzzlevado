# Physical Fire tablet measurements

The test device reported model KFTRWI, Fire OS property 7.0, Android API 28, 2,863,440 kB total memory and a 1920 × 1200 landscape display at 240 dpi. USB debugging was already available. Measurements below use CI debug builds. Amazon App Tester was absent.

See [presentation timing](CADENCE.md) for the subsequent pickup, release and sustained movement measurements.

## Follow-up on 68c5275

**PASS** for the 30% development threshold on the same KFTRWI. This is an automated debug-build test on one tablet. Consumer release performance and sustained 60 fps are **NOT TESTED**. An earlier version failed after restarting with 56 locked pieces. That led to a second cache for the locked artwork.

The installed e4144ce build served as the control. A separate local debug app ran the candidate so the original saves stayed in place. Build with JDK 17 and the project wrapper, then use a disposable profile and the same setup described below.

~~~sh
./gradlew -PfireQa assembleDebug testDebugUnitTest
adb -s SERIAL install -r app/build/outputs/apk/debug/app-debug.apk
adb -s SERIAL shell am start -n com.puzzlevado.game.qa/com.puzzlevado.game.MainActivity
# Open the 8 × 8 lighthouse board in landscape before continuing.
python tools/fire_drag.py SERIAL candidate --qa
~~~

The opt-in suffix applies only to debug. The QA package has independent storage and is unsuitable for validating Amazon billing. The [per-run data](fire-drag.csv) includes Android's janky-frame counts, frame percentiles in milliseconds and recent frame-phase medians in milliseconds. The first control set used summary counters only. Android counts high input latency separately from missed frame deadlines. Synthetic swipe timing cannot establish finger-to-display latency.

| Samples | Locked | Median janky frames | 95th percentile range |
|---|---:|---:|---:|
| control / reference, previous build | 0 | 58.74% / 44.91% | 26–32 ms |
| sprite / spritewarm, translated moving layer only | 0 | 72.27% / 44.91% | 38–53 ms |
| atlas / atlaswarm, added cut texture | 0 | 13.58% / 9.77% | 26–38 ms |
| tick / tickwarm, added independent timer | 0 | 9.65% / 7.12% | 20–44 ms |
| midway, independent timer | 32 | 10.69% | 20–21 ms |
| endgame, independent timer | 56 | 22.73% | 22–28 ms |
| locked / lockedwarm, discarded combined clip experiment | 56 | 16.60% / 25.19% | 23–40 ms |

| finalend, 03c6dc2 after reinstall | 56 | 54.58% | 36�44 ms |
| finalstart, 03c6dc2 replay | 0 | 7.14% | 15�23 ms |
| dual / dualwarm, 68c5275 | 0 | 10.98% / 7.84% | 20�53 ms |
| dualmid, 68c5275 | 33 | 5.75% | 17�20 ms |
| dualend, 68c5275 after force-stop and resume | 57 | 11.41% | 27�38 ms |

All 12 final runs stayed below 13% on this tablet. Before the restart, Android reported a single PSS sample of 132,709 kB. The game resumed with 105 moves. After 12 more drag gestures and seven placements the [completion screen](fire-optimized.jpg) showed 124 moves. The debug save had no unlocked pieces and its completion flag was set. The touch automation read the test save to choose placement coordinates. No saved positions were edited.

The previous build recorded a median of 51.83% across six opening runs. The final build recorded 9.80% across six opening runs, a reduction of 42.03 percentage points. The slowest final opening run reached 53 ms at the 95th percentile. Cold starts, CPU scheduling, temperature and differing initial shuffles can affect results. The tests used the same physical tablet, artwork, grid size, outline setting, display and swipe sequence. Each run contained four movements. The original control had already been warmed up.

QA updates retained the same game through the first series. For the first artwork cache, mean absolute RGB differences across the same board crop were 1.78, 1.87 and 1.89 on a 0–255 scale, mainly along piece edges. A mid-drag capture showed the selected piece travelling with the gesture. After the combined-clip experiment was removed, a QA package update to 03c6dc2 recorded 54.58% with 56 locked pieces. That game was completed in 198 moves. A new shuffle was used for the final series, including finalstart on 03c6dc2.

The final renderer builds separate textures for loose and locked pieces on a background dispatcher. Each 8 × 8 texture is 1,376 × 1,376 ARGB pixels, about 14.45 MiB for both before GPU copies. Zoomed boards and grids below 5 × 5 use vector paths. The moving layer covers only the bounds of the active group plus its tabs. Timer ticks update the clock separately. More testing is needed on lower-memory devices, zoomed boards, rotated pieces and large merged groups.

## Previous measurements

## Reproduction

Use an isolated test device. Open a new 8 × 8 lighthouse jigsaw with the outline enabled. Verify that an unlocked piece covers (570, 520) and that the screen is in landscape. Run the following from the repository root with Python and the Android SDK available.

~~~sh
python tools/fire_drag.py SERIAL runname --runs 3
~~~

Each run resets the app's Android frame statistics and injects four alternating 1.1 second swipes between (570, 520) and (710, 700). Confirm four additional moves per run. The script checks the foreground package, screen size and a minimum of 90 frames. It cannot identify the selected game or verify the piece position. The raw text files include frame totals and latency percentiles. A median of 30% or more janky frames across runs fails the development regression check. This deliberately loose threshold detects a recurrence of the baseline issue. Release quality also requires longer manual play, including group dragging, and profiling a signed release build.

| Debug commit and sample | Janky frames by run | Median | 95th percentile by run |
|---|---|---|---|
| fb19886 baseline | 77.78%, 82.59% | 80.19% | 24, 28 ms |
| 02a1ff8 draw phase updates | 86.47%, 71.75%, 45.15% | 71.75% | 42, 36, 32 ms |
| 8fb766b stationary layer | 95.40%, 68.44%, 30.22% | 68.44% | 53, 44, 40 ms |
| 8fb766b additional warm runs | 39.55%, 60.38%, 42.75% | 42.75% | 32, 36, 32 ms |
| e4144ce group bounds per gesture | 44.62%, 57.74%, 36.29% | 44.62% | 53, 44, 48 ms |
| e4144ce additional warm runs | 60.98%, 27.38%, 55.85% | 55.85% | 38, 34, 34 ms |

Two preliminary samples (before1 and before2) also showed high jank. The scripted baseline followed these first two runs. Shuffled starting positions vary between installs. The test uses Android shell input and includes startup effects, scheduling variation and the debug runtime. Comparisons are descriptive. The samples do not establish the individual contribution of each change.

Android reported 119,085 kB PSS on 02a1ff8 and 119,790 kB on 8fb766b after dragging. These are individual readings. Peak memory is **NOT TESTED**. The size of the drag test does not establish a maximum supported puzzle size.

## e4144ce device checks

* **FAIL** for sustained smoothness. Both sets exceeded the development threshold and the 95th percentile remained high. The post-drag PSS sample was 121,184 kB. Android am start -W reported ThisTime of 2,259 ms on first launch after installation and 2,058 ms after a force-stop. Profile frame deadlines on a release build with paced input and hardware tracing before drawing conclusions about GPU cost.
* **PASS** for resuming the 64-piece board after 24 moves. Force-stop, restart, choose Continue and wait for another periodic save. The timer advanced from 70 to 75 seconds. The SHA-256 of the pipe-separated state with the seconds field cleared matched before and after at `ada99a0a2636253666a67674212ab3f13a6c6859d43371fe3b07b1ffbd1c4768`. This covers every piece offset, rotation, group, draw order and move count. Interruption during a write remains **NOT TESTED**.
* **PASS** for completing the 2 × 2 board with four touch swipes and the 8 × 8 board via automated touch input. The 64-piece test read piece coordinates from the disposable debug save to choose taps and short swipes. No game data was edited. After 24 profiling moves and 64 placements, the [completion screen](fire64-complete.jpg) showed 88 moves. Room recorded zero unlocked pieces and a finished session. This tests input and completion logic. Human playability still needs review.
* **PASS** for English touch fallback. The device listed no Android recognition service. Voice commands showed an unavailable message without a microphone prompt. After dismissal, touch play continued. Recognition is **BLOCKED** here. Spoken output is **NOT TESTED**.
