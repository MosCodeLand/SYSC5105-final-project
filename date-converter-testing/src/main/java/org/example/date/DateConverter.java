package org.example.date;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Objects;
import java.util.regex.Pattern;

/** Strict date conversion for four-digit CE years (0001 through 9999). */
public final class DateConverter {
    private static final Pattern ISO_SHAPE = Pattern.compile("[0-9]{4}-[0-9]{2}-[0-9]{2}");
    private static final Pattern DMY_SHAPE = Pattern.compile("[0-9]{2}/[0-9]{2}/[0-9]{4}");
    private static final DateTimeFormatter ISO = DateTimeFormatter.ofPattern("uuuu-MM-dd")
            .withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter DMY = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter MDY = DateTimeFormatter.ofPattern("MM/dd/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    private DateConverter() { }

    public enum OutputFormat { DMY, MDY }

    /** Converts YYYY-MM-DD to DD/MM/YYYY or MM/DD/YYYY. */
    public static String convert(String isoDate, OutputFormat format) {
        Objects.requireNonNull(format, "format");
        return parseIso(isoDate).format(format == OutputFormat.DMY ? DMY : MDY);
    }

    /** Parses formatted input back to canonical YYYY-MM-DD (for round-trip testing). */
    public static String reverse(String formattedDate, OutputFormat format) {
        Objects.requireNonNull(format, "format");
        if (formattedDate == null || !DMY_SHAPE.matcher(formattedDate).matches()) {
            throw new IllegalArgumentException("Expected two-digit day/month and four-digit year with slashes");
        }
        try {
            LocalDate parsed = LocalDate.parse(formattedDate,
                    format == OutputFormat.DMY ? DMY : MDY);
            requireYearRange(parsed);
            return parsed.format(ISO);
        } catch (DateTimeException exception) {
            throw new IllegalArgumentException("Invalid calendar date", exception);
        }
    }

    private static LocalDate parseIso(String value) {
        if (value == null || !ISO_SHAPE.matcher(value).matches()) {
            throw new IllegalArgumentException("Expected YYYY-MM-DD");
        }
        try {
            LocalDate parsed = LocalDate.parse(value, ISO);
            requireYearRange(parsed);
            return parsed;
        } catch (DateTimeException exception) {
            throw new IllegalArgumentException("Invalid calendar date", exception);
        }
    }

    private static void requireYearRange(LocalDate date) {
        if (date.getYear() < 1 || date.getYear() > 9999) {
            throw new IllegalArgumentException("Year must be 0001..9999");
        }
    }
}
