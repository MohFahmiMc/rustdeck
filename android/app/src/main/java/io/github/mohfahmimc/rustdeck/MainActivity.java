package io.github.mohfahmimc.rustdeck;

import android.app.Activity;
import android.content.*;
import android.graphics.Color;
import android.net.Uri;
import android.os.*;
import android.util.Log;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import com.termux.terminal.*;
import com.termux.view.*;
import java.io.*;
import java.util.*;
import androidx.drawerlayout.widget.DrawerLayout;

public class MainActivity extends Activity implements TerminalViewClient, TerminalSessionClient {
    private TerminalView view;
    private TerminalSession session;
    private final List<TerminalSession> sessions = new ArrayList<>();
    private DrawerLayout drawer;
    private LinearLayout list;
    private float font;
    private boolean ctrl, alt;
    private Button ctrlKey, altKey;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        view = new TerminalView(this, null);
        view.setTerminalViewClient(this);
        font = 13 * getResources().getDisplayMetrics().density;
        view.setTextSize((int) font);
        view.setFocusable(true);
        view.setFocusableInTouchMode(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);
        root.setFitsSystemWindows(true);
        root.addView(view, new LinearLayout.LayoutParams(-1, 0, 1));
        root.addView(row("ESC", "/", "-", "|", "HOME", "↑", "END", "PGUP"));
        root.addView(row("TAB", "CTRL", "ALT", "ENTER", "←", "↓", "→", "PGDN"));
        setContentView(menu(root));

