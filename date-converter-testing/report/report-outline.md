# IEEE 6-page report planning outline (replace with IEEEtran LaTeX after measurement)

**Title:** Evaluating Automated Test Case Generation for a Date Format Converter

**Abstract:** State the SUT, three methods, observed numerical outcomes (only after running), and principal conclusion.

## I. Introduction
Date format conversion, input validation risks, motivation for test generation, contributions and research questions.

## II. System Under Test and Experimental Setup
Exact input/output contract; Java 17, JUnit 5, Gradle, JaCoCo and PIT; hardware/software environment; independent calendar oracle.

## III. Test Generation Methods
A. Combinatorial: factors and levels, greedy pairwise covering array, invalid input expectations, coverage of pairs.
B. Category-partition: valid and invalid frames, constraints, boundaries including century rules and zero-padding.
C. Metamorphic: MR1 round-trip, MR2 format field swapping, MR3 field preservation; seed selection.

## IV. Results and Analysis

| Suite | # tests/cases | Tests passed | Branch coverage | Mutants killed/total | Mutation score | Wall-clock ms |
|---|---:|---:|---:|---:|---:|---:|
| Pairwise | TBD | TBD | TBD | TBD | TBD | TBD |
| Category-partition | TBD | TBD | TBD | TBD | TBD | TBD |
| Metamorphic | TBD | TBD | TBD | TBD | TBD | TBD |

Explain that a single JUnit method may exercise multiple generated cases: report both JUnit test count and logical input case count.

Include a before/after coverage and mutation comparison for improved suites, plus examples of surviving mutants and missed branches.

## V. Discussion and Threats to Validity
Risk of common oracle/program defects; constrained pairwise limitations; equivalent mutants; JIT/process startup overhead; cross-suite test execution; mutation plugin settings.

## VI. Conclusion and Future Work
Evidence-based ranking for fault detection and coverage; additions such as three-way combinatorial coverage, property-based generation, and invalid-input metamorphic relations.

## References
Relevant standard/testing-paper sources and documentation; cite what was actually consulted.

**Important:** The assignment PDF prefers both the quadratic-solver and date-converter case studies. Confirm a single case study is acceptable before final submission.
