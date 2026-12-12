package com.fastaccess.tfl.helper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.fastaccess.tfl.helper.DateHelper.DateFormats;

class DateHelperMetamorphicImprovedTest {

    // -------------------------------------------------------------------------
    // Seed methods (copied from the original so @MethodSource can find them)
    // -------------------------------------------------------------------------

    static Stream<Arguments> dateSeeds() {
        return Stream.of(
            Arguments.of("2024-02-29"),
            Arguments.of("2024-06-15"),
            Arguments.of("2024-12-31")
        );
    }

    static Stream<Arguments> intervalSeeds() {
        return Stream.of(
            Arguments.of("2024-02-29, 10:00:00AM", "2024-03-02, 10:00:00AM"),
            Arguments.of("2024-06-15, 08:30:00AM", "2024-06-16, 08:30:00AM"),
            Arguments.of("2024-12-30, 11:15:00PM", "2024-12-31, 11:15:00PM")
        );
    }

    static Stream<Arguments> timestampSeeds() {
        return Stream.of(
            Arguments.of(Instant.parse("2024-02-29T12:34:00Z").toEpochMilli()),
            Arguments.of(Instant.parse("2024-06-15T08:30:00Z").toEpochMilli()),
            Arguments.of(Instant.parse("2024-12-31T23:15:00Z").toEpochMilli())
        );
    }

    // -------------------------------------------------------------------------
    // Metamorphic relations
    // -------------------------------------------------------------------------

    // MR1: Formatting a parsed date and parsing it again preserves the date-only timestamp.
    @ParameterizedTest
    @MethodSource("dateSeeds")
    @DisplayName("MR1 – Parse-format round-trip preserves the calendar date")
    void parseFormatRoundTripPreservesDate(String input) {
        long original = DateHelper.parseDate(input, DateFormats.D_YYYYMMDD);

        String slashDate = DateHelper.getDesiredFormat(DateFormats.S_DDMMYYYY, original);
        long reparsed    = DateHelper.parseDate(slashDate, DateFormats.S_DDMMYYYY);

        assertEquals(original, reparsed);
    }

    // MR2: For exact whole-day intervals, hours and minutes scale from the day difference.
    @ParameterizedTest
    @MethodSource("intervalSeeds")
    @DisplayName("MR2 – Date difference units scale consistently")
    void dateDifferenceUnitsScale(String earlier, String later) {
        long days    = DateHelper.getDaysBetweenTwoDate(
            earlier, later, DateFormats.D_YYYYMMDDHHMMSSA);
        long hours   = DateHelper.getHoursBetweenTwoDate(
            earlier, later, DateFormats.D_YYYYMMDDHHMMSSA);
        long minutes = DateHelper.getMinutesBetweenTwoDates(
            earlier, later, DateFormats.D_YYYYMMDDHHMMSSA);

        assertEquals(days * 24L, hours);
        assertEquals(hours * 60L, minutes);
    }

    // MR3: The long and string prettify overloads represent the same timestamp identically.
    @ParameterizedTest
    @MethodSource("timestampSeeds")
    @DisplayName("MR3 – Prettify overloads agree for the same timestamp")
    void prettifyOverloadsAgree(long timestamp) {
        assertEquals(
            DateHelper.prettifyDate(timestamp),
            DateHelper.prettifyDate(Long.toString(timestamp))
        );
    }

    // MR4: getDateFromDays(n) must differ from getDateFromDays(0) when n ≠ 0
    // (kills the VoidMethodCall mutant that removes the calendar.add call)
    @Test
    @DisplayName("MR4 – getDateFromDays offset is observable")
    void getDateFromDaysOffsetIsObservable() {
        String today     = DateHelper.getDateFromDays(0);
        String tomorrow  = DateHelper.getDateFromDays(1);
        String yesterday = DateHelper.getDateFromDays(-1);

        assertNotEquals(today, tomorrow);
        assertNotEquals(today, yesterday);
        assertNotEquals(tomorrow, yesterday);
    }
}