        start();
        view.requestFocus();
        askStorage();
    }

    private void start() {
        File home = getFilesDir();
        File rc = new File(home, ".deckrc");
        File storage = new File(home, "storage");
        storage.mkdirs();
        String[][] links = {{"shared", ""}, {"downloads", "/Download"},
                {"dcim", "/DCIM"}, {"music", "/Music"}};
        for (String[] l : links) {
            try {
                android.system.Os.symlink("/storage/emulated/0" + l[1],
                        new File(storage, l[0]).getPath());
            } catch (android.system.ErrnoException ignored) { }
        }
        try (FileWriter w = new FileWriter(rc)) {
            w.write("HOME=$(cd \"$HOME\" && pwd -P); cd\n"
                + "p() { case $PWD in (\"$HOME\"*) print -rn -- \"~${PWD#$HOME}\";; "
                + "(*) print -rn -- \"$PWD\";; esac; }\n"
                + "E=$(print '\\033'); S=$(print '\\001'); R=$(print '\\r')\n"
                + "PS1=\"$S$R$S$E[1;32m$S\\$(p)$S$E[0m$S \\$ \"\n"
                + "alias ls='ls --color=auto'\n"
                + "alias ll='ls -la'\n"
                + "alias nano='" + getApplicationInfo().nativeLibraryDir + "/libnano.so'\n"
                + "echo 'Welcome to RustDeck!'\n"
                + "[ -f ~/.myrc ] && . ~/.myrc\n");
        } catch (IOException e) {
            Toast.makeText(this, e.toString(), Toast.LENGTH_LONG).show();
        }
        Map<String, String> env = new HashMap<>(System.getenv());
        env.put("HOME", home.getPath());
        env.put("ENV", rc.getPath());
        env.put("TERM", "xterm-256color");
        env.put("TMPDIR", getCacheDir().getPath());
        List<String> list = new ArrayList<>();
        for (Map.Entry<String, String> e : env.entrySet()) list.add(e.getKey() + "=" + e.getValue());

        session = new TerminalSession("/system/bin/sh", home.getPath(),
                new String[]{"sh"}, list.toArray(new String[0]), 2000, this);
        sessions.add(session);
        show(session);
    }

    private View menu(View main) {
        drawer = new DrawerLayout(this);
        drawer.setFitsSystemWindows(true);
        drawer.addView(main, new DrawerLayout.LayoutParams(-1, -1));

        LinearLayout side = new LinearLayout(this);
        side.setOrientation(LinearLayout.VERTICAL);
        side.setBackgroundColor(Color.BLACK);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        ScrollView sc = new ScrollView(this);
        sc.addView(list);
        side.addView(sc, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout bottom = new LinearLayout(this);
        bottom.addView(item("KEYBOARD", () -> {
            drawer.closeDrawers();
            ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE)).toggleSoftInput(0, 0);
        }), new LinearLayout.LayoutParams(0, -2, 1));
        bottom.addView(item("NEW SESSION", () -> {
            start();
            drawer.closeDrawers();
        }), new LinearLayout.LayoutParams(0, -2, 1));
        side.addView(bottom);

        DrawerLayout.LayoutParams lp = new DrawerLayout.LayoutParams(
                (int) (260 * getResources().getDisplayMetrics().density), -1);
        lp.gravity = Gravity.LEFT;
        drawer.addView(side, lp);
        return drawer;
    }

    private Button item(String text, Runnable action) {
        Button b = new Button(this, null, android.R.attr.borderlessButtonStyle);
        b.setText(text);
        b.setTextColor(0xFF4ADE80);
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
            Button b = item("[" + (i + 1) + "]", () -> { show(t); drawer.closeDrawers(); });
            if (t == s) b.setBackgroundColor(0xFF333333);
            list.addView(b);
        }
    }

    @Override
    public void onBackPressed() {
        if (drawer.isDrawerOpen(Gravity.LEFT)) drawer.closeDrawers();
        else super.onBackPressed();
    }

    private LinearLayout row(String... labels) {
        LinearLayout row = new LinearLayout(this);
        for (String label : labels) {
            Button b = new Button(this, null, android.R.attr.borderlessButtonStyle);
            b.setText(label);
            b.setTextSize(12);
            b.setTextColor(0xFF4ADE80);
            b.setPadding(0, 0, 0, 0);
            b.setMinWidth(0);
            b.setMinimumWidth(0);
            b.setOnClickListener(v -> press(label));
            if (label.equals("CTRL")) ctrlKey = b;
            if (label.equals("ALT")) altKey = b;
            row.addView(b, new LinearLayout.LayoutParams(0, -2, 1));
        }
        return row;
    }

    private void press(String label) {
        int code = 0;
        switch (label) {
            case "CTRL": ctrl = !ctrl; paint(); return;
            case "ALT": alt = !alt; paint(); return;
            case "ESC": code = KeyEvent.KEYCODE_ESCAPE; break;
            case "TAB": code = KeyEvent.KEYCODE_TAB; break;
            case "ENTER": code = KeyEvent.KEYCODE_ENTER; break;
            case "HOME": code = KeyEvent.KEYCODE_MOVE_HOME; break;
            case "END": code = KeyEvent.KEYCODE_MOVE_END; break;
            case "PGUP": code = KeyEvent.KEYCODE_PAGE_UP; break;
            case "PGDN": code = KeyEvent.KEYCODE_PAGE_DOWN; break;
            case "↑": code = KeyEvent.KEYCODE_DPAD_UP; break;
            case "↓": code = KeyEvent.KEYCODE_DPAD_DOWN; break;
            case "←": code = KeyEvent.KEYCODE_DPAD_LEFT; break;
            case "→": code = KeyEvent.KEYCODE_DPAD_RIGHT; break;
            default: session.write(label); return;
        }
        int mods = (ctrl ? KeyHandler.KEYMOD_CTRL : 0) | (alt ? KeyHandler.KEYMOD_ALT : 0);
        view.handleKeyCode(code, mods);
        ctrl = alt = false;
        paint();
    }

    private void paint() {
        ctrlKey.setTextColor(ctrl ? Color.WHITE : 0xFF4ADE80);
        altKey.setTextColor(alt ? Color.WHITE : 0xFF4ADE80);
    }

    private void askStorage() {
        SharedPreferences prefs = getPreferences(MODE_PRIVATE);
        if (prefs.getBoolean("asked", false)) return;
        prefs.edit().putBoolean("asked", true).apply();
        if (Build.VERSION.SDK_INT >= 30) {
            startActivity(new Intent("android.settings.MANAGE_APP_ALL_FILES_ACCESS_PERMISSION",
                    Uri.parse("package:" + getPackageName())));
        } else {
            requestPermissions(new String[]{"android.permission.WRITE_EXTERNAL_STORAGE"}, 1);
        }
    }

    // terminal view
    public float onScale(float scale) {
        if (scale > 0.9f && scale < 1.1f) return scale;
        float d = getResources().getDisplayMetrics().density;
        font = Math.max(7 * d, Math.min(32 * d, font * (scale > 1 ? 1.1f : 0.9f)));
        view.setTextSize((int) font);
        return 1.0f;
    }
    public void onSingleTapUp(MotionEvent e) {
        view.requestFocus();
        ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE)).showSoftInput(view, 0);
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
    public boolean readShiftKey() { return false; }
    public boolean readFnKey() { return false; }
    public boolean onCodePoint(int codePoint, boolean ctrlDown, TerminalSession s) {
        ctrl = alt = false;
        paint();
        return false;
    }
    public void onEmulatorSet() { }

    // terminal session
    public void onTextChanged(TerminalSession s) { if (s == session) view.onScreenUpdated(); }
    public void onTitleChanged(TerminalSession s) { }
    public void onSessionFinished(TerminalSession s) {
        sessions.remove(s);
        if (sessions.isEmpty()) finish();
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

    // logs
    public void logError(String tag, String m) { Log.e(tag, m); }
    public void logWarn(String tag, String m) { Log.w(tag, m); }
    public void logInfo(String tag, String m) { Log.i(tag, m); }
    public void logDebug(String tag, String m) { Log.d(tag, m); }
    public void logVerbose(String tag, String m) { Log.v(tag, m); }
    public void logStackTraceWithMessage(String tag, String m, Exception e) { Log.e(tag, m, e); }
    public void logStackTrace(String tag, Exception e) { Log.e(tag, "error", e); }
}
