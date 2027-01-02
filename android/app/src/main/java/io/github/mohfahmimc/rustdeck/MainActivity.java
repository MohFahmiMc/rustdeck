package io.github.mohfahmimc.rustdeck;

import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.net.Uri;
import android.os.*;
import android.util.Log;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import androidx.drawerlayout.widget.DrawerLayout;
import com.termux.terminal.*;
import com.termux.view.*;
import java.io.*;
import java.net.*;
import java.util.*;
import org.json.JSONObject;

public class MainActivity extends Activity implements TerminalViewClient, TerminalSessionClient {
    private static final String LATEST =
            "https://api.github.com/repos/MohFahmiMc/rustdeck/releases/latest";
    static final String[] COLOR_NAMES =
            {"Orange", "Red", "Yellow", "Green", "Blue", "Purple", "Pink", "White"};
    static final String[] HEX = {"#ff8700", "#ff4d4d", "#ffd500", "#00d75f",
            "#4da3ff", "#b18cff", "#ff6ec7", "#ffffff"};
    private TextView brand;
    private TerminalView view;
    private TerminalSession session;
    private final List<TerminalSession> sessions = new ArrayList<>();
    private DrawerLayout drawer;
    private LinearLayout list, keys;
    private SharedPreferences prefs;
    private float font, density;
    private boolean ctrl, alt;
    private Button ctrlKey, altKey;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("MainActivity", MODE_PRIVATE);
        density = getResources().getDisplayMetrics().density;
        font = prefs.getFloat("font", 13);

        view = new TerminalView(this, null);
        view.setTerminalViewClient(this);
        view.setTextSize((int) (font * density));
        view.setFocusable(true);
        view.setFocusableInTouchMode(true);

        keys = new LinearLayout(this);
        keys.setOrientation(LinearLayout.VERTICAL);
        buildKeys();

        net = new TextView(this);
        net.setPadding(dp(8), dp(2), dp(8), dp(2));
        net.setTextSize(10);
        net.setGravity(Gravity.CENTER);

        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setBackgroundColor(Color.BLACK);
        main.addView(view, new LinearLayout.LayoutParams(-1, 0, 1));
        main.addView(net);
        main.addView(keys);

