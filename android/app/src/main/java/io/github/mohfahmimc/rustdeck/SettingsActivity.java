package io.github.mohfahmimc.rustdeck;

import android.app.Activity;
import android.content.*;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.view.Gravity;
import android.content.SharedPreferences;
import android.widget.*;

public class SettingsActivity extends Activity {
    private static final String REPO = "https://github.com/MohFahmiMc/rustdeck";
    private SharedPreferences prefs;
    private LinearLayout page;
    private float d;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        d = getResources().getDisplayMetrics().density;
        prefs = getSharedPreferences("MainActivity", MODE_PRIVATE);
        draw();
    }

    private void draw() {
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(16), dp(16), dp(16), dp(32));
        text("Settings", 30, Color.WHITE);

        card("← Back to terminal", "Close settings", this::finish);
        header("APPEARANCE");
        float font = prefs.getFloat("font", 13);
        card("Text size: " + (int) font, "Tap to make bigger", () -> size(font >= 24 ? 9 : font + 1));
        toggle("Extra keys row", "ESC, CTRL, arrows", "hideKeys", true);
        toggle("Keep screen on", "While RustDeck is open", "awake", false);
        toggle("Show online/offline in terminal", "Shown once per session", "netIndicator", false);

        String[] names = {"Dark", "Rust", "Matrix", "Dracula"};
        int theme = prefs.getInt("theme", 0) % names.length;
        card("Theme: " + names[theme], "Tap to change", () -> {
            getSharedPreferences("MainActivity", MODE_PRIVATE).edit().putBoolean("got_theme", true).apply();
            prefs.edit().putInt("theme", (theme + 1) % names.length).commit();
            draw();
        });
        int accent = prefs.getInt("accent", 0) % MainActivity.HEX.length;
        card("Accent color: " + MainActivity.COLOR_NAMES[accent], "Prompt, logo, titles", () ->
                new android.app.AlertDialog.Builder(this).setTitle("Accent color")
                        .setItems(MainActivity.COLOR_NAMES, (d, i) -> {
                            prefs.edit().putInt("accent", i).commit();
                            draw();
                        }).show());
        String path = prefs.getString("fontfile", "");
        card("Font: " + (path.isEmpty() ? "Default" : new java.io.File(path).getName()),
                "System fonts, or put font.ttf in home", this::pickFont);
        card("Customize keys", "One line per row, space between keys", this::editKeys);

        header("SYSTEM");
        card("Storage access", "Open Android permission", () -> {
            getSharedPreferences("MainActivity", MODE_PRIVATE).edit().putBoolean("got_storage", true).apply();
            storage();
        });
        card("Export settings", "Save to Download as rustdeck-settings.json", () -> {
            prefs.edit().putString("run_action", "export").apply();
            finish();
        });
        card("Import settings", "Load from Download/rustdeck-settings.json", () -> {
            prefs.edit().putString("run_action", "import").apply();
            finish();
        });
        card("Check for update", "Look for a new release", () -> {
            prefs.edit().putBoolean("check", true).apply();
            finish();
        });

        card("Run in background", "Open app info, set battery to Unrestricted", () -> startActivity(new Intent(
                android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:" + getPackageName()))));

        header("ABOUT");
        String version = "?";
        try {
            version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception ignored) { }
        card("RustDeck " + version, "A lightweight terminal for Android", null);
        card("Developer", "github.com/MohFahmiMc", () -> open("https://github.com/MohFahmiMc"));
        card("Repository", "Source code", () -> open(REPO));
        card("Report a problem", "Open an issue", () -> open(REPO + "/issues"));
        card("License", "GPL-3.0", () -> open(REPO + "/blob/main/LICENSE"));
        card("Open source acknowledgments", "Termux, proot and others",
                () -> startActivity(new Intent(this, LegalActivity.class)));
        card("Terms of Service", "", () -> startActivity(
                new Intent(this, LegalActivity.class).putExtra("mode", "terms")));
        card("Privacy Policy", "", () -> startActivity(
                new Intent(this, LegalActivity.class).putExtra("mode", "privacy")));
        card("Version & Changelog", "", () -> startActivity(new Intent(this, VersionActivity.class)));
        card("© 2027 RustDeck", "", null);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.BLACK);
        scroll.setFitsSystemWindows(true);
        scroll.addView(page);
        setContentView(scroll);
    }

    private int dp(int v) { return (int) (v * d); }

    private TextView text(String s, int sp, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        page.addView(t);
        return t;
    }

    private void header(String s) {
        text(s, 12, Color.parseColor(MainActivity.HEX[prefs.getInt("accent", 0)])).setPadding(dp(4), dp(22), 0, dp(4));
    }

    private LinearLayout card(String title, String sub, Runnable action) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF1A1A1A);
        bg.setCornerRadius(dp(14));
        row.setBackground(bg);
        TextView t = new TextView(this);
        t.setText(title + "\n" + sub);
        t.setTextColor(Color.WHITE);
        t.setTextSize(15);
        row.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
        if (action != null) row.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(8);
        page.addView(row, lp);
        return row;
    }

    private void toggle(String title, String sub, String key, boolean inverted) {
        Switch s = new Switch(this);
        s.setChecked(prefs.getBoolean(key, false) != inverted);
        s.setOnCheckedChangeListener((v, on) -> prefs.edit().putBoolean(key, on != inverted).apply());
        card(title, sub, s::toggle).addView(s);
    }

    private void editKeys() {
        EditText in = new EditText(this);
        in.setText(prefs.getString("keys", MainActivity.DEFAULT_KEYS));
        new android.app.AlertDialog.Builder(this).setTitle("Keys")
                .setMessage("☰ ESC TAB CTRL ALT SHIFT ENTER BKSP DEL INS HOME END PGUP PGDN "
                        + "← ↑ ↓ → F1-F12 SPACE, or any text")
                .setView(in)
                .setPositiveButton("Save", (d, w) ->
                        prefs.edit().putString("keys", in.getText().toString()).apply())
                .setNeutralButton("Reset", (d, w) -> prefs.edit().remove("keys").apply())
                .setNegativeButton("Cancel", null).show();
    }

    private void pickFont() {
        java.util.List<java.io.File> files = new java.util.ArrayList<>();
        java.io.File own = new java.io.File(getFilesDir(), "tx/files/home/font.ttf");
        if (own.exists()) files.add(own);
        java.io.File[] system = new java.io.File("/system/fonts").listFiles();
        if (system != null) {
            java.util.Arrays.sort(system);
            for (java.io.File f : system) {
                if (f.getName().endsWith(".ttf") || f.getName().endsWith(".otf")) files.add(f);
            }
        }
        String[] names = new String[files.size() + 1];
        names[0] = "Default";
        for (int i = 0; i < files.size(); i++) names[i + 1] = files.get(i).getName();
        new android.app.AlertDialog.Builder(this).setTitle("Font").setItems(names, (d, i) -> {
            prefs.edit().putString("fontfile", i == 0 ? "" : files.get(i - 1).getPath()).commit();
            draw();
        }).show();
    }

    private void size(float f) {
        prefs.edit().putFloat("font", f).apply();
        draw();
    }

    private void open(String url) {
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
    }

    private void storage() {
        if (Build.VERSION.SDK_INT >= 30) {
            startActivity(new Intent("android.settings.MANAGE_APP_ALL_FILES_ACCESS_PERMISSION",
                    Uri.parse("package:" + getPackageName())));
        } else {
            requestPermissions(new String[]{"android.permission.WRITE_EXTERNAL_STORAGE"}, 1);
        }
    }
}
