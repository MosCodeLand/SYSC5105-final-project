/*
 * AI USE LABEL: Written with Claude Code (Anthropic, model Claude Opus 5.5) on 2026-12-05.
 * Purpose: minimal stub of an Android framework class, needed only so the provided
 * DateHelper.java compiles and runs on a plain JVM (no Android SDK). Contains no test
 * inputs or expected outputs. Excluded from JaCoCo coverage and PIT mutation.
 */
package android.app;

import android.content.Context;
import android.widget.DatePicker;

/** Stub of android.app.DatePickerDialog. Stores the constructor arguments; show() does nothing visible. */
public class DatePickerDialog {

    /** Same signature as the Android callback interface. */
    public interface OnDateSetListener {
        void onDateSet(DatePicker view, int year, int month, int dayOfMonth);
    }

    private final Context context;
    private final OnDateSetListener listener;
    private final int year;
    private final int month;
    private final int dayOfMonth;
    private boolean showing;

    /** Same signature as the Android constructor. */
    public DatePickerDialog(Context context, OnDateSetListener listener, int year, int month, int dayOfMonth) {
        this.context = context;
        this.listener = listener;
        this.year = year;
        this.month = month;
        this.dayOfMonth = dayOfMonth;
    }

    public void show() {
        showing = true;
    }

    public boolean isShowing() {
        return showing;
    }

    // Stub-only accessors (not in Android) so a caller can reach the listener DateHelper created.
    public Context getContext() { return context; }
    public OnDateSetListener getOnDateSetListener() { return listener; }
    public int getInitialYear() { return year; }
    public int getInitialMonth() { return month; }
    public int getInitialDayOfMonth() { return dayOfMonth; }
}
