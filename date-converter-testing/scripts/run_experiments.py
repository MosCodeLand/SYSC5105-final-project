"""Regenerates every number for the report: test counts, branch coverage, mutation scores
and execution times, for each program x technique x phase.

AI USE LABEL: Measurement script written with Claude Code (Anthropic, model Claude Opus 5.5)
on 2026-12-05. It only runs Gradle and reads the reports Gradle writes. It contains no test
inputs or expected outputs.

Usage (from the project folder):
    python scripts/run_experiments.py                 # everything, 5 timing repetitions
    python scripts/run_experiments.py --repetitions 10
    python scripts/run_experiments.py --program date --technique Metamorphic

Outputs (results/):
    summary.csv           one row per run: tests, branch/line coverage, mutants, timing mean/SD
    timing_runs.csv       every timing repetition (raw data behind the mean/SD)
    environment.txt       Java, Gradle, OS and settings used
    raw/<run>/            copied JUnit XML, JaCoCo coverage.xml, PIT mutations.xml, plus
                          uncovered_branches.csv and mutants.csv extracted from them
    logs/<run>-*.log      Gradle console output

How time is measured:
    Each repetition starts a separate Gradle invocation of the suiteTest task (tests always
    rerun, never taken from the cache). Two times are recorded per repetition:
      junit_time_ms : sum of the per-test-case times JUnit reports in its XML (test execution
                      only, excludes JVM start-up and Gradle overhead)
      wall_ms       : wall-clock time of the whole Gradle command (time.perf_counter)
    One untimed warm-up invocation runs first so the Gradle daemon is already started.
    Mean and sample standard deviation are computed over the repetitions.
"""
import argparse
import csv
import datetime
import os
import platform
import shutil
import statistics
import subprocess
import sys
import time
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
RESULTS = ROOT / "results"
BUILD = ROOT / "build"

PROGRAMS = ["date", "quadratic"]
TECHNIQUES = ["CategoryPartition", "Combinatorial", "Metamorphic", "All"]
PHASES = ["before", "after"]

# PIT statuses counted as "detected" (PIT's own definition of a killed mutant).
DETECTED = {"KILLED", "TIMED_OUT", "MEMORY_ERROR", "RUN_ERROR"}


def find_gradle(requested):
    if requested:
        return shutil.which(requested) or requested
    wrapper = ROOT / ("gradlew.bat" if os.name == "nt" else "gradlew")
    if wrapper.exists():
        return str(wrapper)
    return shutil.which("gradle") or "gradle"


def run_gradle(gradle, tasks, props, log_path):
    cmd = [gradle, *tasks, "--console=plain"] + [f"-P{k}={v}" for k, v in props.items()]
    log_path.parent.mkdir(parents=True, exist_ok=True)
    started = time.perf_counter()
    with log_path.open("w", encoding="utf-8") as log:
        result = subprocess.run(cmd, cwd=ROOT, stdout=log, stderr=subprocess.STDOUT)
    elapsed_ms = (time.perf_counter() - started) * 1000
    return result.returncode, elapsed_ms


def read_junit(run_id):
    totals = {"tests": 0, "failures": 0, "errors": 0, "skipped": 0, "time_ms": 0.0}
    folder = BUILD / "test-results" / run_id
    for xml_file in sorted(folder.glob("TEST-*.xml")):
        suite = ET.parse(xml_file).getroot()
        for key in ("tests", "failures", "errors", "skipped"):
            totals[key] += int(suite.get(key, 0))
        for case in suite.iter("testcase"):
            totals["time_ms"] += float(case.get("time", 0)) * 1000
    return totals


def read_jacoco(run_id, raw_dir):
    xml_file = BUILD / "reports" / "jacoco" / run_id / "coverage.xml"
    out = {"branches_covered": "", "branches_total": "", "branch_coverage_pct": "",
           "lines_covered": "", "lines_total": "", "line_coverage_pct": ""}
    if not xml_file.exists():
        return out
    shutil.copy(xml_file, raw_dir / "coverage.xml")
    report = ET.parse(xml_file).getroot()
    for counter in report.findall("counter"):  # report-level totals only
        kind = counter.get("type")
        missed, covered = int(counter.get("missed")), int(counter.get("covered"))
        if kind in ("BRANCH", "LINE"):
            name = "branches" if kind == "BRANCH" else "lines"
            total = missed + covered
            out[f"{name}_covered"] = covered
            out[f"{name}_total"] = total
            out[f"{'branch' if kind == 'BRANCH' else 'line'}_coverage_pct"] = (
                round(100 * covered / total, 2) if total else "")
    # Every source line with at least one missed branch, for the qualitative analysis.
    with (raw_dir / "uncovered_branches.csv").open("w", newline="", encoding="utf-8") as f:
        writer = csv.writer(f)
        writer.writerow(["package", "source_file", "line", "missed_branches", "covered_branches"])
        for package in report.iter("package"):
            for source in package.findall("sourcefile"):
                for line in source.findall("line"):
                    if int(line.get("mb", 0)) > 0:
                        writer.writerow([package.get("name"), source.get("name"), line.get("nr"),
                                         line.get("mb"), line.get("cb")])
    return out


