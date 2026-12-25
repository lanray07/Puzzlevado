# Fire release restart timing

Tested on Amazon KFTRWI, Fire OS 7, API 28, 1920 × 1200 landscape, 59.93 Hz. The release build type was installed side by side under com.puzzlevado.game.releaseqa. The test-only Gradle property changes the ID, label and signing key. Android reported no DEBUGGABLE flag. The locally signed APK passed v2 signature and alignment checks. Its SHA-256 matched the installed package. This build is for testing only. The standard release remains unsigned.

## Switching pieces after installation on d83cadd

[Short samples](alternating-short.csv) alternate the first pickup between a loose piece and a joined pair on six successive APK reinstalls per build. Each reinstall keeps the saved 64-piece board. Move the sky pair last before the series. Each first swipe starts on a different piece from the one last moved. Return swipes restore the approximate starting locations. Android input sampling causes some drift. The earlier 32.94 ms observation was one trial. The baseline below uses six new trials.

| Version | Median pickup (ms) | Worst pickup (ms) | Pickups within 16.69 ms | Median pickup draw (ms) | Median drop (ms) | Worst drop (ms) | Missed refreshes during 12 swipes |
|---|---:|---:|---:|---:|---:|---:|---:|
| 4aa4fb1 | 18.80 | 26.22 | 0/6 | 6.64 | 14.84 | 21.39 | 0 |
| Shared layer dimensions | 15.91 | 28.00 | 3/6 | 2.97 | 14.56 | 22.44 | 0 |
| d83cadd | 17.05 | 22.46 | 3/6 | 3.29 | 12.43 | 22.64 | 0 |

The intermediate build reused layer dimensions across compact groups and read atlas and selection state once per display list. The final build also separates size changes from position changes and calculates the group and its bounds on pointer down. Preparing a drag leaves the stacking order unchanged. A tap on the Fire tablet selected the piece without increasing the move count. Multi-touch was not retested. On the final short series, installation ran out of space after trial three. Testing resumed at trial four with the same verified APK and saved board. The slowest first drop had 11.88 ms of delay before input processing. These sequential tests cannot isolate system load or guarantee a frame deadline.

[Six sustained swipes](alternating-motion.csv) across three further reinstalls each measured 59.98 FPS in ten-second windows. There were no missed refreshes across 3,588 intervals. The maximum gap was 18.64 ms. This measures active presentation cadence separately from the first four input frames and the drop. The first pickup still sometimes exceeds the budget.

~~~sh
python tools/fire_cadence.py SERIAL alternating.csv --release-qa --alternate --restarts 6 --pairs 1 --reinstall app/build/outputs/apk/release/app-release.apk
python tools/fire_cadence.py SERIAL sustained.csv --release-qa --alternate --restarts 3 --pairs 1 --sustained --reinstall app/build/outputs/apk/release/app-release.apk
~~~

## Immediately after installation on 4aa4fb1

[Short-drag samples](install-short.csv) cover five APK reinstalls per build with the same saved 64-piece lighthouse board. Each install preserved app data and was verified by SHA-256. Each launch resumed the game and moved the topmost sky pair out and back. The first swipe is the first board gesture after installation. Pickup and release are the slowest app frames in the respective phases, in milliseconds. The budget is 16.69 ms. Missed display refreshes are measured during active motion across both swipes per install. See [methodology](CADENCE.md).

| Build | Median pickup | Worst pickup | In budget | Median drop | Worst drop | In budget | Missed refreshes |
|---|---:|---:|---:|---:|---:|---:|---:|
| ab8a67a baseline | 44.54 | 46.61 | 0/5 | 14.57 | 30.01 | 3/5 | 1 |
| Restored sprite and direct drawing | 14.02 | 16.52 | 5/5 | 14.59 | 19.42 | 3/5 | 4 |
| Final build | 13.12 | 13.41 | 5/5 | 12.79 | 13.41 | 5/5 | 0 |

