package io.github.mohfahmimc.rustdeck;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.widget.*;

public class AchievementsActivity extends Activity {
    static final String[][] LIST = {
        {"first", "Welcome, Rustacean", "Open RustDeck for the first time"},
        {"multi", "Multitasker", "Open a second session"},
        {"tinker", "Tinkerer", "Open Settings"},
        {"fast", "Speedrunner", "Use Quick commands"},
        {"plugin", "Plugged In", "Install a plugin"},
        {"backup", "Safe Keeper", "Back up your files"},
        {"theme", "Painter", "Change the theme"},
        {"storage", "Opened Up", "Allow storage access"},
        {"update", "Up to Date", "Install an update"},
        {"api", "API Caller", "Use a rustdeck-api command"},
    };

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setTitle("Achievements");
        SharedPreferences prefs = getSharedPreferences("MainActivity", MODE_PRIVATE);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(24, 24, 24, 40);

        int got = 0;
        for (String[] a : LIST) if (prefs.getBoolean("got_" + a[0], false)) got++;
        TextView summary = new TextView(this);
        summary.setText(got + " / " + LIST.length + " unlocked");
        summary.setTextSize(16);
        summary.setPadding(16, 8, 16, 20);
        Button close = new Button(this);
        close.setText("Close");
        close.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_exit, 0, 0, 0);
        close.setCompoundDrawablePadding(16);
        close.setOnClickListener(v -> finish());
        page.addView(close);
        page.addView(summary);

        for (String[] a : LIST) {
            boolean have = prefs.getBoolean("got_" + a[0], false);
            TextView t = new TextView(this);
            t.setText((have ? "\u2713  " : "\u25CB  ") + a[1] + "\n" + a[2]);
            t.setTextColor(have ? 0xFF4ADE80 : Color.GRAY);
            t.setTextSize(15);
            t.setPadding(40, 28, 40, 28);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(have ? 0xFF16241A : 0xFF161616);
            bg.setCornerRadius(28);
            t.setBackground(bg);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.setMargins(0, 10, 0, 0);
            page.addView(t, lp);
        }
        ScrollView scroll = new ScrollView(this);
        scroll.setFitsSystemWindows(true);
        scroll.addView(page);
        setContentView(scroll);
    }
}
