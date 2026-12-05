/*
 * AI USE LABEL: Written with Claude Code (Anthropic, model Claude Opus 5.5) on 2026-12-05.
 * Purpose: minimal stub of an Android framework class, needed only so the provided
 * DateHelper.java compiles and runs on a plain JVM (no Android SDK). Contains no test
 * inputs or expected outputs. Excluded from JaCoCo coverage and PIT mutation.
 */
package android.text.format;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/** Stub of android.text.format.DateUtils with the one method DateHelper uses. */
public final class DateUtils {
    private DateUtils() {
    }

    /**
     * Same contract as Android: true if the given epoch-millisecond time falls on the
     * current calendar day in the JVM default time zone.
     */
    public static boolean isToday(long when) {
        ZoneId zone = ZoneId.systemDefault();
        return Instant.ofEpochMilli(when).atZone(zone).toLocalDate().equals(LocalDate.now(zone));
    }
}