        setContentView(menu(main));
        startForegroundService(new Intent(this, KeepService.class));
        apply();
        newSession();
        view.requestFocus();
        netStatus();
        getSystemService(android.net.ConnectivityManager.class).registerDefaultNetworkCallback(
                new android.net.ConnectivityManager.NetworkCallback() {
                    public void onAvailable(android.net.Network n) { runOnUiThread(() -> netDots(true)); }
                    public void onLost(android.net.Network n) { runOnUiThread(() -> netDots(false)); }
                });
        achieve("first", "Welcome, Rustacean");
        checkUpdate(true);
    }

    @Override
    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        if (!"install".equals(i.getAction())) return;
        if (i.getIntExtra("android.content.pm.extra.STATUS", -999) == -1) {
            startActivity((Intent) i.getParcelableExtra(Intent.EXTRA_INTENT));
        } else {
            toast("Install: " + i.getStringExtra("android.content.pm.extra.STATUS_MESSAGE"));
        }
    }

    private boolean downloading;

    private void note(File home, String text) {
        try (FileWriter w = new FileWriter(new File(home, "progress"))) {
            w.write(text);
        } catch (IOException ignored) { }
    }

    private void download(File home) {
        if (downloading) return;
        downloading = true;
        new File(home, "progress").delete();
        new Thread(() -> {
            File part = new File(home, "bootstrap.part");
            for (int attempt = 0; attempt < 3; attempt++) {
                try {
                    HttpURLConnection c = (HttpURLConnection) new URL(
                            "https://github.com/MohFahmiMc/rustdeck/releases/download/boot-"
                            + version().substring(2) + "/bootstrap.bin").openConnection();
                    c.setConnectTimeout(15000);
                    c.setReadTimeout(30000);
                    long total = c.getContentLengthLong(), done = 0;
                    int last = -1, n;
                    java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
                    try (InputStream in = c.getInputStream(); OutputStream out = new FileOutputStream(part)) {
                        byte[] buf = new byte[65536];
                        while ((n = in.read(buf)) > 0) {
                            out.write(buf, 0, n);
                            md.update(buf, 0, n);
                            done += n;
                            int pct = total > 0 ? (int) (done * 100 / total) : 0;
                            if (pct != last) note(home, String.valueOf(last = pct));
                        }
                    }
                    String want;
                    try (Scanner sc = new Scanner(getAssets().open("bootstrap.sha256"))) {
                        want = sc.next();
                    }
                    String hash = String.format("%064x", new java.math.BigInteger(1, md.digest()));
                    if (hash.equals(want) && part.renameTo(new File(home, "bootstrap.bin"))) {
                        downloading = false;
                        return;
                    }
                } catch (Exception ignored) { }
                part.delete();
            }
            note(home, "fail");
            downloading = false;
        }).start();
    }

    private void newSession() {
        if (!sessions.isEmpty()) achieve("multi", "Multitasker");
        File home = getFilesDir();
        try {
            if (!new File(home, ".tx").exists() && !new File(home, "bootstrap.bin").exists()) {
                download(home);
            }
            copy("start.sh", new File(home, "start.sh"));
        } catch (IOException e) {
            toast(e.toString());
        }
        String[] env = {"HOME=" + home.getPath(),
                "LIB=" + getApplicationInfo().nativeLibraryDir,
                "TERM=xterm-256color", "PATH=/system/bin", "VER=" + version()};
        TerminalSession s = new TerminalSession("/system/bin/sh", home.getPath(),
                new String[]{"sh", new File(home, "start.sh").getPath()}, env, 2000, this);
        sessions.add(s);
        show(s);
    }

    private void copy(String name, File to) throws IOException {
        try (InputStream in = getAssets().open(name)) {
            java.nio.file.Files.copy(in, to.toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private View menu(View main) {
        drawer = new DrawerLayout(this);
        drawer.setFitsSystemWindows(true);
        drawer.addView(main, new DrawerLayout.LayoutParams(-1, -1));
        LinearLayout side = new LinearLayout(this);
        side.setOrientation(LinearLayout.VERTICAL);
        side.setBackgroundColor(0xFF101010);
        side.setPadding(dp(12), dp(16), dp(12), dp(12));
        brand = label("RustDeck", 22, 0xFFFF8700);
        side.addView(brand);
        side.addView(divider());
        side.addView(label("SESSIONS", 11, Color.GRAY));
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(list);
        side.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        side.addView(entry("+  New session", () -> { newSession(); drawer.closeDrawers(); }));
        side.addView(divider());
        side.addView(label("MENU", 11, Color.GRAY));
        side.addView(entry("Keyboard", R.drawable.ic_key, () -> { drawer.closeDrawers(); keyboard().toggleSoftInput(0, 0); }));
        side.addView(entry("Quick commands", R.drawable.ic_bolt, this::commands));
        side.addView(entry("Share output", R.drawable.ic_share, this::output));
        side.addView(entry("Plugins", R.drawable.ic_plugin, () -> { drawer.closeDrawers(); startActivity(new Intent(this, PluginsActivity.class)); }));
        side.addView(entry("Achievements", R.drawable.ic_trophy, () -> { drawer.closeDrawers(); startActivity(new Intent(this, AchievementsActivity.class)); }));
        side.addView(entry("Settings", R.drawable.ic_settings, this::settings));
        int screenW = getResources().getDisplayMetrics().widthPixels;
        int drawerW = Math.min(dp(300), (int) (screenW * 0.82));
        DrawerLayout.LayoutParams lp = new DrawerLayout.LayoutParams(drawerW, -1);
        lp.gravity = Gravity.LEFT;
        drawer.addView(side, lp);
        drawer.addDrawerListener(new DrawerLayout.DrawerListener() {
            public void onDrawerSlide(View v, float slide) { side.setAlpha(0.4f + slide * 0.6f); }
            public void onDrawerOpened(View v) { }
            public void onDrawerClosed(View v) { }
            public void onDrawerStateChanged(int state) { }
        });
        return drawer;
    }

    private int dp(int v) { return (int) (v * density); }

    private View divider() {
        View v = new View(this);
        v.setBackgroundColor(0xFF2A2A2A);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(1));
        lp.setMargins(dp(4), dp(10), dp(4), dp(10));
        v.setLayoutParams(lp);
        return v;
    }

    private TextView label(String text, int sp, int color) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setLetterSpacing(0.08f);
        t.setPadding(dp(10), dp(4), dp(8), dp(6));
        return t;
    }

    private Button entry(String text, Runnable action) {
        return entry(text, 0, action);
    }

    private Button entry(String text, int icon, Runnable action) {
        Button b = item(text, action);
        b.setAllCaps(false);
        b.setTextSize(15);
        b.setGravity(Gravity.CENTER_VERTICAL | Gravity.LEFT);
        b.setPadding(dp(14), 0, dp(12), 0);
        b.setMinHeight(dp(48));
        b.setMinimumHeight(dp(48));
        android.util.TypedValue tv = new android.util.TypedValue();
        getTheme().resolveAttribute(android.R.attr.selectableItemBackground, tv, true);
        b.setBackgroundResource(tv.resourceId);
        if (icon != 0) {
            b.setCompoundDrawablesWithIntrinsicBounds(icon, 0, 0, 0);
            b.setCompoundDrawablePadding(dp(16));
        }
        b.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(48)));
        return b;
    }

    private Button item(String text, Runnable action) {
        Button b = new Button(this, null, android.R.attr.borderlessButtonStyle);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setOnClickListener(v -> action.run());
        return b;
    }

    private void show(TerminalSession s) {
        session = s;
        view.attachSession(s);
        view.onScreenUpdated();
        list.removeAllViews();
        for (int i = 0; i < sessions.size(); i++) {
            TerminalSession t = sessions.get(i);
            String title = sessions.size() == 1 ? "Terminal" : "Session " + (i + 1);
            Button b = item(title, () -> { show(t); drawer.closeDrawers(); });
            b.setAllCaps(false);
            b.setGravity(Gravity.CENTER_VERTICAL | Gravity.LEFT);
            b.setPadding(dp(14), 0, dp(14), 0);
            android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
            bg.setColor(t == s ? 0xFF2A2A2A : 0xFF171717);
            bg.setCornerRadius(dp(10));
            b.setBackground(bg);
            b.setOnLongClickListener(v -> { t.finishIfRunning(); return true; });
            HorizontalScrollView swipe = new HorizontalScrollView(this);
            swipe.setHorizontalScrollBarEnabled(false);
            swipe.setOnTouchListener((v, e) -> {
                v.getParent().requestDisallowInterceptTouchEvent(true);
                return false;
            });
            LinearLayout line = new LinearLayout(this);
            line.addView(b, new LinearLayout.LayoutParams(dp(246), dp(52)));
            Button delete = item("Delete", t::finishIfRunning);
            delete.setBackgroundColor(0xFFB3261E);
            line.addView(delete, new LinearLayout.LayoutParams(dp(90), -1));
            swipe.addView(line);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.setMargins(0, dp(6), 0, 0);
            list.addView(swipe, lp);
        }
    }

    private void commands() {
        achieve("fast", "Speedrunner");
        String saved = prefs.getString("quick", "pkg update && pkg upgrade\ngit status\ngit pull");
        String[] list = saved.split("\n");
        new AlertDialog.Builder(this).setTitle("Quick commands")
                .setItems(list, (d, i) -> {
                    drawer.closeDrawers();
                    session.write(list[i] + "\n");
                })
                .setNeutralButton("Edit", (d, w) -> {
                    EditText in = new EditText(this);
                    in.setText(saved);
                    new AlertDialog.Builder(this).setTitle("One command per line").setView(in)
                            .setPositiveButton("Save", (a, b) -> prefs.edit()
                                    .putString("quick", in.getText().toString()).apply())
                            .setNegativeButton("Cancel", null).show();
                }).show();
    }

    private void output() {
        if (session.getEmulator() == null) return;
        String text = session.getEmulator().getScreen().getTranscriptText();
        new AlertDialog.Builder(this).setTitle("Terminal output")
                .setItems(new String[]{"Share", "Save to Download"}, (d, i) -> {
                    if (i == 0) {
                        startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND)
                                .setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), "Share"));
                        return;
                    }
                    File out = new File(Environment.getExternalStoragePublicDirectory(
                            Environment.DIRECTORY_DOWNLOADS),
                            "rustdeck-" + System.currentTimeMillis() + ".txt");
                    try (FileWriter w = new FileWriter(out)) {
                        w.write(text);
                        toast("Saved: " + out.getName());
                    } catch (IOException e) {
                        toast("Allow storage first: rust-setup-storage");
                    }
                }).show();
    }

    private void font() {
        String path = prefs.getString("fontfile", "");
        android.graphics.Typeface face = android.graphics.Typeface.MONOSPACE;
        if (!path.isEmpty() && new File(path).exists()) {
            try {
                face = android.graphics.Typeface.createFromFile(path);
            } catch (RuntimeException e) {
                toast("Font cannot be used");
            }
        }
        view.setTypeface(face);
    }

    private void settings() {
        achieve("tinker", "Tinkerer");
        startActivity(new Intent(this, SettingsActivity.class));
    }

    @Override
    protected void onResume() {
        super.onResume();
        String action = prefs.getString("run_action", null);
        if (action != null) {
            prefs.edit().remove("run_action").apply();
            if (action.equals("export")) exportSettings();
            if (action.equals("import")) importSettings();
        }
        String run = prefs.getString("run", null);
        if (run != null && session != null) {
            prefs.edit().remove("run").apply();
            drawer.closeDrawers();
            session.write(run);
        }
        font = prefs.getFloat("font", 13);
        view.setTextSize((int) (font * density));
        apply();
        if (prefs.getBoolean("check", false)) {
            prefs.edit().remove("check").apply();
            checkUpdate(false);
        }
    }

    private TextView net;

    private boolean online() {
        android.net.ConnectivityManager cm =
                (android.net.ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        android.net.Network n = cm.getActiveNetwork();
        if (n == null) return false;
        android.net.NetworkCapabilities c = cm.getNetworkCapabilities(n);
        return c != null && c.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }

    private void netDots(boolean up) { netStatus(); }

    private void netStatus() {
        if (net == null) return;
        if (!prefs.getBoolean("netIndicator", true)) { net.setVisibility(View.GONE); return; }
        net.setVisibility(View.VISIBLE);
        boolean up = online();
        net.setText(up ? "\u25CF Online" : "\u25CB Offline");
        net.setTextColor(up ? 0xFF4ADE80 : 0xFFB3261E);
    }

    private void apply() {
        theme();
        font();
        buildKeys();
        netStatus();
        keys.setVisibility(prefs.getBoolean("hideKeys", false) ? View.GONE : View.VISIBLE);
        view.setKeepScreenOn(prefs.getBoolean("awake", false));
    }

    private void zoom(int step) {
        font = Math.max(7, Math.min(32, font + step));
        prefs.edit().putFloat("font", font).commit();
        view.setTextSize((int) (font * density));
    }

    private String version() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "?";
        }
    }

    private void about() {
        startActivity(new Intent(this, SettingsActivity.class));
    }

    private void term(String text) {
        runOnUiThread(() -> {
            if (session == null || session.getEmulator() == null) return;
            byte[] b = text.getBytes(java.nio.charset.StandardCharsets.UTF_8);
            session.getEmulator().append(b, b.length);
            view.onScreenUpdated();
        });
    }

    private void checkUpdate(boolean quiet) {
        new Thread(() -> {
            try {
                HttpURLConnection c = (HttpURLConnection) new URL(LATEST).openConnection();
                c.setConnectTimeout(8000);
                c.setReadTimeout(8000);
                String body;
                try (Scanner sc = new Scanner(c.getInputStream(), "UTF-8")) {
                    body = sc.useDelimiter("\\A").next();
                }
                JSONObject release = new JSONObject(body);
                String tag = release.getString("tag_name");
                if (tag.equals("v" + version())) {
                    if (!quiet) runOnUiThread(() -> banner("RustDeck", "Up to date", null, null));
                    return;
                }
                if (quiet && tag.equals(prefs.getString("skip", ""))) return;
                String url = release.getJSONArray("assets").getJSONObject(0)
                        .getString("browser_download_url");
                runOnUiThread(() -> banner("Update " + tag + " available", "Install now?",
                        () -> Updater.install(this, url, this::term),
                        () -> prefs.edit().putString("skip", tag).apply()));
            } catch (Exception e) {
                if (!quiet) term("\r\nUpdate check failed\r\n");
            }
        }).start();
    }

    private void achieve(String id, String title) {
        if (prefs.getBoolean("got_" + id, false)) return;
        prefs.edit().putBoolean("got_" + id, true).apply();
        view.post(() -> banner("Achievement unlocked!", title, null, null));
    }

    private void banner(String title, String sub, Runnable yes, Runnable no) {
        if (isFinishing()) return;
        LinearLayout card = new LinearLayout(this);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(14), dp(10), dp(8), dp(10));
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setColor(0xF0212121);
        bg.setStroke(dp(2), 0xFF555555);
        bg.setCornerRadius(dp(6));
        card.setBackground(bg);
        TextView text = new TextView(this);
        text.setText(title + "\n" + sub);
        text.setTextColor(Color.WHITE);
        card.addView(text, new LinearLayout.LayoutParams(0, -2, 1));
        Runnable close = () -> {
            if (card.getParent() != null) ((ViewGroup) card.getParent()).removeView(card);
        };
        if (yes != null) {
            card.addView(item("Yes", () -> { close.run(); yes.run(); }),
                    new LinearLayout.LayoutParams(dp(70), -2));
            card.addView(item("No", () -> { close.run(); no.run(); }),
                    new LinearLayout.LayoutParams(dp(70), -2));
        }
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-1, -2, Gravity.TOP);
        lp.setMargins(dp(12), dp(36), dp(12), 0);
        addContentView(card, lp);
        card.setTranslationY(-dp(150));
        card.animate().translationY(0).setDuration(350);
        if (yes == null) card.postDelayed(close, 3500);
    }

    private android.speech.tts.TextToSpeech tts;

    private void api(TerminalSession s, String call) {
        int cut = call.indexOf(':');
        if (cut < 0) return;
        String cmd = call.substring(0, cut), arg = call.substring(cut + 1);
        switch (cmd) {
            case "toast": toast(arg); break;
            case "vibrate": ((Vibrator) getSystemService(VIBRATOR_SERVICE)).vibrate(300); break;
            case "torch": torch(arg.equals("on")); break;
            case "clip-set": onCopyTextToClipboard(s, arg); break;
            case "clip-get": {
                ClipData clip = ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).getPrimaryClip();
                reply(clip == null ? "" : String.valueOf(clip.getItemAt(0).coerceToText(this)));
                break;
            }
            case "battery": {
                BatteryManager b = (BatteryManager) getSystemService(BATTERY_SERVICE);
                reply(b.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) + "%"
                        + (b.isCharging() ? " charging" : ""));
                break;
            }
            case "device":
                reply(Build.MANUFACTURER + " " + Build.MODEL + ", Android " + Build.VERSION.RELEASE);
                break;
            case "notify": {
                NotificationManager nm = getSystemService(NotificationManager.class);
                nm.createNotificationChannel(new NotificationChannel("api", "API",
                        NotificationManager.IMPORTANCE_DEFAULT));
                nm.notify(2, new Notification.Builder(this, "api").setSmallIcon(R.drawable.icon)
                        .setContentTitle("RustDeck").setContentText(arg).build());
                break;
            }
            case "share":
                startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND)
                        .setType("text/plain").putExtra(Intent.EXTRA_TEXT, arg), "Share"));
                break;
            case "open":
                if (arg.matches("https?://\\S+")) banner("Open link?", arg,
                        () -> startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(arg))), () -> { });
                break;
            case "say":
                if (tts != null) tts.speak(arg, 0, null, "say");
                else tts = new android.speech.tts.TextToSpeech(this, status -> {
                    if (status == 0) tts.speak(arg, 0, null, "say");
                });
                break;
        }
    }

    private void reply(String text) {
        File tmp = new File(getFilesDir(), "api.tmp");
        try (FileWriter w = new FileWriter(tmp)) {
            w.write(text + "\n");
        } catch (IOException ignored) { }
        tmp.renameTo(new File(getFilesDir(), "api.out"));
    }

    private void torch(boolean on) {
        try {
            android.hardware.camera2.CameraManager cm =
                    getSystemService(android.hardware.camera2.CameraManager.class);
            cm.setTorchMode(cm.getCameraIdList()[0], on);
        } catch (Exception e) {
            toast("Torch not available");
        }
    }

    private void exportSettings() {
        try {
            org.json.JSONObject o = new org.json.JSONObject();
            o.put("theme", prefs.getInt("theme", 0));
            o.put("accent", prefs.getInt("accent", 0));
            o.put("font", prefs.getFloat("font", 13));
            o.put("fontfile", prefs.getString("fontfile", ""));
            o.put("keys", prefs.getString("keys", DEFAULT_KEYS));
            o.put("hideKeys", prefs.getBoolean("hideKeys", false));
            o.put("awake", prefs.getBoolean("awake", false));
            File out = new File(Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOWNLOADS), "rustdeck-settings.json");
            try (FileWriter w = new FileWriter(out)) {
                w.write(o.toString(2));
            }
            toast("Saved: " + out.getName());
        } catch (Exception e) {
            toast("Allow storage first: rust-setup-storage");
        }
    }

    private void importSettings() {
        try {
            File in = new File(Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOWNLOADS), "rustdeck-settings.json");
            String text;
            try (Scanner sc = new Scanner(in, "UTF-8")) {
                text = sc.useDelimiter("\\A").next();
            }
            org.json.JSONObject o = new org.json.JSONObject(text);
            SharedPreferences.Editor e = prefs.edit();
            e.putInt("theme", o.optInt("theme", 0));
            e.putInt("accent", o.optInt("accent", 0));
            e.putFloat("font", (float) o.optDouble("font", 13));
            e.putString("fontfile", o.optString("fontfile", ""));
            e.putString("keys", o.optString("keys", DEFAULT_KEYS));
            e.putBoolean("hideKeys", o.optBoolean("hideKeys", false));
            e.putBoolean("awake", o.optBoolean("awake", false));
            e.commit();
            apply();
            toast("Settings imported");
        } catch (Exception e) {
            toast("No rustdeck-settings.json in Download, or it is invalid");
        }
    }

    private void askStorage() {
        if (Build.VERSION.SDK_INT >= 30) {
            startActivity(new Intent("android.settings.MANAGE_APP_ALL_FILES_ACCESS_PERMISSION",
                    Uri.parse("package:" + getPackageName())));
        } else {
            requestPermissions(new String[]{"android.permission.WRITE_EXTERNAL_STORAGE"}, 1);
        }
    }

    private void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }

    private InputMethodManager keyboard() {
        return (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
    }

    @Override
    public void onBackPressed() {
        if (drawer.isDrawerOpen(Gravity.LEFT)) drawer.closeDrawers();
        else moveTaskToBack(true);
    }

    static final String DEFAULT_KEYS =
            "☰ ESC / - HOME ↑ END PGUP\nTAB CTRL ALT ENTER ← ↓ → PGDN";
    private boolean shift;
    private Button shiftKey;

    private void buildKeys() {
        keys.removeAllViews();
        ctrlKey = altKey = shiftKey = null;
        for (String line : prefs.getString("keys", DEFAULT_KEYS).split("\n")) {
            if (line.trim().isEmpty()) continue;
            LinearLayout row = new LinearLayout(this);
            for (String label : line.trim().split("\\s+")) {
                Button b = item(label, () -> press(label));
                b.setTextSize(12);
                b.setAllCaps(false);
                b.setPadding(0, 0, 0, 0);
                b.setMinWidth(0);
                b.setMinimumWidth(0);
                if (label.equals("CTRL")) ctrlKey = b;
                if (label.equals("ALT")) altKey = b;
                if (label.equals("SHIFT")) shiftKey = b;
                row.addView(b, new LinearLayout.LayoutParams(
                        getResources().getDisplayMetrics().widthPixels / 8, -2));
            }
            HorizontalScrollView slide = new HorizontalScrollView(this);
            slide.addView(row);
            keys.addView(slide);
        }
    }

    private void press(String label) {
        int code = 0;
        if (label.matches("F([1-9]|1[0-2])")) {
            code = KeyEvent.KEYCODE_F1 + Integer.parseInt(label.substring(1)) - 1;
        }
        switch (label) {
            case "☰": drawer.openDrawer(Gravity.LEFT); return;
            case "CTRL": ctrl = !ctrl; paint(); return;
            case "ALT": alt = !alt; paint(); return;
            case "SHIFT": shift = !shift; paint(); return;
            case "ESC": code = KeyEvent.KEYCODE_ESCAPE; break;
            case "TAB": code = KeyEvent.KEYCODE_TAB; break;
            case "ENTER": code = KeyEvent.KEYCODE_ENTER; break;
            case "BKSP": code = KeyEvent.KEYCODE_DEL; break;
            case "DEL": code = KeyEvent.KEYCODE_FORWARD_DEL; break;
            case "INS": code = KeyEvent.KEYCODE_INSERT; break;
            case "HOME": code = KeyEvent.KEYCODE_MOVE_HOME; break;
            case "END": code = KeyEvent.KEYCODE_MOVE_END; break;
            case "PGUP": code = KeyEvent.KEYCODE_PAGE_UP; break;
            case "PGDN": code = KeyEvent.KEYCODE_PAGE_DOWN; break;
            case "↑": code = KeyEvent.KEYCODE_DPAD_UP; break;
            case "↓": code = KeyEvent.KEYCODE_DPAD_DOWN; break;
            case "←": code = KeyEvent.KEYCODE_DPAD_LEFT; break;
            case "→": code = KeyEvent.KEYCODE_DPAD_RIGHT; break;
        }
        if (code == 0) {
            session.write(label.equals("SPACE") ? " " : label);
            return;
        }
        view.handleKeyCode(code, (ctrl ? KeyHandler.KEYMOD_CTRL : 0)
                | (alt ? KeyHandler.KEYMOD_ALT : 0) | (shift ? KeyHandler.KEYMOD_SHIFT : 0));
        ctrl = alt = shift = false;
        paint();
    }

    private void paint() {
        if (ctrlKey != null) ctrlKey.setTextColor(ctrl ? Color.GREEN : Color.WHITE);
        if (altKey != null) altKey.setTextColor(alt ? Color.GREEN : Color.WHITE);
        if (shiftKey != null) shiftKey.setTextColor(shift ? Color.GREEN : Color.WHITE);
    }

    private void theme() {
        String[][] themes = {{"#000000", "#FFFFFF"}, {"#1B1210", "#FFD9B0"},
                {"#000A00", "#4ADE80"}, {"#282A36", "#F8F8F2"}};
        String[] t = themes[prefs.getInt("theme", 0) % themes.length];
        Properties p = new Properties();
        p.setProperty("background", t[0]);
        p.setProperty("foreground", t[1]);
        p.setProperty("cursor", t[1]);
        String pick = HEX[prefs.getInt("accent", 0) % HEX.length];
        p.setProperty("color40", pick);
        p.setProperty("color208", pick);
        brand.setTextColor(Color.parseColor(pick));
        TerminalColors.COLOR_SCHEME.updateWith(p);
        for (TerminalSession s : sessions) {
            if (s.getEmulator() != null) s.getEmulator().mColors.reset();
        }
        view.setBackgroundColor(Color.parseColor(t[0]));
        view.onScreenUpdated();
    }

    public float onScale(float scale) {
        if (scale > 0.9f && scale < 1.1f) return scale;
        zoom(scale > 1 ? 1 : -1);
        return 1.0f;
    }
    public void onSingleTapUp(MotionEvent e) {
        view.requestFocus();
        keyboard().showSoftInput(view, 0);
    }
    public boolean shouldBackButtonBeMappedToEscape() { return false; }
    public boolean shouldEnforceCharBasedInput() { return true; }
    public boolean shouldUseCtrlSpaceWorkaround() { return false; }
    public boolean isTerminalViewSelected() { return true; }
    public void copyModeChanged(boolean copyMode) { }
    public boolean onKeyDown(int keyCode, KeyEvent e, TerminalSession s) { return false; }
    public boolean onKeyUp(int keyCode, KeyEvent e) { return false; }
    public boolean onLongPress(MotionEvent e) { return false; }
    public boolean readControlKey() { return ctrl; }
    public boolean readAltKey() { return alt; }
    public boolean readShiftKey() { return shift; }
    public boolean readFnKey() { return false; }
    public boolean onCodePoint(int codePoint, boolean ctrlDown, TerminalSession s) {
        ctrl = alt = false;
        paint();
        return false;
    }
    public void onEmulatorSet() { theme(); }

    public void onTextChanged(TerminalSession s) { if (s == session) view.onScreenUpdated(); }
    public void onTitleChanged(TerminalSession s) {
        String t = s.getTitle();
        if (t == null || !t.startsWith("rust:")) return;
        if (t.startsWith("rust:api:")) { api(s, t.substring(9)); return; }
        if (t.equals("rust:vibrate")) ((Vibrator) getSystemService(VIBRATOR_SERVICE)).vibrate(300);
        if (t.startsWith("rust:torch:")) torch(t.endsWith("on"));
        if (t.startsWith("rust:clip:")) onCopyTextToClipboard(s, t.substring(10));
        if (t.equals("rust:termux")) startActivity(new Intent(this, TermuxFilesActivity.class));
        if (t.equals("rust:preview")) startActivity(new Intent(this, PreviewActivity.class));
        else if (t.equals("rust:storage")) askStorage();
        else if (t.equals("rust:settings")) settings();
        else if (t.equals("rust:update")) checkUpdate(false);
        else if (t.equals("rust:about")) about();
        else if (t.startsWith("rust:toast:")) toast(t.substring(11));
    }
    public void onSessionFinished(TerminalSession s) {
        sessions.remove(s);
        if (sessions.isEmpty()) {
            stopService(new Intent(this, KeepService.class));
            finish();
        }
        else show(s == session ? sessions.get(sessions.size() - 1) : session);
    }
    public void onCopyTextToClipboard(TerminalSession s, String text) {
        ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE))
                .setPrimaryClip(ClipData.newPlainText("RustDeck", text));
    }
    public void onPasteTextFromClipboard(TerminalSession s) {
        ClipData clip = ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).getPrimaryClip();
        if (clip != null && session.getEmulator() != null) {
            session.getEmulator().paste(clip.getItemAt(0).coerceToText(this).toString());
        }
    }
    public void onBell(TerminalSession s) { }
    public void onColorsChanged(TerminalSession s) { }
    public void onTerminalCursorStateChange(boolean state) { }
    public void setTerminalShellPid(TerminalSession s, int pid) { }
    public Integer getTerminalCursorStyle() { return null; }

    public void logError(String tag, String m) { Log.e(tag, m); }
    public void logWarn(String tag, String m) { Log.w(tag, m); }
    public void logInfo(String tag, String m) { Log.i(tag, m); }
    public void logDebug(String tag, String m) { Log.d(tag, m); }
    public void logVerbose(String tag, String m) { Log.v(tag, m); }
    public void logStackTraceWithMessage(String tag, String m, Exception e) { Log.e(tag, m, e); }
    public void logStackTrace(String tag, Exception e) { Log.e(tag, "error", e); }
}
