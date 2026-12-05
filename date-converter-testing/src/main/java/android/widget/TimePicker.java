/*
 * AI USE LABEL: Written with Claude Code (Anthropic, model Claude Opus 5.5) on 2026-12-05.
 * Purpose: minimal stub of an Android framework class, needed only so the provided
 * DateHelper.java compiles and runs on a plain JVM (no Android SDK). Contains no test
 * inputs or expected outputs. Excluded from JaCoCo coverage and PIT mutation.
 */
package android.widget;

/** Stub of android.widget.TimePicker. DateHelper calls isShown() on it. */
public class TimePicker {
    private boolean shown = true;

    /** Same signature as android.view.View#isShown(). */
    public boolean isShown() {
        return shown;
    }

    /** Stub-only setter (not in Android) so a caller can control isShown(). */
    public void setShown(boolean shown) {
        this.shown = shown;
    }
}