The board prepares the topmost movable group if doing so preserves the saved drawing order. Up to four pieces can draw directly from the atlas. The final build also avoids reordering an already raised group, scans adjacent cells without building neighbour lists, and changes the Undo control's opacity without an extra buffer.

The short series in CSV order are installBase, install1 and install2. Two additional trials (installOther and installOther2) used a different starting piece at (315, 520) and dragged it to (390, 595) and back. On the final build that first pickup reached 32.94 ms and the drop reached 16.9 ms. One trial per build cannot establish a typical time. Lifting another piece can still require measuring the sprite and redrawing the stationary layer.

[Six sustained swipes](install-long.csv) across three more APK reinstalls yielded 59.88 to 59.98 FPS over ten-second sampling windows. Across 3,588 presentation intervals the display missed one refresh. Maximum gap was 33.31 ms. These windows exclude pickup and drop. Small sequential trials on one device cannot establish a guaranteed frame rate.

### Clean install

A separate [first-ever gesture](install-clean.csv) used the same release code and QA signing with only the application ID suffix overridden to .freshqa in a local Gradle init script. The package was absent before installation and the installed hash matched 6378e601318e76a39938f49b8b572a2e8f67843dab70f565c3de13c40bf20ec7. After onboarding, the test selected an 8 by 8 lighthouse puzzle with rotation off, waited one second after Play, and dragged from (570, 520) to (710, 700). Pickup reached 15.92 ms, movement 14.23 ms and release 12.91 ms. There were no skipped refreshes. The board showed one move. Undo restored the piece and disabled itself. This is a single trial on a randomly shuffled board. The temporary package was removed after the test.

### Repeat the saved-game trials

To repeat, prepare the joined pair as described below and move it last. Append the following option to each benchmark command to reinstall the test build before each pair. The tool requires Android build-tools 35.0.0 and checks the package name before installing.

~~~sh
--reinstall app/build/outputs/apk/release/app-release.apk
~~~

## First drop on ab8a67a

The [follow-up runs](first-drop.csv) use the same lighthouse puzzle with two unlocked sky pieces joined at the starting point. Use the new 3f0d8c4 baseline for this comparison. Each row covers five process restarts followed by one outward and one return swipe each. First-swipe times are in milliseconds. Layout and draw columns show medians for those stages of the slowest release frame in each run. The budget is 16.69 ms.

| Build | Median pickup | Median first drop | Worst first drop | Layout | Draw | Drops within budget |
|---|---:|---:|---:|---:|---:|---:|
| 3f0d8c4 | 24.86 | 28.45 | 42.77 | 9.62 | 11.12 | 0/5 |
| Stable Undo control | 22.47 | 15.90 | 28.81 | 4.10 | 3.27 | 3/5 |
| ab8a67a including first run after update | 19.51 | 15.71 | 28.71 | 3.13 | 1.99 | 4/5 |
| ab8a67a repeat | 24.16 | 13.94 | 16.35 | 4.72 | 2.22 | 5/5 |

Enabling Undo now keeps its label and outline stable. The stationary pieces have a separate drawing layer. A freely dropped group stays above them until the next board change. The final build includes both changes. After a free drop, locking the pair removed its tray thumbnails. Two Undo taps returned the pair to the original position and scrolling to the start revealed both thumbnails.

**Partial improvement.** Across ten restarts on ab8a67a the median first drop was 14.58 ms. The first run immediately after installation included a 28.71 ms first drop and a 40.89 ms pickup. All observations are retained. In the twenty short swipes the display missed 2 refreshes during active movement. The longest gap was 33.11 ms.

[Six sustained swipes](first-drop-motion.csv) across three further restarts yielded 59.88 to 59.98 FPS over ten-second windows, with one missed refresh across 3,588 measured intervals. The longest gap was 33.33 ms. The samples are sequential and subject to device load. These windows exclude pickup and release.

