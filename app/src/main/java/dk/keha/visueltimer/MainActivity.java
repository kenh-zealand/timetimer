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
import android.view.MotionEvent;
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
    private TextView time, clock;
    private Button start, minus, plus, vibration;
    private Runnable repeatingChange;
    private Dial dial;
    private Dial fullDial;
    private FrameLayout fullScreen;
    private LinearLayout controlsView;
    private boolean showingControls = true;
    private final Handler handler = new Handler();
    private final Runnable dimScreen = () -> setScreenBrightness(0.05f);
    private final Runnable openControls = () -> showControls(true);
    private final Runnable hideControls = () -> { if (timer.running()) showControls(false); };
    private final Runnable tick = new Runnable() {
        @Override public void run() { refresh(); handler.postDelayed(this, 250); }
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        timer = new TimerStore(this);
        // Use the entire circular display; the normal status bar makes the layout too short.
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().getDecorView().setBackgroundColor(Color.BLACK);
        LinearLayout root = new LinearLayout(this);
        controlsView = root;
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);

        // Keep the clock small and centered near the top edge.
        clock = new TextView(this);
        clock.setTextColor(Color.LTGRAY);
        clock.setTextSize(12);
        clock.setGravity(Gravity.CENTER);
        root.addView(clock, new LinearLayout.LayoutParams(dp(100), dp(16)));

        // The narrow top and bottom rows fit inside the curved edges of a 192 dp display.
        LinearLayout controls = new LinearLayout(this);
        controls.setGravity(Gravity.CENTER);
        minus = button("−", "Et minut mindre. Hold nede for hurtigt at mindske tiden.", false);
        plus = button("+", "Et minut mere. Hold nede for hurtigt at øge tiden.", false);
        vibration = button("Vib til", "Vibration er slået til", false);
        vibration.setTextSize(11);
        controls.addView(minus, new LinearLayout.LayoutParams(dp(48), dp(48)));
        controls.addView(vibration, new LinearLayout.LayoutParams(dp(48), dp(48)));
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
        middle.setContentDescription("Vis timeren i fuld skærm");
        middle.setOnClickListener(v -> showControls(false));
        root.addView(middle, new LinearLayout.LayoutParams(dp(90), dp(80)));

        LinearLayout actions = new LinearLayout(this);
        actions.setGravity(Gravity.CENTER);
        start = button("Start", "Start timer", true);
        Button reset = button("Nulstil", "Nulstil timer", false);
        actions.addView(start, new LinearLayout.LayoutParams(dp(68), dp(48)));
        actions.addView(reset, new LinearLayout.LayoutParams(dp(68), dp(48)));
        root.addView(actions);
        FrameLayout screen = new FrameLayout(this);
        screen.addView(root, new FrameLayout.LayoutParams(-1, -1));
        fullScreen = new FrameLayout(this);
        fullDial = new Dial();
        fullScreen.addView(fullDial, new FrameLayout.LayoutParams(-1, -1));
        TextView fullTime = new TextView(this);
        fullTime.setTextColor(Color.WHITE);
        fullTime.setTextSize(30);
        fullTime.setGravity(Gravity.CENTER);
        fullTime.setShadowLayer(dp(3), 0, 0, Color.BLACK);
        fullScreen.addView(fullTime, new FrameLayout.LayoutParams(-1, -1));
        fullScreen.setContentDescription("Tryk for at tænde lyset. Hold nede i ét sekund for at vise timerens betjening.");
        fullScreen.setOnClickListener(v -> { });
        fullScreen.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    handler.postDelayed(openControls, 1000);
                    return true;
                case MotionEvent.ACTION_UP:
                    handler.removeCallbacks(openControls);
                    v.performClick();
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    handler.removeCallbacks(openControls);
                    return true;
                default:
                    return true;
            }
        });
        fullScreen.setOnLongClickListener(v -> { showControls(true); return true; });
        fullScreen.setTag(fullTime);
        screen.addView(fullScreen, new FrameLayout.LayoutParams(-1, -1));
        fullScreen.setVisibility(View.GONE);
        setContentView(screen);

        minus.setOnClickListener(v -> choose(-1));
        plus.setOnClickListener(v -> choose(1));
        enableHoldToChange(minus, -5);
        enableHoldToChange(plus, 5);
        vibration.setOnClickListener(v -> { timer.setVibrationEnabled(!timer.vibrationEnabled()); refresh(); });
        start.setOnClickListener(v -> toggle());
        reset.setOnClickListener(v -> { timer.reset(); refresh(); });
    }

    private void enableHoldToChange(Button button, int change) {
        button.setOnLongClickListener(v -> {
            stopRepeatingChange();
            repeatingChange = new Runnable() {
                @Override public void run() {
                    choose(change);
                    if (button.isEnabled()) handler.postDelayed(this, 250);
                }
            };
            repeatingChange.run();
            return true;
        });
        button.setOnTouchListener((v, event) -> {
            if (event.getActionMasked() == MotionEvent.ACTION_UP ||
                    event.getActionMasked() == MotionEvent.ACTION_CANCEL) stopRepeatingChange();
            return false;
        });
    }

    private void stopRepeatingChange() {
        if (repeatingChange != null) handler.removeCallbacks(repeatingChange);
        repeatingChange = null;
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
        if (timer.running()) showControls(false);
        refresh();
    }

    private void showControls(boolean show) {
        showingControls = show;
        controlsView.setVisibility(show ? View.VISIBLE : View.GONE);
        fullScreen.setVisibility(show ? View.GONE : View.VISIBLE);
        handler.removeCallbacks(hideControls);
        if (show && timer.running()) handler.postDelayed(hideControls, 6000);
    }

    @Override public boolean dispatchTouchEvent(MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) resetScreenDimmer();
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN && showingControls && timer.running()) {
            handler.removeCallbacks(hideControls);
        } else if ((event.getActionMasked() == MotionEvent.ACTION_UP ||
                event.getActionMasked() == MotionEvent.ACTION_CANCEL) && showingControls && timer.running()) {
            handler.postDelayed(hideControls, 6000);
        }
        return super.dispatchTouchEvent(event);
    }

    private void setScreenBrightness(float brightness) {
        WindowManager.LayoutParams attributes = getWindow().getAttributes();
        attributes.screenBrightness = brightness;
        getWindow().setAttributes(attributes);
    }

    private void resetScreenDimmer() {
        handler.removeCallbacks(dimScreen);
        setScreenBrightness(WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE);
        handler.postDelayed(dimScreen, 30_000);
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
        String clockText = android.text.format.DateFormat.getTimeFormat(this).format(new java.util.Date());
        if (!clockText.contentEquals(clock.getText())) {
            clock.setText(clockText);
            clock.setContentDescription("Klokken er " + clockText);
        }
        long seconds = (timer.remaining() + 999) / 1000;
        time.setText(String.format(Locale.getDefault(), "%02d:%02d", seconds / 60, seconds % 60));
        ((TextView) fullScreen.getTag()).setText(time.getText());
        time.setContentDescription(String.format(Locale.getDefault(), "%d minutter og %d sekunder tilbage", seconds / 60, seconds % 60));
        boolean vibrationOn = timer.vibrationEnabled();
        vibration.setText(vibrationOn ? "Vib til" : "Vib fra");
        vibration.setContentDescription(vibrationOn ? "Vibration er slået til. Tryk for at slå fra." : "Vibration er slået fra. Tryk for at slå til.");
        boolean running = timer.running();
        start.setText(running ? "Pause" : "Start");
        start.setContentDescription(running ? "Pause timer" : "Start timer");
        minus.setEnabled(!running && timer.minutes() > 1);
        plus.setEnabled(!running && timer.minutes() < 60);
        minus.setAlpha(minus.isEnabled() ? 1f : .45f);
        plus.setAlpha(plus.isEnabled() ? 1f : .45f);
        dial.invalidate();
        fullDial.invalidate();
    }

    @Override protected void onResume() {
        super.onResume();
        resetScreenDimmer();
        if (!timer.ensureScheduled()) Toast.makeText(this, "Alarmen kunne ikke planlægges. Kontrollér alarmtilladelsen.", Toast.LENGTH_LONG).show();
        if (timer.running()) showControls(false);
        handler.post(tick);
    }
    @Override protected void onPause() { stopRepeatingChange(); handler.removeCallbacks(tick); handler.removeCallbacks(hideControls); handler.removeCallbacks(dimScreen); handler.removeCallbacks(openControls); setScreenBrightness(WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE); super.onPause(); }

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
            float sweep = 360f * TimerMath.fraction(timer.remaining(), timer.duration());
            canvas.drawArc(oval, -90 - sweep, sweep, true, paint);
        }
    }
}
