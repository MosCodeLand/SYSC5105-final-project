import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class QuadraticCategoryPartitionImprovedTest {

    @Test
    @DisplayName("CP1 – Positive discriminant gives two distinct real roots")
    void cp01_positiveDiscriminantGivesDistinctRealRoots() throws Exception {
        assertEquals("x1 = -2\nx2 = -1", solveAndCapture(1.0, 3.0, 2.0));
    }

    @Test
    @DisplayName("CP2 – Zero discriminant gives one repeated real root")
    void cp02_zeroDiscriminantGivesRepeatedRoot() throws Exception {
        // Must be exactly one line – kills the “always print x2” mutant
        String result = solveAndCapture(1.0, 2.0, 1.0);
        assertEquals("x1 = -1", result);
        assertFalse(result.contains("x2"));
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
    @DisplayName("CP4 – Zero b produces pure imaginary roots (no leading 0)")
    void cp04_zeroBProducesPureImaginaryRoots() throws Exception {
        // Exact short form – kills the “always print real part” mutants
        assertEquals("x1 = i\nx2 = -i", solveAndCapture(1.0, 0.0, 1.0));
    }

    @Test
    @DisplayName("CP4b – Imaginary coefficient 1 is suppressed")
    void cp04b_unitImaginaryIsSuppressed() throws Exception {
        // Additional pure-imaginary case that forces imaginary.equals("1")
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

    @Test
    @DisplayName("CP10 – Integer roots are formatted without .0")
    void cp10_integerRootsHaveNoDecimal() throws Exception {
        // Forces the Math.floor(value) == value path and checks the short form
        String result = solveAndCapture(1.0, -3.0, 2.0);
        assertTrue(result.contains("x1 = 2"));
        assertTrue(result.contains("x2 = 1"));
        assertFalse(result.contains("2.0"));
        assertFalse(result.contains("1.0"));
    }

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