package org.example.date;

import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Explicit test frames: month length, leap century, format shape and invalid classes. */
public class CategoryPartitionTest {
    static Stream<Arguments> validFrames() {
        return Stream.of(
            Arguments.of("0001-01-01", "01/01/0001", "01/01/0001"),
            Arguments.of("9999-12-31", "31/12/9999", "12/31/9999"),
            Arguments.of("2026-11-09", "09/11/2026", "11/09/2026"),
            Arguments.of("2024-02-29", "29/02/2024", "02/29/2024"),
            Arguments.of("2000-02-29", "29/02/2000", "02/29/2000"),
            Arguments.of("1900-02-28", "28/02/1900", "02/28/1900"),
            Arguments.of("2025-02-28", "28/02/2025", "02/28/2025"),
            Arguments.of("2026-04-30", "30/04/2026", "04/30/2026"),
            Arguments.of("2026-01-31", "31/01/2026", "01/31/2026"),
            Arguments.of("2026-12-31", "31/12/2026", "12/31/2026")
        );
    }

    @ParameterizedTest @MethodSource("validFrames")
    void validCategoryFrames(String source, String dmy, String mdy) {
        assertEquals(dmy, DateConverter.convert(source, DateConverter.OutputFormat.DMY));
        assertEquals(mdy, DateConverter.convert(source, DateConverter.OutputFormat.MDY));
    }

    @ParameterizedTest @ValueSource(strings = {
        "0000-01-01", "2025-02-29", "1900-02-29", "2024-02-30",
        "2026-04-31", "2026-06-31", "2026-09-31", "2026-11-31",
        "2026-00-15", "2026-13-01", "2026-01-00", "2026-01-32",
        "2026-1-09", "2026-01-9", "26-01-09", "2026/01/09",
        "2026-01-09 ", " 2026-01-09", "abcd-01-09", "2026-01-0a",
        "", "2026-02-29extra"
    })
    void invalidCategoryFrames(String source) {
        assertThrows(IllegalArgumentException.class,
                () -> DateConverter.convert(source, DateConverter.OutputFormat.DMY));
    }

    @Test void nullsAndReverseFormatValidation() {
        assertThrows(IllegalArgumentException.class,
                () -> DateConverter.convert(null, DateConverter.OutputFormat.DMY));
        assertThrows(NullPointerException.class,
                () -> DateConverter.convert("2026-11-09", null));
        assertThrows(IllegalArgumentException.class,
                () -> DateConverter.reverse("31/02/2026", DateConverter.OutputFormat.DMY));
        assertThrows(IllegalArgumentException.class,
                () -> DateConverter.reverse("9/11/2026", DateConverter.OutputFormat.DMY));
        assertThrows(IllegalArgumentException.class,
                () -> DateConverter.reverse(null, DateConverter.OutputFormat.DMY));
        assertThrows(NullPointerException.class,
                () -> DateConverter.reverse("09/11/2026", null));
        assertThrows(IllegalArgumentException.class,
                () -> DateConverter.reverse("31/12/0000", DateConverter.OutputFormat.DMY));
    }
}