## Earlier short swipes on a single piece

Five force-stops per series. Each launch resumed the same 8 × 8 lighthouse game, followed by two opposing 1.65-second swipes. Each timing below is the median across five repetitions of the slowest app frame in that phase. For measurement definitions and limitations see [cadence methodology](CADENCE.md). These are process restarts, not tablet reboots. The test starts after the home screen and resumed board have each had a second to settle.

| Release series | First pickup | First release | Return pickup | Return release | Largest presentation gap |
|---|---:|---:|---:|---:|---:|
| Existing renderer, e9ed052 with release QA packaging | 26.97 ms | 22.78 ms | 14.27 ms | 20.45 ms | 66.67 ms |
| Direct tile positioning and stable sprite size | 25.41 ms | 21.65 ms | 15.33 ms | 12.60 ms | 33.33 ms |
| Repeat on that intermediate APK | 18.62 ms | 23.43 ms | 13.63 ms | 14.32 ms | 33.52 ms |
| Intermediate 96a3c0f | 14.49 ms | 21.61 ms | 10.76 ms | 13.66 ms | 33.35 ms |
| Tray update fix, 3f0d8c4 | 19.48 ms | 23.97 ms | 10.94 ms | 11.63 ms | 17.02 ms |

[Short swipe data](release-restarts.csv) lists releasebaseline, direct, directrepeat, lean and finalrelease in table order. The repeat occurred after an update failed for lack of storage. The intermediate binary was still installed. Android retained the test save during a package-only removal and reinstall. The final package was verified independently before testing resumed.

**FAIL** for removing all spikes. The ten short swipes on 3f0d8c4 had zero missed refreshes during active movement. First pickup reached 22.98 ms and first release reached 28.72 ms. The first release median was 1.19 ms higher than the baseline. Layout and drawing together took 24.15 ms on the slowest drop. The display cadence metric excludes delay before the first presentation and after the last input-bearing frame. One nominal refresh period is 16.69 ms. Device workload, caches and compilation state vary. The small sequential samples cannot isolate every effect.

## Earlier sustained movement on 3f0d8c4

[Six 12-second swipes](release-motion.csv) after three more process restarts on 3f0d8c4 yielded 59.88 to 59.98 FPS in ten-second sampling windows. Across 3589 measured presentation intervals, the tablet missed 2 refreshes. The longest gap was 33.29 ms. SurfaceFlinger measures presentation cadence. App timings above cover work from intended vsync to frame completion. Neither measures finger-to-screen latency.

[Earlier sustained samples](release-motion-interim.csv) and [joined pair samples](release-pair-interim.csv) used 96a3c0f. Testing a pair exposed a stale tray after locking or undoing a group. The final build refreshes tray membership when the lock count changes. On the tablet, locking two adjacent sky pieces removed their thumbnails. Undo restored the pair to the board. The tray kept the lighthouse in view and scrolling back to the start revealed both restored thumbnails.

## Reproduce

Use an isolated QA profile. The restart option stops only the selected QA package and taps the English Continue row. Confirm landscape orientation. For the joined pair, place the first sky piece from the tray at (570, 520) and its right neighbour at (700, 520). Confirm they move as one and that the game has saved before restarting. Earlier single-piece measurements used one loose piece at (570, 520). Use JDK 17 and the Android SDK. Remove --offline if dependencies are not cached.

~~~sh
./gradlew --offline -PfireReleaseQa assembleRelease testReleaseUnitTest
adb -s SERIAL install -r app/build/outputs/apk/release/app-release.apk
adb -s SERIAL shell am start -n com.puzzlevado.game.releaseqa/com.puzzlevado.game.MainActivity
# Open the game, select the puzzle and wait for the first save.
python tools/fire_cadence.py SERIAL short.csv --release-qa --restarts 5 --pairs 1
python tools/fire_cadence.py SERIAL long.csv --release-qa --sustained --restarts 3 --pairs 1
~~~
