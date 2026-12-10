// AI USE LABEL: empty file created by Claude Code (Claude Opus 5.5) on 2026-12-05 (file name and class
// declaration only). Every test in this file is written by the student.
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

class DateHelperCategoryPartitionTest {

    private static final long LEAP_DAY_MIDDAY = Instant.parse("2024-02-29T12:34:00Z").toEpochMilli();
    private static final long LEAP_DAY_START  = Instant.parse("2024-02-29T00:00:00Z").toEpochMilli();

    @Test
    @DisplayName("DHCP1 – Parse an ISO leap day")
    void dhcp01_parseIsoLeapDay() {
        assertEquals(LEAP_DAY_START, DateHelper.parseDate("2024-02-29", DateFormats.D_YYYYMMDD));
    }

    @Test
    @DisplayName("DHCP2 – Parse a slash-formatted leap day")
    void dhcp02_parseSlashLeapDay() {
        assertEquals(LEAP_DAY_START, DateHelper.getDateOnly("29/02/2024"));
    }

    @Test
    @DisplayName("DHCP3 – Format a timestamp as a date")
    void dhcp03_formatDateOnly() {
        assertEquals("29/02/2024", DateHelper.getDateOnly(LEAP_DAY_MIDDAY));
    }

    @Test
    @DisplayName("DHCP4 – Format a timestamp as date and time")
    void dhcp04_formatDateAndTime() {
        assertEquals("29/02/2024, 12:34 PM", DateHelper.getDateAndTime(LEAP_DAY_MIDDAY));
    }

    @Test
    @DisplayName("DHCP5 – Format a timestamp as time")
    void dhcp05_formatTimeOnly() {
        assertEquals("12:34 PM", DateHelper.getTimeOnly(LEAP_DAY_MIDDAY));
    }

    @Test
    @DisplayName("DHCP6 – String date-and-time overload rejects a String formatter input")
    void dhcp06_dateAndTimeStringThrows() {
        assertThrows(
            IllegalArgumentException.class,
            () -> DateHelper.getDateAndTime("29/02/2024, 12:34 PM")
        );
    }

    @Test
    @DisplayName("DHCP7 – Invalid date-only text returns the fallback timestamp")
    void dhcp07_invalidDateOnlyReturnsZero() {
        assertEquals(0L, withQuietStderr(() -> DateHelper.getDateOnly("not-a-date")));
    }

    @Test
    @DisplayName("DHCP8 – Invalid formatted date returns the fallback timestamp")
    void dhcp08_invalidFormattedDateReturnsZero() {
        assertEquals(0L, withQuietStderr(
            () -> DateHelper.parseDate("not-a-date", DateFormats.D_YYYYMMDD)
        ));
    }

    @Test
    @DisplayName("DHCP9 – Any-format parser recognises a supported date")
    void dhcp09_parseAnyDateRecognisesIsoDate() {
        assertNotEquals(0L, withQuietStderr(() -> DateHelper.parseAnyDate("2024-02-29")));
    }

    @Test
    @DisplayName("DHCP10 – Day difference preserves argument order")
    void dhcp10_dayDifferenceIsSigned() {
        assertEquals(
            -2L,
            DateHelper.getDaysBetweenTwoDate(
                "2024-02-29", "2024-03-02", DateFormats.D_YYYYMMDD
            )
        );
    }

    @Test
    @DisplayName("DHCP11 – Hour difference handles a two-day interval")
    void dhcp11_hourDifferenceHandlesTwoDays() {
        assertEquals(
            -48L,
            DateHelper.getHoursBetweenTwoDate(
                "2024-02-29, 10:00:00AM",
                "2024-03-02, 10:00:00AM",
                DateFormats.D_YYYYMMDDHHMMSSA
            )
        );
    }

    @Test
    @DisplayName("DHCP12 – Minute difference handles a two-day interval")
    void dhcp12_minuteDifferenceHandlesTwoDays() {
        assertEquals(
            -2880L,
            DateHelper.getMinutesBetweenTwoDates(
                "2024-02-29, 10:00:00AM",
                "2024-03-02, 10:00:00AM",
                DateFormats.D_YYYYMMDDHHMMSSA
            )
        );
    }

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
    @DisplayName("DHCP14 – Current-clock formatters use their expected shapes")
    void dhcp14_currentClockFormattersUseExpectedShapes() {
        assertTrue(DateHelper.getDesiredFormat(DateFormats.D_YYYYMMDD)
            .matches("\\d{4}-\\d{2}-\\d{2}"));
        assertTrue(DateHelper.getDateFromDays(0)
            .matches("\\d{2}-[A-Z][a-z]{2}-\\d{2}"));
    }

