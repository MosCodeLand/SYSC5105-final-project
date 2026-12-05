<!--
AI USE LABEL: Written with Claude Code (Anthropic, model Claude Opus 5.5) on 2026-12-05.
Describes the files scripts/run_experiments.py produces. Contains no results or analysis.
-->
# Raw data

All files here are produced by `python scripts/run_experiments.py`. Do not edit them by hand. Rerun the script instead.

A "run" is one program × technique × phase, named `<program>-<technique>-<phase>`:

- `program`: `date` (DateHelper) or `quadratic` (Quadratic)
- `technique`: `CategoryPartition`, `Combinatorial`, `Metamorphic`, or `All` (every technique combined)
- `phase`: `before` (without `*Improved*` test classes) or `after` (with them)

## Files

| File | Contents |
|---|---|
| `summary.csv` | One row per run (columns below). |
| `timing_runs.csv` | Every timing repetition: `junit_time_ms`, `wall_ms` (ms), Gradle exit code. |
| `environment.txt` | Date, OS, CPU, Python, Java/Gradle versions and test JVM settings. |
| `raw/<run>/TEST-*.xml` | JUnit results. |
| `raw/<run>/coverage.xml` | JaCoCo report. |
| `raw/<run>/uncovered_branches.csv` | Each source line with at least one missed branch. |
| `raw/<run>/mutations.xml` | PIT report. |
| `raw/<run>/mutants.csv` | Each mutant: status, class, method, line, mutator, killing test. |
| `logs/` | Gradle console output (not committed). |

## summary.csv columns

| Column | Meaning | Unit |
|---|---|---|
| `tests` | JUnit test cases executed (each parameterized invocation counts) | count |
| `failures`, `errors`, `skipped` | JUnit outcomes | count |
| `branches_covered`, `branches_total`, `branch_coverage_pct` | JaCoCo branch counter for the program's classes | count, % |
| `lines_covered`, `lines_total`, `line_coverage_pct` | JaCoCo line counter | count, % |
| `mutants_total` | PIT mutants generated | count |
| `killed`, `timed_out`, `survived`, `no_coverage`, `other_status` | PIT status counts. `no_coverage` = not reached by any test; `survived` = reached but not detected | count |
| `detected` | killed + timed out + memory error + run error (PIT's definition) | count |
| `mutation_score_pct` | 100 × detected / mutants_total | % |
| `junit_time_ms_mean`, `junit_time_ms_sd` | Mean and sample SD of total JUnit test-case time | ms |
| `wall_ms_mean`, `wall_ms_sd` | Mean and sample SD of Gradle command wall-clock time | ms |
| `timing_repetitions` | Number of timing repetitions | count |
| `note` | `no tests`, failing tests, or PIT errors | |
