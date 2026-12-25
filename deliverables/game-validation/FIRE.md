# Physical Fire tablet measurements

The test device reported model KFTRWI, Fire OS property 7.0, Android API 28, 2,863,440 kB total memory and a 1920 × 1200 landscape display at 240 dpi. USB debugging was already available. Measurements below use CI debug builds. Amazon App Tester was absent.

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
