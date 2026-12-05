"""Runs each test suite independently and writes measured wall-clock duration to CSV.

Usage: python scripts/benchmark.py --gradle gradle --repetitions 3
Avoid comparing cold JVM launches with steady-state test case execution: this script
measures end-to-end Gradle command latency, including build tool overhead.
"""
import argparse
import csv
import pathlib
import subprocess
import time

ROOT = pathlib.Path(__file__).resolve().parents[1]
SUITES = ["combinatorialTest", "categoryPartitionTest", "metamorphicTest"]


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--gradle", default="gradle")
    parser.add_argument("--repetitions", type=int, default=3)
    args = parser.parse_args()
    output = ROOT / "results" / "benchmark.csv"
    output.parent.mkdir(exist_ok=True)
    with output.open("w", newline="", encoding="utf-8") as f:
        writer = csv.writer(f)
        writer.writerow(["suite", "repeat", "wall_clock_ms", "exit_code"])
        for suite in SUITES:
            for iteration in range(1, args.repetitions + 1):
                started = time.perf_counter()
                result = subprocess.run([args.gradle, suite, "--rerun-tasks", "--console=plain"], cwd=ROOT)
                elapsed = (time.perf_counter() - started) * 1000
                writer.writerow([suite, iteration, f"{elapsed:.3f}", result.returncode])
                f.flush()
                print(f"{suite} run {iteration}: {elapsed:.1f} ms (exit {result.returncode})")
                if result.returncode != 0:
                    raise SystemExit("Stopped: suite failed. Review output before reporting the results.")
    print("Saved:", output)


if __name__ == "__main__":
    main()
