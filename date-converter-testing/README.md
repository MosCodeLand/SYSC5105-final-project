# Automated Test Case Generation — Date Format Converter

Case study: strict `YYYY-MM-DD` → `DD/MM/YYYY` or `MM/DD/YYYY` conversion.

## Specifications

- Input: exactly 10 ASCII characters, four-digit year 0001–9999, hyphens at positions 5 and 8.
- Reject malformed strings, impossible Gregorian dates, year 0000, null inputs and unsupported shapes.
- Output: zero-padded day/month/year with slashes, selected via `OutputFormat.DMY` or `OutputFormat.MDY`.
- `reverse` is provided to exercise metamorphic round-trip relations.
- Dates interpreted in the *proleptic Gregorian* calendar, without time zones.

## Requirements

- JDK **17 or later** and Gradle **8.5 or later** (Java 21 runtime works with Gradle 8.5+).
- Network access on the first Gradle run to retrieve JUnit, PIT, and plugins.

Windows PowerShell: use `gradle` commands if Gradle is installed or generate a standard Gradle wrapper by running `gradle wrapper --gradle-version 8.14.3` once and then use `./gradlew` / `gradlew.bat`.

## Run the tests

```bash
gradle clean test
```

The generated test suite files are:

- `CombinatorialTest`: deterministic greedy pairwise covering array on **year group × month × day × output format**, with an independent `LocalDate` oracle. Valid and invalid combinations are included.
- `CategoryPartitionTest`: explicit valid/invalid test frames for calendar boundaries, shape errors and null handling.
- `MetamorphicTest`: source date → output date → source date, cross-format field permutation, and field preservation over boundary seeds.

Run independently:

```bash
gradle combinatorialTestCoverage
gradle categoryPartitionTestCoverage
gradle metamorphicTestCoverage
```

For each suite the HTML report is at `build/reports/jacoco/<suiteTask>/html/index.html`, and the XML file is at `build/reports/jacoco/<suiteTask>/coverage.xml`. Total coverage: `build/reports/jacoco/test/html/index.html`.

## Mutation testing

PIT generates source-level mutants and runs tests against them. Run on all suites:

```bash
gradle pitest
```

Or isolate a technique:

```bash
gradle pitest -Psuite=Combinatorial
gradle pitest -Psuite=CategoryPartition
gradle pitest -Psuite=Metamorphic
```

**Important:** each invocation overwrites the default PIT report folder. Save the report before moving to the next suite. The default report is at `build/reports/pitest/index.html` (and `mutations.xml`). Mutant coverage and scores must be read from actual PIT output, not inferred from test counts.

## Execution-time experiment

```bash
python scripts/benchmark.py --gradle gradle --repetitions 5
```

This writes `results/benchmark.csv`. The reported measurement is **end-to-end Gradle wall time**, not isolated method time; it includes startup, compilation and test-runner overhead. For a fair comparison, use the same machine/JVM, run the experiment several times, and report the metric's limitations. For test method duration, compare JUnit XML results (`build/test-results/<suiteTask>/`).

## Report checklist

1. Explain the converter specification, test-generation algorithms and constraints.
2. Tabulate generated test counts and passing/failing outcomes.
3. Export branch coverage from JaCoCo XML for each suite.
4. Run PIT on each suite, preserve individual results and record killed/survived/no-coverage mutants.
5. Compare elapsed time, branch coverage, mutation score, and key missed fault classes.
6. Add a second round of tests addressing surviving mutants and branches; re-run every metric.
7. Discuss threats to validity (oracle independence, sampling, Gradle overhead, PIT mutation operators, and overlapping classes).
8. Keep IEEE report ≤6 pages, include GitHub repository link and ≤10 minute narrated demonstration.

A report outline is in `report/report-outline.md`.

## Reproducibility note

The Java implementation was compiled and sanity-checked with `javac` in the creation environment. **JUnit, JaCoCo and PIT Gradle runs have not been executed there** because Gradle is not installed. Do not treat placeholder metrics as results.
