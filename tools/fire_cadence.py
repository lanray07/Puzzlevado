"""Measure actual presentation cadence and release work on the API 28 Fire QA build."""
import argparse
import csv
import hashlib
import os
from pathlib import Path
import subprocess
import time

PKG = "com.puzzlevado.game.qa"
LAYER = PKG + "/com.puzzlevado.game.MainActivity#0"


def check(shell):
    if PKG + "/" not in shell("dumpsys window | grep mCurrentFocus"):
        raise RuntimeError("Expected the QA board in the foreground")
    if "1920x1200" not in shell("dumpsys window displays | grep cur="):
        raise RuntimeError("Expected landscape 1920x1200")


def reinstall(shell, device, apk, digest):
    """Replace the release QA binary, keeping its saved puzzle and preferences."""
    if hashlib.sha256(apk.read_bytes()).hexdigest() != digest:
        raise RuntimeError("APK changed during the benchmark")
    subprocess.run([*device, "install", "-r", apk], check=True, timeout=90)
    path = shell("pm path " + PKG).strip()
    if not path.startswith("package:/data/app/") or "\n" in path:
        raise RuntimeError("Expected a single installed release QA APK")
    if not shell("sha256sum " + path[len("package:"):]).startswith(digest):
        raise RuntimeError("Installed release QA hash mismatch")


def sustained(shell, device, start, end):
    """Merge overlapping SurfaceFlinger rings during a continuous 12-second swipe."""
    check(shell)
    seen = set()
    with subprocess.Popen([*device, "shell", "input", "swipe",
                           *start.split(), *end.split(), "12000"]) as swipe:
        while True:
            ring = shell("dumpsys SurfaceFlinger --latency " + LAYER).splitlines()
            refresh = int(ring[0])
            current = {int(line.split()[1]) for line in ring[1:] if len(line.split()) == 3}
            current = {t for t in current if 0 < t < 2**62}
            if seen and not current.intersection(seen):
                raise RuntimeError("Presentation history lost")
            seen.update(current)
            if swipe.poll() is not None:
                break
            time.sleep(0.95)
        if swipe.returncode:
            raise RuntimeError("Swipe failed")
    check(shell)
    frames = shell(f"dumpsys gfxinfo {PKG} framestats")
    last = max(int(x.split(",")[1]) for x in frames.splitlines()
               if x.startswith("0,") and int(x.split(",")[4]) > 0)
    window = sorted(t for t in seen if last-10_250_000_000 <= t <= last-250_000_000)
    if len(window)<2 or window[-1]-window[0] < 9.9e9:
        raise RuntimeError("Insufficient coverage of the ten-second window")
    return cadence(window, refresh)


def cadence(active, refresh):
    gaps = [b-a for a,b in zip(active, active[1:])]
    return dict(refresh_hz=round(1e9/refresh, 3), intervals=len(gaps),
                active_fps=round(len(gaps)*1e9/sum(gaps), 2),
                skipped=sum(max(0,round(g/refresh)-1) for g in gaps),
                max_gap_ms=round(max(gaps)/1e6,2))


