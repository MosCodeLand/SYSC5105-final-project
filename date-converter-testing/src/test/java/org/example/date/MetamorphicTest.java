package org.example.date;

import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import org.junit.jupiter.api.Test;

/** MRs: roundtrip identity, day/month components and cross-format consistency. */
public class MetamorphicTest {
    @Test void roundTripAndComponentReordering() {
        DateTimeFormatter iso = DateTimeFormatter.ofPattern("uuuu-MM-dd");
        int count = 0;
        for (int year : new int[] {1, 1900, 2000, 2024, 2025, 2026, 9999}) {
            for (int month = 1; month <= 12; month++) {
                LocalDate first = LocalDate.of(year, month, 1);
                LocalDate last = first.withDayOfMonth(first.lengthOfMonth());
                for (LocalDate day : new LocalDate[] {first, last}) {
                    String original = day.format(iso);
                    String dmy = DateConverter.convert(original, DateConverter.OutputFormat.DMY);
                    String mdy = DateConverter.convert(original, DateConverter.OutputFormat.MDY);
                    // MR1: inverse transform recovers the source for either format.
                    assertEquals(original, DateConverter.reverse(dmy, DateConverter.OutputFormat.DMY));
                    assertEquals(original, DateConverter.reverse(mdy, DateConverter.OutputFormat.MDY));
                    // MR2: DD/MM/YYYY and MM/DD/YYYY swap only the first two components.
                    String[] d = dmy.split("/");
                    String[] m = mdy.split("/");
                    assertEquals(d[0], m[1]);
                    assertEquals(d[1], m[0]);
                    assertEquals(d[2], m[2]);
                    // MR3: canonical year-month-day components are unchanged by formatting.
                    String[] s = original.split("-");
                    assertEquals(s[0], d[2]);
                    assertEquals(s[1], d[1]);
                    assertEquals(s[2], d[0]);
                    count++;
                }
            }
        }
        System.out.println("Metamorphic seed inputs: " + count);
    }
}
