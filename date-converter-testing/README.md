<!--
AI USE LABEL: Build and run instructions written with Claude Code (Anthropic, model Claude Opus 5.5)
on 2026-12-05. Contains no test design, test cases or analysis.
-->
# SYSC 5105 Project: Automated Test Case Generation

Category-partition, combinatorial and metamorphic testing applied to the two provided programs.

## Programs under test (unmodified)

| Program | File | Source |
|---|---|---|
| Date converter | `src/main/java/com/fastaccess/tfl/helper/DateHelper.java` | https://github.com/k0shk0sh/The-Flash/blob/master/app/src/main/java/com/fastaccess/tfl/helper/DateHelper.java |
| Quadratic solver | `src/main/java/Quadratic.java` (default package) | https://github.com/pof-mchliakh/Quadratic-Equation-Solver |

Files added only so these compile on a plain JVM (excluded from coverage and mutation):

- `src/main/java/android/**`: stubs of the Android classes `DateHelper` imports.
- `src/main/java/NotEnoughPrecisionException.java`: the exception `Quadratic` uses, missing from its repository.

## Requirements

- JDK 17 or later on the PATH to start Gradle. Tests always run on JDK 17 (Gradle toolchain); if JDK 17 is not installed, Gradle downloads it on the first run.
- Python 3.8 or later for the experiment script.
- Network access on the first run (Gradle, JUnit, JaCoCo, PIT).

Use the included wrapper (`gradlew.bat` on Windows, `./gradlew` elsewhere); it pins Gradle 9.9.0.

## Tool versions and settings

| Tool | Version | Settings |
|---|---|---|
| Gradle | 9.9.0 (wrapper) | |
| JDK | 17 (toolchain) | `-Duser.language=en -Duser.country=US -Duser.timezone=UTC` for all test JVMs |
| JUnit | 5.11.4 | |
| JaCoCo | 0.8.12 | branch and line counters; only the program's own classes |
| PIT | 1.18.2, Gradle plugin 1.19.0, JUnit 5 plugin 1.2.2 | `DEFAULTS` mutators, 1 thread, XML + HTML |
| Microsoft PICT | 3.7.4 (`pict.exe`, SHA-256 checked) | default settings: order 2 (pairwise), no randomization (`/r` not used), so output is deterministic |

The locale, time zone and JDK are fixed because `DateHelper` uses `Locale.getDefault()` and the default time zone, and JDK 20+ formats AM/PM differently.

## Combinatorial rows (PICT)

The PICT models are `models/quadratic-pairwise.pict` and `models/datehelper-pairwise.pict`. Their generated rows, numbered for traceability, are stored as `models/quadratic-pairwise.tsv` (13 rows) and `models/datehelper-pairwise.tsv` (9 rows); the corresponding tests read those files. To regenerate either model (Windows only, since `pict.exe` is a Windows program; it is downloaded on first use):

```bash
gradlew generateQuadraticPairwise --rerun-tasks
gradlew generateDateHelperPairwise --rerun-tasks
```

Running the tests does not regenerate the rows, so the tests work on any OS.

## Where tests go

Tests are selected by class name, so name them like this:

| Program | Package | Class name contains | Example |
|---|---|---|---|
| Date converter | `com.fastaccess.tfl.helper` (or any) | `DateHelper` + technique | `DateHelperCategoryPartitionTest` |
| Quadratic solver | default package (no `package` line) | `Quadratic` + technique | `QuadraticMetamorphicTest` |

Technique names: `CategoryPartition`, `Combinatorial`, `Metamorphic`. Class names must end in `Test`.

Tests written in the improvement step also contain `Improved`, e.g. `QuadraticCombinatorialImprovedTest`. Phase `before` leaves them out and phase `after` includes them, so both sets of scores can be regenerated.

## Regenerate every number

```bash
python scripts/run_experiments.py              # all programs, techniques, phases; 5 timing repetitions
python scripts/run_experiments.py --repetitions 10
python scripts/run_experiments.py --program quadratic --technique Metamorphic --phase after
```

The output files are described in [results/README.md](results/README.md). Test counts, coverage and mutation results are deterministic. Execution times are re-measured on each run.

**How time is measured:** each repetition is a separate Gradle run of the selected suite (tests are always rerun). Two values are recorded: `junit_time_ms`, the sum of JUnit's per-test-case times (test execution only), and `wall_ms`, the wall-clock time of the whole Gradle command. One untimed warm-up run comes first. Mean and sample standard deviation are reported.

## Run one suite by hand

```bash
gradlew suiteCoverage -Pprogram=date -Ptechnique=CategoryPartition -Pphase=before
gradlew pitest        -Pprogram=date -Ptechnique=CategoryPartition -Pphase=before
```

| Property | Values | Default |
|---|---|---|
| `program` | `date`, `quadratic` | both |
| `technique` | `CategoryPartition`, `Combinatorial`, `Metamorphic`, `All` | `All` (all techniques combined) |
| `phase` | `before`, `after` | `after` |

Each run writes to its own folder, `<program>-<technique>-<phase>`:

- JaCoCo: `build/reports/jacoco/<run>/html/index.html` and `coverage.xml`
- PIT: `build/reports/pitest/<run>/index.html` and `mutations.xml`
- JUnit: `build/test-results/<run>/`

`gradlew test` runs every test, with a combined JaCoCo report at `build/reports/jacoco/test/html/index.html`.
