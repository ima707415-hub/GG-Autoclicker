package com.ggonline.autoclicker;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.text.InputType;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;

public class FloatingClickerService extends Service {
    private WindowManager wm;
    private final ArrayList<View> bubbles = new ArrayList<>();
    private final ArrayList<WindowManager.LayoutParams> bubbleParams = new ArrayList<>();
    private LinearLayout panel;
    private WindowManager.LayoutParams panelParams;
    private final Handler handler = new Handler();
    private boolean running = false;
    private long interval = 500;
    private int current = 0;

    private final Runnable clickLoop = new Runnable() {
        @Override public void run() {
            if (!running) return;
            if (!ClickAccessibilityService.isReady()) {
                Toast.makeText(FloatingClickerService.this,
                    "Сначала включи службу специальных возможностей", Toast.LENGTH_SHORT).show();
                stopClicks();
                return;
            }
            if (!bubbles.isEmpty()) {
                int index = current++ % bubbles.size();
                WindowManager.LayoutParams p = bubbleParams.get(index);
                ClickAccessibilityService.tap(p.x + dp(27), p.y + dp(27));
            }
            handler.postDelayed(this, interval);
        }
    };

    @Override public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        createPanel();
        addBubble(0);
        addBubble(1);
        addBubble(2);
    }

    private int dp(int value) {
        return (int)(value * getResources().getDisplayMetrics().density);
    }

    private WindowManager.LayoutParams params(int x, int y, int size) {
        return new WindowManager.LayoutParams(size, size,
            android.os.Build.VERSION.SDK_INT >= 26
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT);
    }

    private GradientDrawable circle(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(color);
        d.setStroke(dp(2), Color.rgb(112, 233, 155));
        return d;
    }

    private void addBubble(int number) {
        TextView bubble = new TextView(this);
        bubble.setText(String.valueOf(number + 1));
        bubble.setTextColor(Color.WHITE);
        bubble.setTextSize(16);
        bubble.setGravity(Gravity.CENTER);
        bubble.setBackground(circle(Color.rgb(22, 124, 69)));
        WindowManager.LayoutParams p = params(dp(24), dp(190 + number * 72), dp(54));
        p.gravity = Gravity.TOP | Gravity.START;
        wm.addView(bubble, p);
        bubbles.add(bubble);
        bubbleParams.add(p);

        bubble.setOnTouchListener(new View.OnTouchListener() {
            float downX, downY;
            int startX, startY;
            long downAt;
            @Override public boolean onTouch(View v, MotionEvent e) {
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        downX = e.getRawX(); downY = e.getRawY();
                        startX = p.x; startY = p.y; downAt = System.currentTimeMillis();
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        p.x = startX + (int)(e.getRawX() - downX);
                        p.y = startY + (int)(e.getRawY() - downY);
                        wm.updateViewLayout(v, p);
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (Math.abs(e.getRawX() - downX) < dp(8)
                            && Math.abs(e.getRawY() - downY) < dp(8) && !running) {
                            if (ClickAccessibilityService.isReady())
                                ClickAccessibilityService.tap(p.x + dp(27), p.y + dp(27));
                            else Toast.makeText(FloatingClickerService.this,
                                "Включи службу специальных возможностей", Toast.LENGTH_SHORT).show();
                        }
                        return true;
                }
                return false;
            }
        });
    }

    private void createPanel() {
        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(10), dp(8), dp(10), dp(8));
        panel.setBackground(circle(Color.rgb(7, 38, 24)));

        TextView label = new TextView(this);
        label.setText("GG CLICKER  •  777GDONLINE");
        label.setTextColor(Color.WHITE);
        label.setTextSize(12);
        panel.addView(label);

        LinearLayout intervalRow = new LinearLayout(this);
        intervalRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView intervalLabel = new TextView(this);
        intervalLabel.setText("Интервал (1–1000 мс): ");
        intervalLabel.setTextColor(Color.WHITE);
        intervalLabel.setTextSize(12);
        EditText intervalInput = new EditText(this);
        intervalInput.setSingleLine(true);
        intervalInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        intervalInput.setText("500");
        intervalInput.setTextColor(Color.WHITE);
        intervalInput.setHintTextColor(Color.LTGRAY);
        intervalInput.setHint("мс");
        intervalInput.setEms(4);
        Button applyInterval = new Button(this);
        applyInterval.setText("OK");
        applyInterval.setOnClickListener(v -> {
            String value = intervalInput.getText().toString().trim();
            try {
                long requested = Long.parseLong(value);
                if (requested < 1 || requested > 1000) {
                    Toast.makeText(this, "Допустимо от 1 до 1000 мс", Toast.LENGTH_SHORT).show();
                    return;
                }
                interval = requested;
                Toast.makeText(this, "Интервал: " + interval + " мс", Toast.LENGTH_SHORT).show();
            } catch (NumberFormatException ex) {
                Toast.makeText(this, "Введи число от 1 до 1000", Toast.LENGTH_SHORT).show();
            }
        });
        intervalRow.addView(intervalLabel);
        intervalRow.addView(intervalInput, new LinearLayout.LayoutParams(dp(64), dp(48)));
        intervalRow.addView(applyInterval, new LinearLayout.LayoutParams(dp(64), dp(48)));
        panel.addView(intervalRow);

        LinearLayout controls = new LinearLayout(this);
        Button start = new Button(this);
        start.setText("СТАРТ");
        start.setOnClickListener(v -> startClicks());
        Button stop = new Button(this);
        stop.setText("СТОП");
        stop.setOnClickListener(v -> stopClicks());
        Button close = new Button(this);
        close.setText("×");
        close.setOnClickListener(v -> stopSelf());
        controls.addView(start, new LinearLayout.LayoutParams(0, dp(48), 1));
        controls.addView(stop, new LinearLayout.LayoutParams(0, dp(48), 1));
        controls.addView(close, new LinearLayout.LayoutParams(dp(52), dp(48)));
        panel.addView(controls);

        panelParams = params(dp(12), dp(90), WindowManager.LayoutParams.WRAP_CONTENT);
        panelParams.width = WindowManager.LayoutParams.WRAP_CONTENT;
        panelParams.height = WindowManager.LayoutParams.WRAP_CONTENT;
        panelParams.gravity = Gravity.TOP | Gravity.START;
        wm.addView(panel, panelParams);
    }

    private void startClicks() {
        if (!ClickAccessibilityService.isReady()) {
            Toast.makeText(this, "Включи службу специальных возможностей", Toast.LENGTH_SHORT).show();
            return;
        }
        running = true;
        current = 0;
        handler.removeCallbacks(clickLoop);
        handler.post(clickLoop);
    }

    private void stopClicks() {
        running = false;
        handler.removeCallbacks(clickLoop);
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        return START_NOT_STICKY;
    }

    @Override public void onDestroy() {
        stopClicks();
        for (View v : bubbles) {
            try { wm.removeView(v); } catch (Exception ignored) { }
        }
        bubbles.clear();
        try { if (panel != null) wm.removeView(panel); } catch (Exception ignored) { }
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
