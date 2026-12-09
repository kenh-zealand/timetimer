package dk.keha.visueltimer;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.Vibrator;

/** All mutations run on the main thread, including broadcast receivers. */
final class TimerStore {
    private final Context c;
    private final SharedPreferences p;
    TimerStore(Context context) { c = context.getApplicationContext(); p = c.getSharedPreferences("timer", Context.MODE_PRIVATE); }
    int minutes() { return p.getInt("minutes", 5); }
    boolean vibrationEnabled() { return p.getBoolean("vibrationEnabled", true); }
    void setVibrationEnabled(boolean enabled) { p.edit().putBoolean("vibrationEnabled", enabled).apply(); }
    boolean running() { return p.getBoolean("running", false); }
    long duration() { return p.getLong("duration", minutes() * 60000L); }
    long remaining() { return running() ? TimerMath.remaining(p.getLong("end", 0), SystemClock.elapsedRealtime()) : p.getLong("remaining", minutes() * 60000L); }
    void choose(int m) { if (running()) return; m = TimerMath.clampMinutes(m); cancel(); p.edit().putInt("minutes", m).putLong("duration", m*60000L).putLong("remaining", m*60000L).apply(); }
    boolean start() {
        if (running()) return true;
        long rem = remaining(); if (rem <= 0) rem = minutes()*60000L;
        long end = SystemClock.elapsedRealtime()+rem;
        p.edit().putBoolean("running", true).putLong("end", end).putLong("wallEnd", System.currentTimeMillis()+rem).putLong("remaining", rem).commit();
        if (schedule(end)) return true;
        p.edit().putBoolean("running", false).putLong("remaining", rem).commit();
        return false;
    }
    void pause() { if (!running()) return; long rem = remaining(); if (rem == 0) { finish(); return; } cancel(); p.edit().putBoolean("running", false).putLong("remaining", rem).commit(); }
    void reset() { cancel(); p.edit().putBoolean("running", false).putLong("remaining", minutes()*60000L).putLong("duration", minutes()*60000L).commit(); }
    private PendingIntent intent() { return PendingIntent.getBroadcast(c, 0, new Intent(c, AlarmReceiver.class), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE); }
    private void cancel() { ((AlarmManager)c.getSystemService(Context.ALARM_SERVICE)).cancel(intent()); }
    private boolean schedule(long end) {
        try {
            ((AlarmManager)c.getSystemService(Context.ALARM_SERVICE)).setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, end, intent());
            return true;
        } catch (SecurityException denied) {
            // Permission may have been revoked since the UI checked it.
            return false;
        }
    }
    void finish() {
        if (!running() || remaining() > 0) return;
        // Commit first so a second receiver or screen refresh cannot signal twice.
        if (!p.edit().putBoolean("running", false).putLong("remaining", 0).commit()) return;
        if (!vibrationEnabled()) return;
        Vibrator v = (Vibrator)c.getSystemService(Context.VIBRATOR_SERVICE);
        // Opening phrase of Ode to Joy: quarter notes, dotted quarter, eighth, half.
        // The small gaps separate notes; total duration is ten seconds.
        long[] odeToJoy = {0, 555, 70, 555, 70, 555, 70, 555, 70,
                555, 70, 555, 70, 555, 70, 555, 70,
                555, 70, 555, 70, 555, 70, 555, 70,
                868, 70, 242, 70, 1180, 70};
        if (v != null && v.hasVibrator()) v.vibrate(VibrationEffect.createWaveform(odeToJoy, -1),
                new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build());
    }
    /** Re-arm after an exact-alarm permission was granted or a scheduling failure. */
    boolean ensureScheduled() {
        if (!running()) return true;
        if (remaining() == 0) { finish(); return true; }
        return schedule(p.getLong("end", 0));
    }
    void boot() {
        if (!running()) return;
        // elapsedRealtime resets at reboot; wall time is used only for recovery across boots.
        long rem = TimerMath.remaining(p.getLong("wallEnd", 0), System.currentTimeMillis());
        long end = SystemClock.elapsedRealtime() + rem;
        p.edit().putLong("end", end).putLong("remaining", rem).commit();
        if (rem == 0) finish(); else schedule(end);
    }
}
