# Quadratic solver category-partition specification

**Unit under test:** `Quadratic.solveQuadratic(a, b, c)`

**Test oracle:** exact console output for valid frames, and
`NotEnoughPrecisionException` for frames marked `[error]`.

## Parameters and categories

The solver accepts three `double` coefficients. The values below are concrete representatives
used by this finite test frame set; the inequalities describe the categories they represent.

| Parameter | Category | Choices (representative values) |
|---|---|---|
| `a` | zero leading coefficient (invalid for a quadratic) | `0` `[error]` |
| `a` | positive leading coefficient | `0.5`, `1` |
| `a` | negative leading coefficient | `-1` |
| `b` | negative linear coefficient | `-3` |
| `b` | zero linear coefficient | `0` |
| `b` | positive linear coefficient | `1`, `2`, `3` |
| `c` | negative constant | `-2` |
| `c` | zero constant | `0` `[error]` |
| `c` | positive constant | `0.5`, `1`, `2`, `4` |

The discriminant `D = b*b - 4*a*c` is a derived characteristic used to select frames:
negative, zero, or positive. It is not an additional method parameter.

## Constraints and annotations

- `[single]` Select exactly one representative for each of `a`, `b`, and `c` in a frame.
- `[property D < 0]`, `[property D = 0]`, and `[property D > 0]` identify the discriminant
  behavior each frame exercises.
- `[error] a = 0` violates the quadratic precondition. The current method detects this sample
  through its precision guard and throws `NotEnoughPrecisionException`.
- `[error] c = 0` makes the computed discriminant equal `b*b`; the current method's precision
  guard throws `NotEnoughPrecisionException` for that sample.
- `[if a = 0]` use only the deliberate invalid-input frame CP8. All ordinary valid frames require
  `a != 0`.
- `[if c = 0]` expect the precision exception, as in CP7.
- `[if D < 0]` expect the two printed complex roots; `[if D >= 0]` expect real-root output.

## Test frames

Each frame is one test in `QuadraticCategoryPartitionTest`. Output shown below is normalized to
`\n` line endings; the test helper performs the same normalization. `EXCEPTION` means the frame
must throw `NotEnoughPrecisionException` and produce no root output.

| ID | `a` | `b` | `c` | Discriminant / annotation | Expected result |
|---|---:|---:|---:|---|---|
| CP1 | `1` | `3` | `2` | `D = 1` `[property D > 0]` `[single]` | `x1 = -2\nx2 = -1` |
| CP2 | `1` | `2` | `1` | `D = 0` `[property D = 0]` `[single]` | `x1 = -1` |
| CP3 | `1` | `1` | `0.5` | `D = -1` `[property D < 0]` `[single]` | `x1 = -0.5 + 0.5i\nx2 = -0.5 - 0.5i` |
| CP4 | `1` | `0` | `1` | `D = -4` `[property D < 0]` `[single]` | `x1 = i\nx2 = -i` |
| CP5 | `-1` | `3` | `-2` | `D = 1` `[property D > 0]` `[single]` | `x1 = 2\nx2 = 1` |
| CP6 | `1` | `-3` | `2` | `D = 1` `[property D > 0]` `[single]` | `x1 = 2\nx2 = 1` |
| CP7 | `1` | `2` | `0` | `D = b*b` `[error]` `[single]` | `EXCEPTION` |
| CP8 | `0` | `1` | `1` | invalid leading coefficient `[error]` `[single]` | `EXCEPTION` |
| CP9 | `0.5` | `3` | `4` | `D = 1`; small positive `a` edge `[property D > 0]` `[single]` | `x1 = -4\nx2 = -2` |

## Boundary and edge coverage

- CP3, CP2, and CP1 exercise discriminants immediately around zero using `D = -1`, `0`, and
  `1`.
- CP8 exercises the `a = 0` boundary; CP9 uses a small nonzero leading coefficient (`a = 0.5`).
- CP4 exercises `b = 0` and a complex result with zero real part.
- CP7 exercises `c = 0`, an input that reaches the solver's precision-error path.
- CP2 checks the repeated-root boundary and the solver's duplicate-root suppression.
