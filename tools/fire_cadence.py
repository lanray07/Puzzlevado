"""Measure actual presentation cadence and release work on the API 28 Fire QA build."""
import argparse
import csv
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
    return dict(**cadence(active, refresh), pickup_ms=peak(inputs[:4]),
                movement_peak_ms=peak(inputs[4:-1]), release_peak_ms=peak([inputs[-1]]+after),
                post_frames=len(after))


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("serial")
    parser.add_argument("output", type=Path)
    parser.add_argument("--pairs", type=int, default=3)
    parser.add_argument("--sustained", action="store_true")
    args = parser.parse_args()
    if args.pairs < 1:
        parser.error("Specify at least one pair")
    sdk = os.getenv("ANDROID_HOME") or os.getenv("ANDROID_SDK_ROOT")
    if not sdk and os.name == "nt":
        sdk = Path(os.environ["LOCALAPPDATA"]) / "Android/sdk"
    device = [Path(sdk) / "platform-tools/adb" if sdk else "adb", "-s", args.serial]
    def shell(command):
        return subprocess.check_output([*device, "shell", command], text=True, timeout=20)
    with args.output.open("w", newline="") as out:
        for i in range(args.pairs * 2):
            a,b = "570 520","1000 895" if args.sustained else "710 700"
            if i%2:
                a,b = b,a
            row = sustained(shell, device, a, b) if args.sustained else measure(shell, a, b)
            if not i:
                writer = csv.DictWriter(out, fieldnames=row)
                writer.writeheader()
            writer.writerow(row)
            out.flush()
            print(*row.values(), flush=True)
