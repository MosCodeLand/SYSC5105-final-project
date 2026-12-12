import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.Test;

class QuadraticCombinatorialImprovedTest {

    private static final String EXPECTED_EXCEPTION = "!NotEnoughPrecisionException!";

    private static final Map<String, String> EXPECTED_OUTPUTS = Map.ofEntries(
        Map.entry("-2,-2,0", EXPECTED_EXCEPTION),
        Map.entry("-1,0,0",  EXPECTED_EXCEPTION),
        Map.entry("1,2,-1",  "x1 = -2.414213562373095\nx2 = 0.4142135623730951\n"),
        Map.entry("-2,2,1",  "x1 = 1.3660254037844386\nx2 = -0.36602540378443865\n"),
        Map.entry("2,-2,-1", "x1 = 1.3660254037844386\nx2 = -0.36602540378443865\n"),
        Map.entry("-2,0,-1", "x1 = -0.7071067811865475i\nx2 = --0.7071067811865475i\n"),
        Map.entry("-1,-2,1", "x1 = -2.414213562373095\nx2 = 0.4142135623730951\n"),
        Map.entry("1,2,0",   EXPECTED_EXCEPTION),
        Map.entry("1,0,1",   "x1 = i\nx2 = -i\n"),                 // exact short form
        Map.entry("-1,2,-1", "x1 = 1\n"),                           // repeated root – single line
        Map.entry("2,0,1",   "x1 = 0.7071067811865475i\nx2 = -0.7071067811865475i\n"),
        Map.entry("2,2,0",   EXPECTED_EXCEPTION),
        Map.entry("1,-2,1",  "x1 = 1\n")                            // repeated root – single line
    );

    static Stream<Arguments> generatedPairwiseRows() throws Exception {
        List<String> lines = Files.readAllLines(
            Path.of("models", "quadratic-pairwise.tsv"),
            StandardCharsets.UTF_8
        );

        assertFalse(lines.isEmpty(), "PICT output must contain a header");
        assertEquals("Row\tA\tB\tC", lines.get(0));

        List<Arguments> rows = new ArrayList<>();

        for (int i = 1; i < lines.size(); i++) {
            String[] columns = lines.get(i).split("\\t");
            assertEquals(4, columns.length, "Malformed PICT row " + i);

            int rowNumber = Integer.parseInt(columns[0]);
            assertEquals(i, rowNumber, "PICT row numbers must be consecutive");

            String coefficients = columns[1] + "," + columns[2] + "," + columns[3];
            String expected = EXPECTED_OUTPUTS.get(coefficients);

            assertTrue(
                expected != null,
                "No hand-written oracle for PICT row " + rowNumber + ": " + coefficients
            );

            rows.add(Arguments.of(
                rowNumber,
                Double.parseDouble(columns[1]),
                Double.parseDouble(columns[2]),
                Double.parseDouble(columns[3]),
                expected
            ));
        }

        assertEquals(
            EXPECTED_OUTPUTS.size(),
            rows.size(),
            "Each generated row must have exactly one oracle and one test"
        );

        return rows.stream();
    }

    @ParameterizedTest(name = "{displayName} – PICT row {0}: a={1}, b={2}, c={3}")
    @MethodSource("generatedPairwiseRows")
    @DisplayName("Pairwise rows match their hand-written oracles")
    void generatedRowsMatchExpectedOutput(
            int row, double a, double b, double c, String expectedOutput) throws Exception {

        if (EXPECTED_EXCEPTION.equals(expectedOutput)) {
            assertThrows(
                NotEnoughPrecisionException.class,
                () -> Quadratic.solveQuadratic(a, b, c),
                "PICT row " + row
            );
            return;
        }

        String actual = solveAndCapture(a, b, c);
        assertEquals(expectedOutput, actual, "PICT row " + row);

        // Extra guards that kill specific surviving mutants
        if (!expectedOutput.contains("x2")) {
            // Repeated-root case: the second root line must be absent
            assertFalse(actual.contains("x2"),
                "Repeated root must not print an x2 line (row " + row + ")");
        }

        if (expectedOutput.contains("i") && !expectedOutput.contains("+") && !expectedOutput.contains("0.")) {
            // Pure-imaginary short form (i / -i)
            assertFalse(actual.contains("0 +") || actual.contains("0 -"),
                "Pure imaginary root must not contain a zero real part (row " + row + ")");
            assertFalse(actual.contains("1i") || actual.contains("1i"),
                "Unit imaginary coefficient must be suppressed (row " + row + ")");
        }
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
                     .replace("\r\n", "\n");
    }
}