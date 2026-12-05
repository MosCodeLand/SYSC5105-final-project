/*
 * AI USE LABEL: Written with Claude Code (Anthropic, model Claude Opus 5.5) on 2026-12-05.
 * Purpose: minimal stub of an Android framework class, needed only so the provided
 * DateHelper.java compiles and runs on a plain JVM (no Android SDK). Contains no test
 * inputs or expected outputs. Excluded from JaCoCo coverage and PIT mutation.
 */
package android.app;

import android.content.Context;
import android.widget.TimePicker;

/** Stub of android.app.TimePickerDialog. Stores the constructor arguments; show() does nothing visible. */
public class TimePickerDialog {

    /** Same signature as the Android callback interface. */
    public interface OnTimeSetListener {
        void onTimeSet(TimePicker view, int hourOfDay, int minute);
    }

    private final Context context;
    private final OnTimeSetListener listener;
    private final int hourOfDay;
    private final int minute;
    private final boolean is24HourView;
    private boolean showing;

    /** Same signature as the Android constructor. */
    public TimePickerDialog(Context context, OnTimeSetListener listener, int hourOfDay, int minute, boolean is24HourView) {
        this.context = context;
        this.listener = listener;
        this.hourOfDay = hourOfDay;
        this.minute = minute;
        this.is24HourView = is24HourView;
    }

    public void show() {
        showing = true;
    }

    public boolean isShowing() {
        return showing;
    }

    // Stub-only accessors (not in Android) so a caller can reach the listener DateHelper created.
    public Context getContext() { return context; }
    public OnTimeSetListener getOnTimeSetListener() { return listener; }
    public int getInitialHourOfDay() { return hourOfDay; }
    public int getInitialMinute() { return minute; }
    public boolean is24HourView() { return is24HourView; }
}
