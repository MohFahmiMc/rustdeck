package io.github.mohfahmimc.rustdeck;

import android.app.*;
import android.graphics.Color;
import android.os.Bundle;
import android.text.*;
import android.widget.*;
import java.io.*;
import java.net.URL;
import java.nio.file.*;
import java.util.Scanner;
import org.json.*;

public class PluginsActivity extends Activity {
    private static final String BASE =
            "https://raw.githubusercontent.com/MohFahmiMc/rustdeck/main/plugins/";
    private LinearLayout list;
    private JSONArray all = new JSONArray();
    private String query = "";

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(Color.BLACK);
        page.setFitsSystemWindows(true);
        EditText search = new EditText(this);
        search.setHint("Search plugins");
        search.setHintTextColor(Color.GRAY);
        search.setTextColor(Color.WHITE);
        search.setSingleLine(true);
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            public void onTextChanged(CharSequence s, int a, int b, int c) { }
            public void afterTextChanged(Editable s) {
                query = s.toString().toLowerCase();
                draw();
            }
        });
        page.addView(search);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(list);
        page.addView(scroll);
        setContentView(page);
        new Thread(() -> {
            try {
                JSONArray a = new JSONArray(fetch(BASE + "index.json"));
                runOnUiThread(() -> { all = a; draw(); });
            } catch (Exception e) {
                toast("Cannot load plugins");
            }
        }).start();
    }

    private static String fetch(String url) throws IOException {
        try (Scanner s = new Scanner(new URL(url).openStream(), "UTF-8")) {
            return s.useDelimiter("\\A").next();
        }
    }

    private File file(String id) {
        return new File(getFilesDir(), "tx/files/usr/bin/rp-" + id);
    }

    private void draw() {
        list.removeAllViews();
        for (int i = 0; i < all.length(); i++) {
            JSONObject p = all.optJSONObject(i);
            String id = p.optString("id");
            String label = p.optString("name") + "\n" + p.optString("desc");
            if (!id.matches("[a-z0-9-]+") || !label.toLowerCase().contains(query)) continue;
            boolean have = file(id).exists();
            Button b = new Button(this);
            b.setAllCaps(false);
            android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
            bg.setColor(0xFF1A1A1A);
            bg.setCornerRadius(36);
            b.setBackground(bg);
            b.setTextColor(Color.WHITE);
            b.setGravity(android.view.Gravity.LEFT);
            b.setPadding(40, 32, 40, 32);
            b.setText(label + (have ? "\nInstalled" : ""));
            b.setOnClickListener(v -> {
                if (have) manage(id, p.optString("run")); else install(id);
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.setMargins(24, 16, 24, 0);
            list.addView(b, lp);
        }
    }

    private void install(String id) {
        new Thread(() -> {
            try {
                String code = fetch(BASE + id + ".sh");
                runOnUiThread(() -> new AlertDialog.Builder(this).setTitle("Install " + id + "?")
                        .setMessage(code)
                        .setPositiveButton("Install", (d, w) -> {
                            try {
                                Files.write(file(id).toPath(), code.getBytes("UTF-8"));
                                file(id).setExecutable(true);
                                draw();
                            } catch (IOException e) {
                                toast("Install failed");
                            }
                        }).setNegativeButton("Cancel", null).show());
            } catch (IOException e) {
                toast("Download failed");
            }
        }).start();
    }

    private void manage(String id, String run) {
        String[] actions = {"Run", "Customize", "Update", "Uninstall"};
        new AlertDialog.Builder(this).setTitle(id).setItems(actions, (d, i) -> {
            if (i == 0) send(run);
            if (i == 1) send("nano $PREFIX/bin/rp-" + id + "\n");
            if (i == 2) install(id);
            if (i == 3) { file(id).delete(); draw(); }
        }).show();
    }

    private void send(String command) {
        getSharedPreferences("MainActivity", MODE_PRIVATE).edit().putString("run", command).apply();
        finish();
    }

    private void toast(String s) {
        runOnUiThread(() -> Toast.makeText(this, s, Toast.LENGTH_SHORT).show());
    }
}
