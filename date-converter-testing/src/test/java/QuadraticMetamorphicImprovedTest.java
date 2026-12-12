import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
import org.junit.jupiter.api.Test;

class QuadraticMetamorphicImprovedTest {

    private static final double TOLERANCE = 1.0e-6;

    static Stream<Arguments> scalingSeeds() {
        return Stream.of(
            Arguments.of(1.0, -5.0, 6.0),   // two distinct real roots
            Arguments.of(1.0, -4.0, 4.0),   // repeated real root
            Arguments.of(1.0, -2.0, 2.0)    // complex roots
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

    // Extra seeds that specifically exercise pure-imaginary and integer-root paths
    static Stream<Arguments> pureImaginarySeeds() {
        return Stream.of(
            Arguments.of(1.0, 0.0, 1.0),    // roots = ±i
            Arguments.of(2.0, 0.0, 2.0)     // roots = ±i (scaled)
        );
    }

    static Stream<Arguments> integerRootSeeds() {
        return Stream.of(
            Arguments.of(1.0, -3.0, 2.0),   // roots 1 and 2
            Arguments.of(1.0, -5.0, 6.0)    // roots 2 and 3
        );
    }

    // MR1: Multiplying all coefficients by a positive nonzero constant preserves roots
    @ParameterizedTest
    @MethodSource("scalingSeeds")
    @DisplayName("MR1 – Coefficient scaling preserves roots")
    void coefficientScalingPreservesRoots(double a, double b, double c) throws Exception {
        double k = 3.0;
        List<Root> original = solveAndCapture(a, b, c);
        List<Root> scaled   = solveAndCapture(k * a, k * b, k * c);
        assertSameRoots(original, scaled);
    }

    // MR2: Variable translation shifts roots
    @ParameterizedTest
    @MethodSource("translationSeeds")
    @DisplayName("MR2 – Variable translation shifts roots")
    void variableTranslationShiftsRoots(double a, double b, double c) throws Exception {
        double h = 1.0;
        double ta = a;
        double tb = 2.0 * a * h + b;
        double tc = a * h * h + b * h + c;

        List<Root> original    = solveAndCapture(a, b, c);
        List<Root> transformed = solveAndCapture(ta, tb, tc);

        List<Root> expected = new ArrayList<>();
        for (Root r : original) {
            expected.add(r.subtractReal(h));
        }
        assertSameRoots(expected, transformed);
    }

    // MR3: Variable reflection negates roots
    @ParameterizedTest
    @MethodSource("reflectionSeeds")
    @DisplayName("MR3 – Variable reflection negates roots")
    void variableReflectionNegatesRoots(double a, double b, double c) throws Exception {
        List<Root> original  = solveAndCapture(a, b, c);
        List<Root> reflected = solveAndCapture(a, -b, c);

        List<Root> expected = new ArrayList<>();
        for (Root r : original) {
            expected.add(r.negate());
        }
        assertSameRoots(expected, reflected);
    }

    // MR4: Pure-imaginary roots never contain a zero real part or a leading “1”
    @ParameterizedTest
    @MethodSource("pureImaginarySeeds")
    @DisplayName("MR4 – Pure imaginary roots use the short form")
    void pureImaginaryUsesShortForm(double a, double b, double c) throws Exception {
        String output = captureRaw(a, b, c);
        assertFalse(output.contains("0 +") || output.contains("0 -"),
            "Pure imaginary root must not print a zero real part");
        assertFalse(output.contains("1i"),
            "Unit imaginary coefficient must be suppressed");
        assertTrue(output.contains("i") && output.contains("-i"),
            "Both positive and negative imaginary roots must appear");
    }

    // MR5: Integer roots are formatted without a trailing “.0”
    @ParameterizedTest
    @MethodSource("integerRootSeeds")
    @DisplayName("MR5 – Integer roots are formatted without .0")
    void integerRootsHaveNoDecimal(double a, double b, double c) throws Exception {
        String output = captureRaw(a, b, c);
        assertFalse(output.contains(".0"),
            "Integer roots must not be formatted with a trailing .0");
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private List<Root> solveAndCapture(double a, double b, double c) throws Exception {
        String result = captureRaw(a, b, c);
        assertFalse(result.isEmpty(), "Solver produced no output");
        return parseRoots(result);
    }

    private String captureRaw(double a, double b, double c) throws Exception {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
            Quadratic.solveQuadratic(a, b, c);
        } finally {
            System.setOut(originalOut);
        }
        return buffer.toString(StandardCharsets.UTF_8)
                     .replace("\r\n", "\n")
                     .trim();
    }

    private List<Root> parseRoots(String output) {
        List<Root> roots = new ArrayList<>();
        for (String line : output.split("\\R")) {
            String value = line.substring(line.indexOf('=') + 1).trim().replace(" ", "");
            if (value.endsWith("i")) {
                roots.add(parseComplex(value));
            } else {
                roots.add(new Root(Double.parseDouble(value), 0.0));
            }
        }
        return roots;
    }

    private Root parseComplex(String value) {
        String imagPart = value.substring(0, value.length() - 1);

        if (imagPart.isEmpty() || imagPart.equals("+")) {
            return new Root(0.0, 1.0);
        }
        if (imagPart.equals("-")) {
            return new Root(0.0, -1.0);
        }

        int separator = -1;
        for (int i = 1; i < imagPart.length(); i++) {
            char ch = imagPart.charAt(i);
            if (ch == '+' || ch == '-') {
                separator = i;
            }
        }

        if (separator == -1) {
            return new Root(0.0, Double.parseDouble(imagPart));
        }

        double real = Double.parseDouble(imagPart.substring(0, separator));
        String imagText = imagPart.substring(separator);

        double imag;
        if (imagText.equals("+")) {
            imag = 1.0;
        } else if (imagText.equals("-")) {
            imag = -1.0;
        } else {
            imag = Double.parseDouble(imagText);
        }
        return new Root(real, imag);
    }

    private void assertSameRoots(List<Root> expected, List<Root> actual) {
        assertEquals(expected.size(), actual.size(),
            "The number of printed roots should be unchanged");

        List<Root> unmatched = new ArrayList<>(actual);
        for (Root exp : expected) {
            int match = -1;
            for (int i = 0; i < unmatched.size(); i++) {
                if (exp.approximatelyEquals(unmatched.get(i), TOLERANCE)) {
                    match = i;
                    break;
                }
            }
            assertFalse(match == -1,
                "Expected root " + exp + " was not found in " + actual);
            unmatched.remove(match);
        }
    }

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