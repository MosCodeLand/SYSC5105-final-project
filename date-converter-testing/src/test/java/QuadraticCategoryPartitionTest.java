// AI USE LABEL: empty file created by Claude Code (Claude Opus 5.5) on 2026-12-05 (file name and class
// declaration only). Every test in this file is written by the student.

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class QuadraticCategoryPartitionTest {

    @Test
    @DisplayName("CP1 – Positive discriminant gives two distinct real roots")
    void cp01_positiveDiscriminantGivesDistinctRealRoots() throws Exception {
        assertEquals("x1 = -2\nx2 = -1", solveAndCapture(1.0, 3.0, 2.0));
    }

    @Test
    @DisplayName("CP2 – Zero discriminant gives one repeated real root")
    void cp02_zeroDiscriminantGivesRepeatedRoot() throws Exception {
        assertEquals("x1 = -1", solveAndCapture(1.0, 2.0, 1.0));
    }

    @Test
    @DisplayName("CP3 – Negative discriminant gives complex roots")
    void cp03_negativeDiscriminantGivesComplexRoots() throws Exception {
        assertEquals(
            "x1 = -0.5 + 0.5i\nx2 = -0.5 - 0.5i",
            solveAndCapture(1.0, 1.0, 0.5)
        );
    }

    @Test
    @DisplayName("CP4 – Zero b produces pure imaginary roots")
    void cp04_zeroBProducesPureImaginaryRoots() throws Exception {
        assertEquals("x1 = i\nx2 = -i", solveAndCapture(1.0, 0.0, 1.0));
    }

    @Test
    @DisplayName("CP5 – Negative a is supported")
    void cp05_negativeAProducesRealRoots() throws Exception {
        assertEquals("x1 = 2\nx2 = 1", solveAndCapture(-1.0, 3.0, -2.0));
    }

    @Test
    @DisplayName("CP6 – Negative b is supported")
    void cp06_negativeBProducesRealRoots() throws Exception {
        assertEquals("x1 = 2\nx2 = 1", solveAndCapture(1.0, -3.0, 2.0));
    }

    @Test
    @DisplayName("CP7 – Zero c reaches the precision-error path")
    void cp07_zeroCThrowsPrecisionException() {
        assertThrows(
            NotEnoughPrecisionException.class,
            () -> Quadratic.solveQuadratic(1.0, 2.0, 0.0)
        );
    }

    @Test
    @DisplayName("CP8 – Zero a is rejected")
    void cp08_zeroAThrowsPrecisionException() {
        assertThrows(
            NotEnoughPrecisionException.class,
            () -> Quadratic.solveQuadratic(0.0, 1.0, 1.0)
        );
    }

    @Test
    @DisplayName("CP9 – Small positive a is handled")
    void cp09_smallPositiveAProducesRealRoots() throws Exception {
        assertEquals("x1 = -4\nx2 = -2", solveAndCapture(0.5, 3.0, 4.0));
    }

    /**
     * Captures the solver's printed result and normalises platform line endings.
     * Quadratic uses println for some lines and literal newline characters for others.
     */
    private String solveAndCapture(double a, double b, double c) throws Exception {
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
}
