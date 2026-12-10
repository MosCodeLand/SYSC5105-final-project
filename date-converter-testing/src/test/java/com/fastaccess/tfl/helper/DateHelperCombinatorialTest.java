// AI USE LABEL: empty file created by Claude Code (Claude Opus 5.5) on 2026-12-05 (file name and class
// declaration only). Every test in this file is written by the student.
package com.fastaccess.tfl.helper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.fastaccess.tfl.helper.DateHelper.DateFormats;

class DateHelperCombinatorialTest {

    private static final Map<String, String> EXPECTED_OUTPUTS = Map.ofEntries(
        Map.entry("LeapDay,Iso",       "2024-02-29"),
        Map.entry("LeapDay,Slash",     "29/02/2024"),
        Map.entry("LeapDay,MonthName", "29-Feb-2024"),
        Map.entry("YearEnd,Iso",       "2024-12-31"),
        Map.entry("YearEnd,Slash",     "31/12/2024"),
        Map.entry("YearEnd,MonthName", "31-Dec-2024"),
        Map.entry("MidYear,Iso",       "2024-06-15"),
        Map.entry("MidYear,Slash",     "15/06/2024"),
        Map.entry("MidYear,MonthName", "15-Jun-2024")
    );

    static Stream<Arguments> generatedPairwiseRows() throws Exception {
        var lines = Files.readAllLines(
            Path.of("models", "datehelper-pairwise.tsv"),
            StandardCharsets.UTF_8
        );

        assertFalse(lines.isEmpty(), "PICT output must contain a header");
        assertEquals("Row\tDateCase\tInputFormat\tOutputFormat", lines.get(0));

        var rows = new ArrayList<Arguments>();

        for (int i = 1; i < lines.size(); i++) {
            String[] columns = lines.get(i).split("\\t");
            assertEquals(4, columns.length, "Malformed PICT row " + i);

            int rowNumber = Integer.parseInt(columns[0]);
            assertEquals(i, rowNumber, "PICT row numbers must be consecutive");

            String expected = EXPECTED_OUTPUTS.get(columns[1] + "," + columns[3]);
            assertTrue(expected != null, "No oracle for PICT row " + rowNumber);

            rows.add(Arguments.of(
                rowNumber,
                columns[1],   // dateCase
                columns[2],   // inputFormat
                columns[3],   // outputFormat
                expected
            ));
        }

        assertEquals(9, rows.size(), "Each generated row must have one test");
        return rows.stream();
    }

    @ParameterizedTest(name = "DateHelper pairwise row {0}: {1}, {2} → {3}")
    @MethodSource("generatedPairwiseRows")
    @DisplayName("Pairwise date conversion rows match their hand-written oracles")
    void generatedRowConvertsDate(
            int row,
            String dateCase,
            String inputFormat,
            String outputFormat,
            String expected) {

        String input = dateText(dateCase, inputFormat);

        DateFormats sourceFormat = inputFormat.equals("Iso")
            ? DateFormats.D_YYYYMMDD
            : DateFormats.S_DDMMYYYY;

        DateFormats targetFormat = switch (outputFormat) {
            case "Iso"       -> DateFormats.D_YYYYMMDD;
            case "Slash"     -> DateFormats.S_DDMMYYYY;
            case "MonthName" -> DateFormats.D_DDMMYYYY_N;
            default -> throw new AssertionError(
                "Unknown PICT output format at row " + row
            );
        };

        long timestamp = DateHelper.parseDate(input, sourceFormat);
        assertEquals(
            expected,
            DateHelper.getDesiredFormat(targetFormat, timestamp),
            "PICT row " + row
        );
    }

    private String dateText(String dateCase, String inputFormat) {
        return switch (dateCase + "," + inputFormat) {
            case "LeapDay,Iso"   -> "2024-02-29";
            case "LeapDay,Slash" -> "29/02/2024";
            case "YearEnd,Iso"   -> "2024-12-31";
            case "YearEnd,Slash" -> "31/12/2024";
            case "MidYear,Iso"   -> "2024-06-15";
            case "MidYear,Slash" -> "15/06/2024";
            default -> throw new IllegalArgumentException(
                "Unknown PICT input choice: " + dateCase + "," + inputFormat
            );
        };
    }
}