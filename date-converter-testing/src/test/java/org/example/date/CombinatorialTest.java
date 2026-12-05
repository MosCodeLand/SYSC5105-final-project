package org.example.date;

import static org.junit.jupiter.api.Assertions.*;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Deterministic greedy pairwise covering array over year/month/day/format. */
public class CombinatorialTest {
    private record Case(int year, int month, int day, DateConverter.OutputFormat format) {
        String input() { return "%04d-%02d-%02d".formatted(year, month, day); }
    }
    private static final int[] YEARS = {1900, 2000, 2023, 2024};
    private static final int[] MONTHS = {0, 1, 2, 4, 12, 13};
    private static final int[] DAYS = {0, 1, 28, 29, 30, 31, 32};

    private static Set<String> pairs(Case c) {
        String[] values = {Integer.toString(c.year), Integer.toString(c.month),
                Integer.toString(c.day), c.format.name()};
        Set<String> result = new HashSet<>();
        for (int i = 0; i < values.length; i++) {
            for (int j = i + 1; j < values.length; j++) {
                result.add(i + ":" + values[i] + "|" + j + ":" + values[j]);
            }
        }
        return result;
    }

    static List<Case> coveringArray() {
        List<Case> candidates = new ArrayList<>();
        Set<String> uncovered = new HashSet<>();
        for (int year : YEARS) for (int month : MONTHS) for (int day : DAYS)
            for (DateConverter.OutputFormat format : DateConverter.OutputFormat.values()) {
                Case c = new Case(year, month, day, format);
                candidates.add(c);
                uncovered.addAll(pairs(c));
            }
        List<Case> chosen = new ArrayList<>();
        while (!uncovered.isEmpty()) {
            Case best = null;
            int bestGain = 0;
            for (Case candidate : candidates) {
                int gain = 0;
                for (String pair : pairs(candidate)) if (uncovered.contains(pair)) gain++;
                if (gain > bestGain) { bestGain = gain; best = candidate; }
            }
            assertNotNull(best, "No candidate covers a remaining pair");
            chosen.add(best);
            uncovered.removeAll(pairs(best));
            candidates.remove(best);
        }
        return chosen;
    }

    @Test
    void pairwiseGeneratedCasesAgreeWithIndependentCalendarOracle() {
        List<Case> cases = coveringArray();
        assertTrue(cases.size() < YEARS.length * MONTHS.length * DAYS.length * 2);
        for (Case c : cases) {
            String iso = c.input();
            try {
                LocalDate reference = LocalDate.of(c.year, c.month, c.day);
                String pattern = c.format == DateConverter.OutputFormat.DMY ? "dd/MM/uuuu" : "MM/dd/uuuu";
                String expected = reference.format(DateTimeFormatter.ofPattern(pattern));
                assertEquals(expected, DateConverter.convert(iso, c.format), iso);
            } catch (DateTimeException invalid) {
                assertThrows(IllegalArgumentException.class,
                        () -> DateConverter.convert(iso, c.format), iso);
            }
        }
        System.out.println("Combinatorial generated cases: " + cases.size());
    }
}
