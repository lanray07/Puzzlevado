# Fire release restart timing

Tested on Amazon KFTRWI, Fire OS 7, API 28, 1920 × 1200 landscape, 59.93 Hz. The release build type was installed side by side under com.puzzlevado.game.releaseqa. The test-only Gradle property changes the ID, label and signing key. Android reported no DEBUGGABLE flag. The locally signed APK passed v2 signature and alignment checks. Its SHA-256 matched the installed package. This build is for testing only. The standard release remains unsigned.

## Short swipes

Five force-stops per series. Each launch resumed the same 8 × 8 lighthouse game, followed by two opposing 1.65-second swipes. Each timing below is the median across five repetitions of the slowest app frame in that phase. For measurement definitions and limitations see [cadence methodology](CADENCE.md). These are process restarts, not tablet reboots. The test starts after the home screen and resumed board have each had a second to settle.

| Release series | First pickup | First release | Return pickup | Return release | Largest presentation gap |
|---|---:|---:|---:|---:|---:|
| Existing renderer, e9ed052 with release QA packaging | 26.97 ms | 22.78 ms | 14.27 ms | 20.45 ms | 66.67 ms |
| Direct tile positioning and stable sprite size | 25.41 ms | 21.65 ms | 15.33 ms | 12.60 ms | 33.33 ms |
| Repeat on that intermediate APK | 18.62 ms | 23.43 ms | 13.63 ms | 14.32 ms | 33.52 ms |
| Intermediate 96a3c0f | 14.49 ms | 21.61 ms | 10.76 ms | 13.66 ms | 33.35 ms |
| Tray update fix, 3f0d8c4 | 19.48 ms | 23.97 ms | 10.94 ms | 11.63 ms | 17.02 ms |

[Short swipe data](release-restarts.csv) lists releasebaseline, direct, directrepeat, lean and finalrelease in table order. The repeat occurred after an update failed for lack of storage. The intermediate binary was still installed. Android retained the test save during a package-only removal and reinstall. The final package was verified independently before testing resumed.

**FAIL** for removing all spikes. The final ten short swipes had zero missed refreshes during active movement. First pickup reached 22.98 ms and first release reached 28.72 ms. The first release median was 1.19 ms higher than the baseline. Layout and drawing together took 24.15 ms on the slowest drop. The display cadence metric excludes delay before the first presentation and after the last input-bearing frame. One nominal refresh period is 16.69 ms. Device workload, caches and compilation state vary. The small sequential samples cannot isolate every effect.

## Sustained movement

[Six 12-second swipes](release-motion.csv) after three more process restarts on 3f0d8c4 yielded 59.88 to 59.98 FPS in ten-second sampling windows. Across 3589 measured presentation intervals, the tablet missed 2 refreshes. The longest gap was 33.29 ms. SurfaceFlinger measures presentation cadence. App timings above cover work from intended vsync to frame completion. Neither measures finger-to-screen latency.

[Earlier sustained samples](release-motion-interim.csv) and [joined pair samples](release-pair-interim.csv) used 96a3c0f. Testing a pair exposed a stale tray after locking or undoing a group. The final build refreshes tray membership when the lock count changes. On the tablet, locking two adjacent sky pieces removed their thumbnails. Undo restored the pair to the board. The tray kept the lighthouse in view and scrolling back to the start revealed both restored thumbnails.

## Reproduce

Use an isolated QA profile. The restart option stops only the selected QA package and taps the English Continue row. Start on the saved puzzle with a loose piece at (570, 520) and confirm the tablet is in landscape. Use JDK 17 and the Android SDK. Remove --offline if dependencies are not cached.

~~~sh
./gradlew --offline -PfireReleaseQa assembleRelease testReleaseUnitTest
adb -s SERIAL install -r app/build/outputs/apk/release/app-release.apk
adb -s SERIAL shell am start -n com.puzzlevado.game.releaseqa/com.puzzlevado.game.MainActivity
# Open the game, select the puzzle and wait for the first save.
python tools/fire_cadence.py SERIAL short.csv --release-qa --restarts 5 --pairs 1
python tools/fire_cadence.py SERIAL long.csv --release-qa --sustained --restarts 3 --pairs 1
~~~