    @Test
    @DisplayName("DHCP15 – Prettify overloads agree for today and a prior day")
    void dhcp15_prettifyOverloadsAgree() {
        long now = System.currentTimeMillis();

        Calendar priorDay = Calendar.getInstance();
        priorDay.setTimeInMillis(now);
        priorDay.add(Calendar.DAY_OF_MONTH, -1);

        assertEquals(
            DateHelper.prettifyDate(now),
            DateHelper.prettifyDate(Long.toString(now))
        );
        assertEquals(
            DateHelper.prettifyDate(priorDay.getTimeInMillis()),
            DateHelper.prettifyDate(Long.toString(priorDay.getTimeInMillis()))
        );
    }

    @Test
    @DisplayName("DHCP16 – Date picker writes selected date without time")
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
    @DisplayName("DHCP17 – Date picker with time writes selected date")
    void dhcp17_datePickerWithTimeWritesDate() {
        EditText text = new EditText();
        DatePickerDialog dialog = DateHelper.datePickerDialog(
            new Context(), text, true, DateFormats.S_DDMMYYYY
        );

        dialog.getOnDateSetListener()
              .onDateSet(new DatePicker(), 2024, Calendar.FEBRUARY, 29);

        assertEquals("29/02/2024", text.getText().toString());
    }

    @Test
    @DisplayName("DHCP18 – Shown time picker replaces text")
    void dhcp18_timePickerReplacesText() {
        EditText text = new EditText();
        text.setText("old date");

        TimePickerDialog dialog = DateHelper.timePickerDialog(
            new Context(), text, false
        );
        Calendar selected = selectedTime(14, 5);

        dialog.getOnTimeSetListener()
              .onTimeSet(new TimePicker(), 14, 5);

        assertEquals(
            DateHelper.getDesiredFormat(DateFormats.HHMMA, selected.getTimeInMillis()),
            text.getText().toString()
        );
    }

    @Test
    @DisplayName("DHCP19 – Shown time picker appends text")
    void dhcp19_timePickerAppendsText() {
        EditText text = new EditText();
        text.setText("29/02/2024");

        TimePickerDialog dialog = DateHelper.timePickerDialog(
            new Context(), text, true
        );
        Calendar selected = selectedTime(14, 5);

        dialog.getOnTimeSetListener()
              .onTimeSet(new TimePicker(), 14, 5);

        assertEquals(
            "29/02/2024, " + DateHelper.getDesiredFormat(
                DateFormats.HHMMA, selected.getTimeInMillis()
            ),
            text.getText().toString()
        );
    }

    @Test
    @DisplayName("DHCP20 – Hidden time picker leaves text unchanged")
    void dhcp20_hiddenTimePickerLeavesTextUnchanged() {
        EditText text = new EditText();
        text.setText("29/02/2024");

        TimePickerDialog dialog = DateHelper.timePickerDialog(
            new Context(), text, true
        );
        TimePicker view = new TimePicker();
        view.setShown(false);

        dialog.getOnTimeSetListener()
              .onTimeSet(view, 14, 5);

        assertEquals("29/02/2024", text.getText().toString());
    }

    @Test
    @DisplayName("DHCP21 – Same-date day difference is zero")
    void dhcp21_sameDateDayDifferenceIsZero() {
        assertEquals(
            0L,
            DateHelper.getDaysBetweenTwoDate(
                "2024-02-29", "2024-02-29", DateFormats.D_YYYYMMDD
            )
        );
    }

    @Test
    @DisplayName("DHCP22 – Same-date minute difference is zero")
    void dhcp22_sameDateMinuteDifferenceIsZero() {
        assertEquals(
            0L,
            DateHelper.getMinutesBetweenTwoDates(
                "2024-02-29, 10:00:00AM",
                "2024-02-29, 10:00:00AM",
                DateFormats.D_YYYYMMDDHHMMSSA
            )
        );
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