def measure(shell, start, end):
    check(shell)
    # Leave room for pickup and drop in the 120-frame app and 128-frame display rings.
    shell(f"dumpsys gfxinfo {PKG} reset >/dev/null; input swipe {start} {end} 1650; sleep 0.2")
    report = shell(f"dumpsys gfxinfo {PKG} framestats")
    frames = [list(map(int, line.rstrip(",").split(","))) for line in report.splitlines()
              if line.startswith("0,")]
    inputs = [f for f in frames if f[4] > 0]
    if len(inputs) < 60:
        raise RuntimeError("Too few input frames. Check for a movable piece.")
    first, last = inputs[0][1], inputs[-1][1]
    if not 1.2e9 < last - first < 1.9e9:
        raise RuntimeError("Gesture outside measurement ring")
    latency = shell("dumpsys SurfaceFlinger --latency " + LAYER).splitlines()
    refresh = int(latency[0])
    presented = sorted(int(line.split()[1]) for line in latency[1:] if len(line.split()) == 3)
    times = [t for t in presented if first <= t <= last + 150_000_000]
    active = [t for t in times if t <= last]
    if len(active) < 60:
        raise RuntimeError("Missing SurfaceFlinger presentation data")
    after = [f for f in frames if last < f[1] < last + 180_000_000]
    def peak(rows):
        return round(max(((f[13]-f[1])/1e6 for f in rows), default=0), 2)
    def breakdown(rows, phase):
        # Inspect the same slowest frame as peak(), not independent stage maxima.
        frame = max(rows, key=lambda f: f[13]-f[1])
        return {f"{phase}_{name}_ms": round((frame[b]-frame[a])/1e6, 2)
                for name, a, b in (("late", 1, 5), ("input", 5, 6), ("layout", 6, 8),
                                   ("draw", 8, 9), ("render", 9, 13))}
    return dict(**cadence(active, refresh), pickup_ms=peak(inputs[:4]),
                movement_peak_ms=peak(inputs[4:-1]), release_peak_ms=peak([inputs[-1]]+after),
                post_frames=len(after), **breakdown(inputs[:4], "pickup"),
                **breakdown([inputs[-1]]+after, "release"))


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("serial")
    parser.add_argument("output", type=Path)
    parser.add_argument("--pairs", type=int, default=3)
    parser.add_argument("--sustained", action="store_true")
    parser.add_argument("--alternate", action="store_true",
                        help="Alternate a single piece and a pair on successive launches")
    parser.add_argument("--release-qa", action="store_true", help="Target the -PfireReleaseQa build")
    parser.add_argument("--reinstall", type=Path, metavar="APK",
                        help="Reinstall this release QA APK before each restart, retaining saves")
    parser.add_argument("--restarts", type=int, default=0,
                        help="Force-stop and resume an English QA game before each set of pairs")
    args = parser.parse_args()
    if args.release_qa:
        PKG = "com.puzzlevado.game.releaseqa"
        LAYER = PKG + "/com.puzzlevado.game.MainActivity#0"
    if args.restarts < 0:
        parser.error("Restarts must be nonnegative")
    if args.pairs < 1:
        parser.error("Specify at least one pair")
    if args.alternate and (not args.restarts or args.pairs != 1):
        parser.error("--alternate requires --restarts and --pairs 1")
    sdk = os.getenv("ANDROID_HOME") or os.getenv("ANDROID_SDK_ROOT")
    if not sdk and os.name == "nt":
        sdk = Path(os.environ["LOCALAPPDATA"]) / "Android/sdk"
    device = [Path(sdk) / "platform-tools/adb" if sdk else "adb", "-s", args.serial]
    if args.reinstall:
        if not args.release_qa or not args.restarts or not sdk:
            parser.error("--reinstall requires --release-qa, --restarts and an Android SDK")
        aapt = Path(sdk) / "build-tools/35.0.0" / ("aapt.exe" if os.name == "nt" else "aapt")
        manifest = subprocess.check_output([aapt, "dump", "badging", args.reinstall])
        if not manifest.startswith(f"package: name='{PKG}' ".encode()) or b"application-debuggable" in manifest:
            parser.error("Expected the non-debuggable release QA package")
        digest = hashlib.sha256(args.reinstall.read_bytes()).hexdigest()
        print("APK SHA-256", digest, flush=True)
    def shell(command):
        return subprocess.check_output([*device, "shell", command], text=True, timeout=20)
    with args.output.open("w", newline="") as out:
        per_set = args.pairs * 2
        for i in range(per_set * max(1, args.restarts)):
            if args.restarts and i % per_set == 0:
                check(shell)
                if args.reinstall:
                    reinstall(shell, device, args.reinstall, digest)
                    shell(f"am start -W -n {PKG}/com.puzzlevado.game.MainActivity")
                else:
                    shell(f"am force-stop {PKG}; am start -W -n {PKG}/com.puzzlevado.game.MainActivity")
                time.sleep(1)
                check(shell)
                shell("input tap 470 607")
                time.sleep(1)
            a,b = "570 520","1000 895" if args.sustained else "710 700"
            if args.alternate and (i//per_set)%2 == 0:
                a,b = "315 520","760 900" if args.sustained else "390 595"
            if i%2:
                a,b = b,a
            row = sustained(shell, device, a, b) if args.sustained else measure(shell, a, b)
            if args.restarts:
                row.update(restart=i//per_set + 1, swipe=i%per_set + 1)
            if not i:
                writer = csv.DictWriter(out, fieldnames=row)
                writer.writeheader()
            writer.writerow(row)
            out.flush()
            print(*row.values(), flush=True)
