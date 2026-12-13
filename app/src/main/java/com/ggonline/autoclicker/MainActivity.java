package com.ggonline.autoclicker;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private final int bg = Color.rgb(7, 28, 19);
    private final int green = Color.rgb(24, 112, 62);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 56, 28, 28);
        root.setBackgroundColor(bg);

        TextView title = new TextView(this);
        title.setText("GG AUTO CLICKER");
        title.setTextColor(Color.WHITE);
        title.setTextSize(27);
        title.setGravity(Gravity.CENTER);
        title.setTypeface(null, 1);
        root.addView(title);

        TextView by = new TextView(this);
        by.setText("by 777GDONLINE  •  VERSION 1.0");
        by.setTextColor(Color.rgb(112, 201, 149));
        by.setGravity(Gravity.CENTER);
        by.setPadding(0, 8, 0, 34);
        root.addView(by);

        TextView info = new TextView(this);
        info.setText("Управляй плавающими точками поверх других приложений. Перемещай круги пальцем и запускай или останавливай нажатия с панели.");
        info.setTextColor(Color.LTGRAY);
        info.setTextSize(16);
        info.setPadding(0, 0, 0, 24);
        root.addView(info);

        addButton(root, "1. РАЗРЕШЕНИЕ НА ОТОБРАЖЕНИЕ", v -> {
            if (!Settings.canDrawOverlays(this)) {
                Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
                startActivity(i);
            }
        });

        addButton(root, "2. ВКЛЮЧИТЬ СЛУЖБУ НАЖАТИЙ", v ->
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));

        addButton(root, "3. ПОКАЗАТЬ ПЛАВАЮЩИЕ ТОЧКИ", v -> {
            if (!Settings.canDrawOverlays(this)) {
                addStatus(root, "Сначала разреши отображение поверх других приложений.");
                return;
            }
            startService(new Intent(this, FloatingClickerService.class));
            addStatus(root, "Панель GG Auto Clicker запущена.");
        });

        TextView footer = new TextView(this);
        footer.setText("Важно: включай службу специальных возможностей только для управления собственными действиями на экране. Остановка доступна на плавающей панели.");
        footer.setTextColor(Color.rgb(145, 170, 153));
        footer.setTextSize(12);
        footer.setPadding(0, 30, 0, 0);
        root.addView(footer);

        setContentView(root);
    }

    private void addButton(LinearLayout root, String text, View.OnClickListener listener) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(green));
        b.setOnClickListener(listener);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = 14;
        root.addView(b, lp);
    }

    private void addStatus(LinearLayout root, String text) {
        TextView status = new TextView(this);
        status.setText(text);
        status.setTextColor(Color.rgb(112, 201, 149));
        status.setPadding(0, 12, 0, 0);
        root.addView(status);
    }
}
