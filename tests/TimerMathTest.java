import dk.keha.visueltimer.TimerMath;
public class TimerMathTest {
    private static void check(boolean value) { if (!value) throw new AssertionError(); }
    public static void main(String[] args) {
        check(TimerMath.clampMinutes(0)==1); check(TimerMath.clampMinutes(61)==60);
        check(TimerMath.clampMinutes(1)==1); check(TimerMath.clampMinutes(60)==60);
        check(TimerMath.remaining(61000,1000)==60000);
        check(TimerMath.remaining(61000,31000)==30000);
        check(TimerMath.remaining(61000,62000)==0);
        check(TimerMath.fraction(30000,60000)==0.5f);
        check(TimerMath.fraction(3600000,3600000)==1f);
        check(TimerMath.fraction(0,60000)==0f);
        for (int minutes : new int[]{1, 28, 60}) {
            long duration = minutes * 60000L;
            check(TimerMath.fraction(duration, duration) == 1f);
            check(TimerMath.fraction(duration / 2, duration) == 0.5f);
            check(TimerMath.fraction(0, duration) == 0f);
        }
        // A paused timer keeps the remaining duration when restarted against a new clock.
        long paused = TimerMath.remaining(61000, 21000);
        check(paused == 40000);
        check(TimerMath.remaining(100000 + paused, 110000) == 30000);
        // Wall-clock recovery across boot, both before and after the deadline.
        check(TimerMath.remaining(1000000, 970000) == 30000);
        check(TimerMath.remaining(1000000, 1000001) == 0);
        check(TimerMath.fraction(70000, 60000) == 1f);
        check(TimerMath.fraction(-1000, 60000) == 0f);
        check(TimerMath.fraction(1, 0) == 0f);
        System.out.println("TimerMath: alle tests bestået");
    }
}
