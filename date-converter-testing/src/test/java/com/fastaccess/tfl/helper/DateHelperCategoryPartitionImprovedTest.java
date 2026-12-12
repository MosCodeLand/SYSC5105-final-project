package com.fastaccess.tfl.helper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TimePicker;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.Instant;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;


import com.fastaccess.tfl.helper.DateHelper.DateFormats;

class DateHelperCategoryPartitionImprovedTest {

    private static final long LEAP_DAY_MIDDAY = Instant.parse("2024-02-29T12:34:00Z").toEpochMilli();
    private static final long LEAP_DAY_START  = Instant.parse("2024-02-29T00:00:00Z").toEpochMilli();

    // ----- existing DHCP1–DHCP12 remain unchanged -----

    @Test
    @DisplayName("DHCP13 – Current date and tomorrow use the expected date shape")
    void dhcp13_clockDateMethodsUseExpectedShape() {
        String today    = DateHelper.getToday();
        String tomorrow = DateHelper.getTomorrow();

        assertTrue(today.matches("\\d{2}/\\d{2}/\\d{4}"));
        assertTrue(DateHelper.getTodayWithTime()
            .matches("\\d{2}/\\d{2}/\\d{4} \\d{2}:\\d{2}:\\d{2}"));

        Calendar expectedTomorrow = Calendar.getInstance(
            TimeZone.getTimeZone("UTC"), Locale.US
        );
        expectedTomorrow.setTimeInMillis(DateHelper.getDateOnly(today));
        expectedTomorrow.add(Calendar.DAY_OF_MONTH, 1);

        assertEquals(
            DateHelper.getDateOnly(expectedTomorrow.getTimeInMillis()),
            tomorrow
        );
    }

    @Test
    @DisplayName("DHCP14 – getDateFromDays respects the offset (kills missing add)")
    void dhcp14_getDateFromDaysRespectsOffset() {
        // Zero offset – shape check
        assertTrue(DateHelper.getDateFromDays(0)
            .matches("\\d{2}-[A-Z][a-z]{2}-\\d{2}"));

        // Non-zero offset – must differ from today (kills the VoidMethodCall mutant)
        String today = DateHelper.getDateFromDays(0);
        String tomorrow = DateHelper.getDateFromDays(1);
        String yesterday = DateHelper.getDateFromDays(-1);
        assertNotEquals(today, tomorrow);
        assertNotEquals(today, yesterday);
        assertNotEquals(tomorrow, yesterday);
    }

    @Test
    @DisplayName("DHCP15 – Prettify overloads agree and today uses short form")
    void dhcp15_prettifyOverloadsAndTodayFormat() {
        long now = System.currentTimeMillis();

        // Overload agreement
        assertEquals(
            DateHelper.prettifyDate(now),
            DateHelper.prettifyDate(Long.toString(now))
        );

        // Today should use the short “hh:mm a” style (kills isToday forced-false)
        String prettifiedToday = DateHelper.prettifyDate(now);
        assertTrue(
            prettifiedToday.matches("\\d{1,2}:\\d{2} [AP]M") ||
            prettifiedToday.toLowerCase().contains("am") ||
            prettifiedToday.toLowerCase().contains("pm"),
            "Today should be prettified with a time-only pattern"
        );

        // A clearly non-today timestamp must use the longer form
        long past = Instant.parse("2020-01-15T10:00:00Z").toEpochMilli();
        String prettifiedPast = DateHelper.prettifyDate(past);
        assertTrue(
            prettifiedPast.length() > prettifiedToday.length() ||
            prettifiedPast.matches(".*\\d{1,2} [A-Z][a-z]{2}.*"),
            "Non-today dates should contain a day/month component"
        );
    }

    @Test
    @DisplayName("DHCP16 – Date picker without time writes only the date")
    void dhcp16_datePickerWithoutTimeWritesDate() {
        EditText text = new EditText();
        DatePickerDialog dialog = DateHelper.datePickerDialog(
            new Context(), text, false, DateFormats.S_DDMMYYYY
        );
        dialog.getOnDateSetListener()
              .onDateSet(new DatePicker(), 2024, Calendar.FEBRUARY, 29);
        assertEquals("29/02/2024", text.getText().toString());
        assertFalse(dialog.isShowing());
    }

    @Test
    @DisplayName("DHCP17 – Date picker with time writes the date (time path taken)")
    void dhcp17_datePickerWithTimeWritesDate() {
        EditText text = new EditText();
        DatePickerDialog dialog = DateHelper.datePickerDialog(
            new Context(), text, true, DateFormats.S_DDMMYYYY
        );
        dialog.getOnDateSetListener()
              .onDateSet(new DatePicker(), 2024, Calendar.FEBRUARY, 29);
        assertEquals("29/02/2024", text.getText().toString());
        
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static Calendar selectedTime(int hour, int minute) {
        Calendar selected = Calendar.getInstance();
        selected.set(Calendar.HOUR_OF_DAY, hour);
        selected.set(Calendar.MINUTE, minute);
        selected.set(Calendar.SECOND, 0);
        selected.set(Calendar.MILLISECOND, 0);
        return selected;
    }

    private static long withQuietStderr(LongCall action) {
        PrintStream originalErr = System.err;
        try (PrintStream ignored = new PrintStream(new ByteArrayOutputStream())) {
            System.setErr(ignored);
            return action.run();
        } finally {
            System.setErr(originalErr);
        }
    }

    @FunctionalInterface
    private interface LongCall {
        long run();
    }
}