def read_pit(run_id, raw_dir):
    xml_file = BUILD / "reports" / "pitest" / run_id / "mutations.xml"
    out = {"mutants_total": "", "detected": "", "killed": "", "timed_out": "", "survived": "",
           "no_coverage": "", "other_status": "", "mutation_score_pct": ""}
    if not xml_file.exists():
        return out
    shutil.copy(xml_file, raw_dir / "mutations.xml")
    mutations = ET.parse(xml_file).getroot().findall("mutation")
    statuses = [m.get("status") for m in mutations]
    total = len(statuses)
    detected = sum(s in DETECTED for s in statuses)
    known = {"KILLED", "TIMED_OUT", "SURVIVED", "NO_COVERAGE"}
    out.update({
        "mutants_total": total,
        "detected": detected,
        "killed": statuses.count("KILLED"),
        "timed_out": statuses.count("TIMED_OUT"),
        "survived": statuses.count("SURVIVED"),
        "no_coverage": statuses.count("NO_COVERAGE"),
        "other_status": sum(s not in known for s in statuses),
        "mutation_score_pct": round(100 * detected / total, 2) if total else "",
    })
    # Every mutant with its status, for classifying survivors (not reached vs reached).
    with (raw_dir / "mutants.csv").open("w", newline="", encoding="utf-8") as f:
        writer = csv.writer(f)
        writer.writerow(["status", "detected", "class", "method", "line", "mutator", "description",
                         "killing_test"])
        for m in mutations:
            writer.writerow([m.get("status"), m.get("detected"), m.findtext("mutatedClass"),
                             m.findtext("mutatedMethod"), m.findtext("lineNumber"),
                             (m.findtext("mutator") or "").rsplit(".", 1)[-1],
                             m.findtext("description"), m.findtext("killingTest") or ""])
    return out


def stats(values):
    if not values:
        return "", ""
    mean = statistics.mean(values)
    sd = statistics.stdev(values) if len(values) > 1 else 0.0
    return round(mean, 3), round(sd, 3)


