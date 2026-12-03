package dk.keha.visueltimer;

import android.app.Activity;
import android.app.AlarmManager;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Locale;

public class MainActivity extends Activity {
    private TimerStore timer;
    private TextView time;
    private Button start, minus, plus;
    private Dial dial;
    private final Handler handler = new Handler();
    private final Runnable tick = new Runnable() {
        @Override public void run() { refresh(); handler.postDelayed(this, 250); }
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        timer = new TimerStore(this);
        // Use the entire circular display; the normal status bar makes the layout too short.
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().getDecorView().setBackgroundColor(Color.BLACK);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);

        // The narrow top and bottom rows fit inside the curved edges of a 192 dp display.
        LinearLayout controls = new LinearLayout(this);
        controls.setGravity(Gravity.CENTER);
        minus = button("−", "Et minut mindre. Hold nede for fem minutter mindre.", false);
        plus = button("+", "Et minut mere. Hold nede for fem minutter mere.", false);
        TextView label = new TextView(this);
        label.setText("MIN");
        label.setTextColor(Color.LTGRAY);
        label.setTextSize(12);
        label.setGravity(Gravity.CENTER);
        controls.addView(minus, new LinearLayout.LayoutParams(dp(48), dp(48)));
        controls.addView(label, new LinearLayout.LayoutParams(dp(44), dp(48)));
        controls.addView(plus, new LinearLayout.LayoutParams(dp(48), dp(48)));
        root.addView(controls);

        FrameLayout middle = new FrameLayout(this);
        dial = new Dial();
        middle.addView(dial, new FrameLayout.LayoutParams(-1, -1));
        time = new TextView(this);
        time.setTextColor(Color.WHITE);
        time.setTextSize(22);
        time.setGravity(Gravity.CENTER);
        time.setShadowLayer(dp(3), 0, 0, Color.BLACK);
        middle.addView(time, new FrameLayout.LayoutParams(-1, -1));
        root.addView(middle, new LinearLayout.LayoutParams(dp(90), dp(80)));

        LinearLayout actions = new LinearLayout(this);
        actions.setGravity(Gravity.CENTER);
        start = button("Start", "Start timer", true);
        Button reset = button("Nulstil", "Nulstil timer", false);
        actions.addView(start, new LinearLayout.LayoutParams(dp(68), dp(48)));
        actions.addView(reset, new LinearLayout.LayoutParams(dp(68), dp(48)));
        root.addView(actions);
        setContentView(root);

        minus.setOnClickListener(v -> choose(-1));
        plus.setOnClickListener(v -> choose(1));
        minus.setOnLongClickListener(v -> { choose(-5); return true; });
        plus.setOnLongClickListener(v -> { choose(5); return true; });
        start.setOnClickListener(v -> toggle());
        reset.setOnClickListener(v -> { timer.reset(); refresh(); });
    }

    private void choose(int change) {
        timer.choose(timer.minutes() + change);
        refresh();
    }

    private void toggle() {
        AlarmManager alarms = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (!timer.running() && Build.VERSION.SDK_INT >= 31 && !alarms.canScheduleExactAlarms()) {
            Toast.makeText(this, "Tillad præcise alarmer for at starte timeren", Toast.LENGTH_LONG).show();
            try {
                startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                        Uri.parse("package:" + getPackageName())));
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "Aktivér alarmer i urets indstillinger", Toast.LENGTH_LONG).show();
            }
            return;
        }
        if (timer.running()) timer.pause(); else if (!timer.start()) {
            Toast.makeText(this, "Timeren kunne ikke startes. Kontrollér alarmtilladelsen.", Toast.LENGTH_LONG).show();
        }
        refresh();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + .5f);
    }

    private Button button(String text, String description, boolean primary) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(13);
        button.setTextColor(Color.WHITE);
        button.setAllCaps(false);
        button.setPadding(0, 0, 0, 0);
        button.setContentDescription(description);
        GradientDrawable background = new GradientDrawable();
        background.setColor(primary ? Color.rgb(110, 40, 48) : Color.rgb(55, 55, 55));
        background.setCornerRadius(dp(24));
        button.setBackground(background);
        return button;
    }

    private void refresh() {
        timer.finish();
        long seconds = (timer.remaining() + 999) / 1000;
        time.setText(String.format(Locale.getDefault(), "%02d:%02d", seconds / 60, seconds % 60));
        time.setContentDescription(String.format(Locale.getDefault(), "%d minutter og %d sekunder tilbage", seconds / 60, seconds % 60));
        boolean running = timer.running();
        start.setText(running ? "Pause" : "Start");
        start.setContentDescription(running ? "Pause timer" : "Start timer");
        minus.setEnabled(!running && timer.minutes() > 1);
        plus.setEnabled(!running && timer.minutes() < 60);
        minus.setAlpha(minus.isEnabled() ? 1f : .45f);
        plus.setAlpha(plus.isEnabled() ? 1f : .45f);
        dial.invalidate();
    }

    @Override protected void onResume() {
        super.onResume();
        if (!timer.ensureScheduled()) Toast.makeText(this, "Alarmen kunne ikke planlægges. Kontrollér alarmtilladelsen.", Toast.LENGTH_LONG).show();
        handler.post(tick);
    }
    @Override protected void onPause() { handler.removeCallbacks(tick); super.onPause(); }

    private final class Dial extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        Dial() { super(MainActivity.this); }
        @Override protected void onDraw(Canvas canvas) {
            float size = Math.min(getWidth(), getHeight()) - dp(4);
            float x = getWidth() / 2f, y = getHeight() / 2f;
            RectF oval = new RectF(x - size / 2, y - size / 2, x + size / 2, y + size / 2);
            paint.setColor(Color.rgb(45, 45, 45));
            canvas.drawOval(oval, paint);
            paint.setColor(Color.rgb(195, 55, 62));
            float sweep = 360f * TimerMath.fraction(timer.remaining(), 60 * 60 * 1000L);
            canvas.drawArc(oval, -90 - sweep, sweep, true, paint);
        }
    }
}
