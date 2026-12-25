"""Measure four drags on a disposable 8x8 lighthouse board on a Fire tablet."""
import argparse
import os
from pathlib import Path
import re
import statistics
import subprocess
import sys

PACKAGE = "com.puzzlevado.game"
REPORT = Path(__file__).resolve().parents[1] / "deliverables/game-validation"
SWIPES = ("input swipe 570 520 710 700 1100", "input swipe 710 700 570 520 1100")


def frame_phases(report):
    """Summarize the recent valid frames retained in the Android frame ring."""
    columns = {}
    samples = {}
    phases = [
        ("HandleInputStart", "AnimationStart"),
        ("DrawStart", "SyncQueued"),
        ("SyncQueued", "SyncStart"),
        ("IssueDrawCommandsStart", "SwapBuffers"),
    ]
    for line in report.splitlines():
        if line.startswith("Flags,"):
            columns = {key: i for i, key in enumerate(line.split(","))}
        elif columns and line.startswith("0,"):
            fields = line.split(",")
            for start, end in phases:
                if start in columns and end in columns:
                    duration = int(fields[columns[end]]) - int(fields[columns[start]])
                    if duration >= 0:
                        samples.setdefault(start, []).append(duration / 1e6)
    return [
        f"{phase} median ({len(values)} recent frames): {statistics.median(values):.2f} ms"
        for phase, values in samples.items()
    ]


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("serial")
    parser.add_argument("label")
    parser.add_argument("--runs", type=int, default=3)
    parser.add_argument("--qa", action="store_true", help="Target a -PfireQa debug build")
    args = parser.parse_args()
    package = PACKAGE + (".qa" if args.qa else "")
    if not re.fullmatch("[a-z0-9-]+", args.label) or args.runs < 1:
        parser.error("Use lowercase letters, digits and hyphens and at least one run")
    sdk = os.getenv("ANDROID_HOME") or os.getenv("ANDROID_SDK_ROOT")
    if not sdk and os.name == "nt":
        sdk = Path(os.environ["LOCALAPPDATA"]) / "Android/sdk"
    adb = str(Path(sdk) / "platform-tools/adb") if sdk else "adb"

    def shell(cmd):
        return subprocess.check_output(
            [adb, "-s", args.serial, "shell", cmd], text=True, timeout=25
        ).strip()

    def check():
        if package + "/" not in shell("dumpsys window | grep mCurrentFocus"):
            sys.exit("Open Puzzlevado on a test board first")
        if "1920x1200" not in shell("dumpsys window displays | grep cur="):
            sys.exit("Expected 1920x1200 landscape")

    scores = []
    for i in range(args.runs):
        check()
        shell(f"dumpsys gfxinfo {package} reset")
        shell(";".join(SWIPES * 2))
        check()
        report = shell(f"dumpsys gfxinfo {package} framestats")
        lines = [
            line for line in report.partition("** View hierarchy")[0].splitlines()
            if re.match(r"(Total frames rendered:|Janky frames:|[0-9]+th percentile:|Number )", line)
        ]
        # Some Fire builds repeat the summary after the frame ring.
        lines = list(dict.fromkeys(lines)) + frame_phases(report)
        if not lines or int(lines[0].split(":")[1]) < 90:
            sys.exit("Insufficient frames. Confirm a movable piece is under the start point.")
        print(*lines, sep="\n", flush=True)
        (REPORT / f"fire64-{args.label}-{i+1}.txt").write_text("\n".join(lines)+"\n")
        scores.append(float(re.search(r"([0-9.]+)%", lines[1])[1]))

    # Development regression threshold against the 77–83% baseline.
    median = statistics.median(scores)
    print(f"Median late frames {median:.2f}%")
    return int(median >= 30)


if __name__ == "__main__":
    sys.exit(main())