def write_environment(gradle, args):
    def capture(cmd):
        try:
            done = subprocess.run(cmd, cwd=ROOT, capture_output=True, text=True)
            return (done.stdout + done.stderr).strip()
        except OSError as exc:
            return f"unavailable ({exc})"

    lines = [
        f"date: {datetime.datetime.now().isoformat(timespec='seconds')}",
        f"os: {platform.platform()}",
        f"cpu: {platform.processor() or platform.machine()}",
        f"python: {sys.version.split()[0]}",
        f"timing repetitions: {args.repetitions} (plus 1 untimed warm-up)",
        "test JVM settings: -Duser.language=en -Duser.country=US -Duser.timezone=UTC",
        "", "--- gradle --version ---", capture([gradle, "--version"]),
    ]
    (RESULTS / "environment.txt").write_text("\n".join(lines) + "\n", encoding="utf-8")


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--gradle", help="Gradle command (default: ./gradlew if present, else gradle)")
    parser.add_argument("--repetitions", type=int, default=5, help="timing repetitions (default 5)")
    parser.add_argument("--program", choices=PROGRAMS, action="append")
    parser.add_argument("--technique", choices=TECHNIQUES, action="append")
    parser.add_argument("--phase", choices=PHASES, action="append")
    args = parser.parse_args()
    if args.repetitions < 1:
        parser.error("--repetitions must be at least 1")

    gradle = find_gradle(args.gradle)
    RESULTS.mkdir(exist_ok=True)
    # Remove the previous run's summary files first, so that if this run stops early
    # (e.g. a compile error) no results from an earlier run are left looking current.
    for old in ("summary.csv", "timing_runs.csv", "environment.txt"):
        (RESULTS / old).unlink(missing_ok=True)
    write_environment(gradle, args)

    print("Compiling and warming up the Gradle daemon...")
    code, _ = run_gradle(gradle, ["clean", "testClasses"], {}, RESULTS / "logs" / "build.log")
    if code != 0:
        raise SystemExit("Build failed: see results/logs/build.log. No summary was written.")

    summary_rows, timing_rows = [], []
    for program in args.program or PROGRAMS:
        for technique in args.technique or TECHNIQUES:
            for phase in args.phase or PHASES:
                run_id = f"{program}-{technique}-{phase}"
                props = {"program": program, "technique": technique, "phase": phase}
                raw_dir = RESULTS / "raw" / run_id
                if raw_dir.exists():
                    shutil.rmtree(raw_dir)
                raw_dir.mkdir(parents=True)
                logs = RESULTS / "logs"
                print(f"[{run_id}] tests + coverage")

                code, _ = run_gradle(gradle, ["suiteCoverage"], props, logs / f"{run_id}-coverage.log")
                if code != 0:
                    # Failing tests do not fail this task (ignoreFailures), so a non-zero
                    # exit means the build itself broke: stop rather than report old data.
                    raise SystemExit(f"[{run_id}] Gradle failed: see {logs / f'{run_id}-coverage.log'}. "
                                     "No summary was written.")
                junit = read_junit(run_id)
                row = {"program": program, "technique": technique, "phase": phase,
                       "tests": junit["tests"], "failures": junit["failures"],
                       "errors": junit["errors"], "skipped": junit["skipped"]}
                if junit["tests"] == 0:
                    print(f"[{run_id}] no matching tests yet, skipped")
                    row["note"] = "no tests"
                    summary_rows.append(row)
                    shutil.rmtree(raw_dir)
                    continue
                junit_dir = BUILD / "test-results" / run_id
                for xml_file in junit_dir.glob("TEST-*.xml"):
                    shutil.copy(xml_file, raw_dir / xml_file.name)
                row.update(read_jacoco(run_id, raw_dir))
                notes = []
                if junit["failures"] or junit["errors"]:
                    notes.append("some tests fail")

                print(f"[{run_id}] mutation testing")
                code, _ = run_gradle(gradle, ["pitest"], props, logs / f"{run_id}-pitest.log")
                if code != 0:
                    notes.append(f"PIT failed, see logs/{run_id}-pitest.log")
                row.update(read_pit(run_id, raw_dir))

                junit_times, wall_times = [], []
                for rep in range(1, args.repetitions + 1):
                    code, wall_ms = run_gradle(gradle, ["suiteTest"], props, logs / f"{run_id}-timing.log")
                    junit_ms = read_junit(run_id)["time_ms"]
                    junit_times.append(junit_ms)
                    wall_times.append(wall_ms)
                    timing_rows.append({"program": program, "technique": technique, "phase": phase,
                                        "repetition": rep, "junit_time_ms": round(junit_ms, 3),
                                        "wall_ms": round(wall_ms, 3), "exit_code": code})
                    print(f"[{run_id}] timing {rep}/{args.repetitions}: "
                          f"junit {junit_ms:.1f} ms, wall {wall_ms:.1f} ms")
                row["junit_time_ms_mean"], row["junit_time_ms_sd"] = stats(junit_times)
                row["wall_ms_mean"], row["wall_ms_sd"] = stats(wall_times)
                row["timing_repetitions"] = args.repetitions
                row["note"] = "; ".join(notes)
                summary_rows.append(row)

    columns = ["program", "technique", "phase", "tests", "failures", "errors", "skipped",
               "branches_covered", "branches_total", "branch_coverage_pct",
               "lines_covered", "lines_total", "line_coverage_pct",
               "mutants_total", "detected", "killed", "timed_out", "survived", "no_coverage",
               "other_status", "mutation_score_pct",
               "junit_time_ms_mean", "junit_time_ms_sd", "wall_ms_mean", "wall_ms_sd",
               "timing_repetitions", "note"]
    with (RESULTS / "summary.csv").open("w", newline="", encoding="utf-8") as f:
        writer = csv.DictWriter(f, fieldnames=columns)
        writer.writeheader()
        writer.writerows(summary_rows)
    with (RESULTS / "timing_runs.csv").open("w", newline="", encoding="utf-8") as f:
        writer = csv.DictWriter(f, fieldnames=["program", "technique", "phase", "repetition",
                                               "junit_time_ms", "wall_ms", "exit_code"])
        writer.writeheader()
        writer.writerows(timing_rows)
    print(f"Saved {RESULTS / 'summary.csv'} and {RESULTS / 'timing_runs.csv'}")


if __name__ == "__main__":
    main()
