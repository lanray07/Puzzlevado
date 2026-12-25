# Gameplay and release test matrix

The Kotlin engine runs on the JVM. Android checks use the dedicated Puzzlevado AVD, Android 16 API 36 x86_64, 1280 × 800 landscape at 160 dpi, software graphics. See [KFTRWI measurements](FIRE.md) for separate hardware checks. A partial test is marked NOT TESTED for the full criterion.

| Test | Status | Scope of evidence |
|---|---|---|
| 01 Photo import | NOT TESTED | App-private JPEG tested through a file URI. Full system picker and EXIF matrix remain open. |
| 02 Original preservation | PASS | Input JPEG bytes compared before and after crop, rotation and save. |
| 03 Large photo | NOT TESTED | Subsampling starts at one. No stress run with extreme aspect ratios. |
| 04 Piece count | PASS | 36 independently addressed pieces on 6 × 6. |
| 05 Shared boundaries | PASS | Every adjacent edge has complementary sign. Identical cubic control points mirror about the edge. |
| 06 Determinism | PASS | Equal seed and grid reproduce the serialized board. |
| 07 Incorrect placement | PASS | A displaced piece stays movable. |
| 08 Correct placement | PASS | Near-target offsets lock to zero. |
| 09 Group motion | PASS | Adjacent pieces merge, move and lock together. |
| 10 Rotation | PASS | Incorrect orientation blocks locking in the rule engine. Visual rotation on Fire remains unverified. |
| 11 Completion | PASS | Jigsaw solved by touch in four moves on the API 36 emulator. On KFTRWI, 4 and 64 pieces completed on e4144ce. See fire64-complete.jpg. |
| 12 Repeated completion | PASS | Finished states reject extra taps and drops after reload. |
| 13 Memory pairs | PASS | 16 cards contain exactly eight pairs. |
| 14 Delayed concealment | NOT TESTED | Explicit conceal and pair lock tested, delay not measured. |
| 15 Rapid taps | PASS | Second tap on same card and third tap during mismatch rejected. |
| 16 Solvability | PASS | 100 seeds per grid from 2 × 2 to 6 × 6 restored by legal adjacent steps. |
| 17 Illegal slide | PASS | Selecting the gap does not move a tile. |
| 18 Sliding completion | PASS | Ordered tiles trigger completion and subsequent input is rejected. |
| 19 Reveal | PASS | Wrong number reveals nothing. Touch run on preceding build completed all nine numbered tiles. |
| 20 Reveal reload | PASS | 12 of 25 regions preserved, then remaining 13 revealed. |
| 21 Automatic save | PASS | Force-stop after a periodic save and resume on KFTRWI preserved all 24 moves and the full 64-piece state. Interrupted writes remain NOT TESTED. |
| 22 Rotation of device | NOT TESTED | Landscape tested. |
| 23 Offline | NOT TESTED | No direct INTERNET permission. Airplane-mode matrix remains open. |
| 24 Daily challenge | NOT TESTED | Local calendar-based seed, profile and date identifier. Clock changes not exercised. |
| 25 Achievement integrity | NOT TESTED | Derived from completed rows. No reward currency. |
| 26 Accessibility | NOT TESTED | Large-piece default, tray, alternative taps and semantics present. No screen reader acceptance. |
| 27 Reduced motion | NOT TESTED | Setting changes completion animation. |
| 28 Sound | NOT TESTED | Wave headers verified. AVD audio disabled. |
| 29 Permission denial | NOT TESTED | Touch paths used. No dedicated denial exercise. |
| 30 Localisation | NOT TESTED | All keys populated and capture workflow executed. Native review and state retention across all screens still required. |
| 31 RTL | NOT TESTED | Mirrored Arabic navigation observed. Full saved-coordinate test remains open. |
| 32 Purchase cancellation | BLOCKED | Amazon sandbox unavailable. |
| 33 Purchase restoration | BLOCKED | Requires store account and registered entitlement. |
| 34 Photo privacy | NOT TESTED | Static manifest and data flow review only. |
| 35 Child protections | NOT TESTED | In-app adult check implemented. Amazon parental controls and bypass review remain open. |
| 36 Backup and restore | PASS | Android test exports a synthetic JPEG and game, removes both, restores and compares picture size and game progress. No external document provider transfer tested. |
| 37 Corruption | NOT TESTED | Bad archive rejected with retained progress. Independent corrupt database recovery is not established. |
| 38 Gallery | PASS | 220 files decoded with unique identifiers and hashes. Source register present. Commercial clearance is separate. |
| 39 Fire drag regression | PASS | All 12 automated 64-piece drag runs on KFTRWI passed on 68c5275. See FIRE.md. Earlier software emulator FAIL. Sustained 60 fps NOT TESTED. |
| 40 Voice | NOT TESTED | Uniqueness checked across translated navigation commands. KFTRWI English fallback verified. No recognition provider available. |

## Performance

The interactive session on build f39f01b recorded 358 frames, 240 janky frames (67.04%), a 36 ms median, 150 ms 90th percentile and 450 ms 95th percentile. See emulator-frames.txt. The host suspended during that session and was also compiling. These are observations from a constrained emulator, unsuitable for estimating Fire hardware performance. Re-run controlled profiling on each target device before raising the selectable maximum. The largest touch solve was four pieces on the emulator and 64 pieces on KFTRWI.
