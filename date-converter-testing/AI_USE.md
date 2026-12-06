# AI use log

Running record of AI use, for the AI use statement in the report. Every file listed here also carries an `AI USE LABEL` comment.

## 2026-12-05: Claude Code (Anthropic, model Claude Opus 5.5)

| Use | Files | Rubric category |
|---|---|---|
| Checked which deliverables were present in the repository against the grading rubric (presence only; it did not review test design or quality) | none | Explaining concepts and tools |
| Compile stubs for the Android classes the provided DateHelper imports | `src/main/java/android/**` | Code needed only to compile the programs |
| Missing exception class the provided Quadratic uses | `src/main/java/NotEnoughPrecisionException.java` | Code needed only to compile the programs |
| Gradle, JUnit, JaCoCo and PIT configuration; Gradle wrapper; JDK 17 toolchain resolver | `build.gradle`, `settings.gradle`, `gradlew`, `gradlew.bat`, `gradle/wrapper/*`, `.gitattributes`, `.gitignore` | Build and tool setup |
| Script that runs the suites and collects test counts, coverage, mutation results and execution times (no test inputs or expected outputs) | `scripts/run_experiments.py` | Measurement scripts |
| Build/run instructions and description of the raw-data files | `README.md`, `results/README.md` | Build and tool setup |
| Created the empty test class files (file name, package line and class declaration only; every test in them is written by the student) | `src/test/java/Quadratic*Test.java`, `src/test/java/com/fastaccess/tfl/helper/DateHelper*Test.java` | Build and tool setup |
| Removed the test-task dependency on PICT generation (so tests run on any OS); documented PICT version, settings and regeneration in README. The PICT model and the generateQuadraticPairwise task were written by the student | `build.gradle`, `README.md` | Build and tool setup |
| Removed the nested clone folder and the earlier AI-written `DateConverter.java`, its three test classes, `scripts/benchmark.py` and `report/report-outline.md` (deleted, not reused) | none | Repository cleanup |

Earlier AI use (before 2026-12-05) also has to be declared here: who wrote the original `DateConverter.java`, its tests, `scripts/benchmark.py` and `report/report-outline.md`, with which tool, and for what.
