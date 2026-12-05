/*
 * AI USE LABEL: Written with Claude Code (Anthropic, model Claude Opus 5.5) on 2026-12-05.
 * Purpose: minimal stub of an Android framework class, needed only so the provided
 * DateHelper.java compiles and runs on a plain JVM (no Android SDK). Contains no test
 * inputs or expected outputs. Excluded from JaCoCo coverage and PIT mutation.
 */
package android.widget;

/** Stub of android.widget.EditText that keeps the text in memory. */
public class EditText {
    private CharSequence text = "";

    /** Same name as android.widget.TextView#setText(CharSequence). */
    public void setText(CharSequence text) {
        this.text = text;
    }

    /** Android returns an Editable; DateHelper only calls toString() on it. */
    public CharSequence getText() {
        return text;
    }
}
