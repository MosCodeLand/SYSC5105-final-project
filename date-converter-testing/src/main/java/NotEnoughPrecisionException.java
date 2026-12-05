/*
 * AI USE LABEL: Written with Claude Code (Anthropic, model Claude Opus 5.5) on 2026-12-05.
 * Purpose: missing class. The provided Quadratic.java throws and catches this exception,
 * but the original repository does not include it, so Quadratic.java cannot compile
 * without it. Contains no test inputs or expected outputs. Excluded from JaCoCo and PIT.
 */

/** Checked exception thrown by Quadratic when a computation loses precision. */
public class NotEnoughPrecisionException extends Exception {
    public NotEnoughPrecisionException() {
        super("Not enough precision");
    }
}
