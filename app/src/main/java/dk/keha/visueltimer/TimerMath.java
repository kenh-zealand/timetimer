package dk.keha.visueltimer;

/** Pure timer arithmetic; elapsed time includes sleep and cannot jump with wall-clock changes. */
public final class TimerMath {
    private TimerMath() {}
    public static long remaining(long endElapsed, long nowElapsed) {
        return Math.max(0, endElapsed - nowElapsed);
    }
    public static int clampMinutes(int minutes) { return Math.max(1, Math.min(60, minutes)); }
    public static float fraction(long remaining, long duration) {
        return duration <= 0 ? 0 : Math.max(0f, Math.min(1f, (float) remaining / duration));
    }
}
