// AI USE LABEL: empty file created by Claude Code (Claude Opus 5.5) on 2026-12-05 (file name and class
// declaration only). Every test in this file is written by the student.

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class QuadraticMetamorphicTest {

    private static final double TOLERANCE = 1.0e-6;

    /*
     * Three seed equations are used for each relation:
     * 1. Two distinct real roots
     * 2. One repeated real root
     * 3. Two complex roots
     */

    static Stream<Arguments> scalingSeeds() {
        return Stream.of(
            Arguments.of(1.0, -5.0, 6.0),
            Arguments.of(1.0, -4.0, 4.0),
            Arguments.of(1.0, -2.0, 2.0)
        );
    }

    static Stream<Arguments> translationSeeds() {
        return Stream.of(
            Arguments.of(1.0, -5.0, 6.0),
            Arguments.of(1.0, -4.0, 4.0),
            Arguments.of(1.0, -2.0, 2.0)
        );
    }

    static Stream<Arguments> reflectionSeeds() {
        return Stream.of(
            Arguments.of(1.0, -5.0, 6.0),
            Arguments.of(1.0, -4.0, 4.0),
            Arguments.of(1.0, -2.0, 2.0)
        );
    }

    // MR1: Multiplying all coefficients by a positive nonzero
    // constant must preserve the equation's roots.
    @ParameterizedTest
    @MethodSource("scalingSeeds")
    @DisplayName("MR1 - Coefficient scaling preserves roots")
    void coefficientScalingPreservesRoots(double a, double b, double c)
            throws Exception {

        double k = 3.0;

        List<Root> originalRoots = solveAndCapture(a, b, c);

        List<Root> scaledRoots = solveAndCapture(
            k * a, k * b, k * c
        );

        assertSameRoots(originalRoots, scaledRoots);
    }

    // MR2: Substituting x = y + h shifts every root
    // by -h in the transformed equation.
    @ParameterizedTest
    @MethodSource("translationSeeds")
    @DisplayName("MR2 - Variable translation shifts roots")
    void variableTranslationShiftsRoots(double a, double b, double c)
            throws Exception {

        double h = 1.0;

        // x = y + h:
        // a(x^2) + bx + c becomes
        // ay^2 + (2ah + b)y + (ah^2 + bh + c).
        double transformedA = a;
        double transformedB = 2.0 * a * h + b;
        double transformedC = a * h * h + b * h + c;

        List<Root> originalRoots = solveAndCapture(a, b, c);

        List<Root> transformedRoots = solveAndCapture(
            transformedA, transformedB, transformedC
        );

        List<Root> expectedRoots = new ArrayList<>();

        for (Root root : originalRoots) {
            expectedRoots.add(root.subtractReal(h));
        }

        assertSameRoots(expectedRoots, transformedRoots);
    }

    // MR3: Substituting x = -y changes b to -b.
    // Every transformed root must be the negative
    // of an original root.
    @ParameterizedTest
    @MethodSource("reflectionSeeds")
    @DisplayName("MR3 - Variable reflection negates roots")
    void variableReflectionNegatesRoots(double a, double b, double c)
            throws Exception {

        List<Root> originalRoots = solveAndCapture(a, b, c);

        List<Root> reflectedRoots = solveAndCapture(a, -b, c);

        List<Root> expectedRoots = new ArrayList<>();

        for (Root root : originalRoots) {
            expectedRoots.add(root.negate());
        }

        assertSameRoots(expectedRoots, reflectedRoots);
    }

    /*
     * Runs the solver and captures its console output.
     * The solver returns void, so its printed roots are
     * used as the observable result.
     */
    private List<Root> solveAndCapture(double a, double b, double c)
            throws Exception {

        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try {
            System.setOut(new PrintStream(output, true, "UTF-8"));
            Quadratic.solveQuadratic(a, b, c);
        } finally {
            System.setOut(originalOut);
        }

        String result = new String(
            output.toByteArray(), StandardCharsets.UTF_8
        ).trim();

        assertFalse(result.isEmpty(), "Solver produced no output");

        return parseRoots(result);
    }

    /*
     * Converts output such as:
     * x1 = 2
     * x2 = 3
     *
     * or:
     * x1 = 1 + i
     * x2 = 1 - i
     *
     * into comparable real/complex root objects.
     */
    private List<Root> parseRoots(String output) {
        List<Root> roots = new ArrayList<>();

        for (String line : output.split("\\R")) {
            String value = line.substring(line.indexOf('=') + 1).trim();
            value = value.replace(" ", "");

            if (value.endsWith("i")) {
                roots.add(parseComplex(value));
            } else {
                roots.add(new Root(
                    Double.parseDouble(value), 0.0
                ));
            }
        }

        return roots;
    }

    private Root parseComplex(String value) {
        String imaginaryPart = value.substring(0, value.length() - 1);

        // Handle i, -i, and values such as 2i.
        if (imaginaryPart.isEmpty() || imaginaryPart.equals("+")) {
            return new Root(0.0, 1.0);
        }

        if (imaginaryPart.equals("-")) {
            return new Root(0.0, -1.0);
        }

        // Find the separator between real and imaginary parts.
        int separator = -1;

        for (int i = 1; i < imaginaryPart.length(); i++) {
            char current = imaginaryPart.charAt(i);

            if (current == '+' || current == '-') {
                separator = i;
            }
        }

        if (separator == -1) {
            return new Root(
                0.0, Double.parseDouble(imaginaryPart)
            );
        }

        double real = Double.parseDouble(
            imaginaryPart.substring(0, separator)
        );

        String imaginaryText = imaginaryPart.substring(separator);

        double imaginary;

        if (imaginaryText.equals("+")) {
            imaginary = 1.0;
        } else if (imaginaryText.equals("-")) {
            imaginary = -1.0;
        } else {
            imaginary = Double.parseDouble(imaginaryText);
        }

        return new Root(real, imaginary);
    }

    /*
     * Compares roots without assuming that the solver
     * prints them in a particular order.
     */
    private void assertSameRoots(List<Root> expected, List<Root> actual) {
        assertEquals(
            expected.size(),
            actual.size(),
            "The number of printed roots should be unchanged"
        );

        List<Root> unmatched = new ArrayList<>(actual);

        for (Root expectedRoot : expected) {
            int matchIndex = -1;

            for (int i = 0; i < unmatched.size(); i++) {
                if (expectedRoot.approximatelyEquals(
                        unmatched.get(i), TOLERANCE)) {
                    matchIndex = i;
                    break;
                }
            }

            assertFalse(
                matchIndex == -1,
                "Expected root " + expectedRoot
                    + " was not found in " + actual
            );

            unmatched.remove(matchIndex);
        }
    }

    /*
     * Small helper class representing a complex number.
     * No external complex-number library is required.
     */
    private static class Root {
        private final double real;
        private final double imaginary;

        Root(double real, double imaginary) {
            this.real = real;
            this.imaginary = imaginary;
        }

        Root subtractReal(double value) {
            return new Root(real - value, imaginary);
        }

        Root negate() {
            return new Root(-real, -imaginary);
        }

        boolean approximatelyEquals(Root other, double tolerance) {
            return Math.abs(real - other.real) <= tolerance
                && Math.abs(imaginary - other.imaginary) <= tolerance;
        }

        @Override
        public String toString() {
            return real + " + " + imaginary + "i";
        }
    }
}