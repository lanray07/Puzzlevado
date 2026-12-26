"""Observe one Fire restore without saving receipts, account IDs or raw logs."""

import argparse
import os
import subprocess
import time
from pathlib import Path


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--seconds", type=int, default=15)
    args = parser.parse_args()
    sdk = os.environ.get("ANDROID_HOME")
    adb = str(Path(sdk, "platform-tools", "adb.exe" if os.name == "nt" else "adb")) if sdk else "adb"

    def run(*parts):
        return subprocess.check_output([adb, *parts], text=True, errors="replace").strip()

    package = "com.puzzlevado.game"
    pid = run("shell", "pidof", package)
    if not pid.isdigit() or run("shell", "getprop", "debug.amazon.sandboxmode") not in ("", "0", "false"):
        raise SystemExit("Open the Amazon build with sandbox mode off.")
    details = run("shell", "dumpsys", "package", package)
    if "installerPackageName=com.amazon.venezia" not in details:
        raise SystemExit("Expected an Amazon Appstore installation.")
    start = run("shell", "date", "+%m-%d_%H:%M:%S.%3N").replace("_", " ")
    print("Tap Restore purchases once now. Check the resulting Premium state separately.", flush=True)
    time.sleep(args.seconds)
    logs = run("logcat", "-d", "--pid=" + pid, "-T", start)
    histories = logs.count("Added metric: IAP_GPU_RR")
    errors = logs.count("fail to parse receipt")
    invalid = logs.count("fail to verify receipt")
    print(f"History responses: {histories}, parse errors: {errors}, verification errors: {invalid}")
    if errors or invalid:
        return 1
    if histories != 1 or run("shell", "pidof", package) != pid:
        print("Inconclusive. Expect one single-page history response in the same process.")
        return 2
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
