// AI USE LABEL: empty file created by Claude Code (Claude Opus 5.5) on 2026-12-05 (file name and class
// declaration only). Every test in this file is written by the student.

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

class QuadraticCombinatorialTest {

    private static final String EXPECTED_EXCEPTION = "!NotEnoughPrecisionException!";

    /**
     * Expected results keyed by the coefficient triple that appears in each PICT row.
     * Rows where c = 0 are expected to throw the precision exception.
     */
    private static final Map<String, String> EXPECTED_OUTPUTS = Map.ofEntries(
        Map.entry("-2,-2,0", EXPECTED_EXCEPTION),
        Map.entry("-1,0,0",  EXPECTED_EXCEPTION),
        Map.entry("1,2,-1",  "x1 = -2.414213562373095\nx2 = 0.4142135623730951\n"),
        Map.entry("-2,2,1",  "x1 = 1.3660254037844386\nx2 = -0.36602540378443865\n"),
        Map.entry("2,-2,-1", "x1 = 1.3660254037844386\nx2 = -0.36602540378443865\n"),
        Map.entry("-2,0,-1", "x1 = -0.7071067811865475i\nx2 = --0.7071067811865475i\n"),
        Map.entry("-1,-2,1", "x1 = -2.414213562373095\nx2 = 0.4142135623730951\n"),
        Map.entry("1,2,0",   EXPECTED_EXCEPTION),
        Map.entry("1,0,1",   "x1 = i\nx2 = -i\n"),
        Map.entry("-1,2,-1", "x1 = 1\n"),
        Map.entry("2,0,1",   "x1 = 0.7071067811865475i\nx2 = -0.7071067811865475i\n"),
        Map.entry("2,2,0",   EXPECTED_EXCEPTION),
        Map.entry("1,-2,1",  "x1 = 1\n")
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
                     .replace("\r\n", "\n");
    }
}