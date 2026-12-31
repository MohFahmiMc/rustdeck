package io.github.mohfahmimc.rustdeck;

import android.app.Activity;
import android.content.Intent;
import android.graphics.*;
import android.net.Uri;
import android.os.*;
import android.system.Os;
import android.text.*;
import android.text.style.ForegroundColorSpan;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import java.io.*;
import java.util.regex.*;

public class MainActivity extends Activity {
    static { System.loadLibrary("rustdeck"); }
    private static native int openShell();

    private static final Pattern ANSI = Pattern.compile("\u001B\\[([0-9;?]*)([A-Za-z])");
    private static final int[] COLORS = {Color.GRAY, Color.RED, Color.GREEN, Color.YELLOW,
            0xFF5C9DFF, Color.MAGENTA, Color.CYAN, Color.WHITE};

    private TextView out;
    private ScrollView scroll;
    private ParcelFileDescriptor pty;
    private OutputStream writer;
    private int color = Color.WHITE;
    private String pending = "";

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        out = new TextView(this);
        out.setTypeface(Typeface.MONOSPACE);
        out.setTextColor(Color.WHITE);
        out.setTextIsSelectable(true);
        scroll = new ScrollView(this);
        scroll.addView(out);

        EditText in = new EditText(this);
        in.setTypeface(Typeface.MONOSPACE);
        in.setTextColor(0xFFFF8700);
        in.setSingleLine(true);
        in.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        in.setImeOptions(EditorInfo.IME_ACTION_SEND);
        in.setOnEditorActionListener((v, id, e) -> {
            send(in.getText() + "\n");
            in.setText("");
            return true;
        });

        LinearLayout keys = new LinearLayout(this);
        key(keys, "CTRL+C", () -> send("\u0003"));
        key(keys, "CTRL+D", () -> send("\u0004"));
        key(keys, "CLEAR", () -> out.setText(""));
        key(keys, "STORAGE", this::storage);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        root.addView(keys);
        root.addView(in);
        root.setFitsSystemWindows(true);
        setContentView(root);
        start();
    }

    private void key(LinearLayout row, String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(11);
        b.setOnClickListener(v -> action.run());
        row.addView(b, new LinearLayout.LayoutParams(0, -2, 1));
    }

    private void start() {
        try {
            File home = getFilesDir();
            File rc = new File(home, ".rustdeckrc");
            if (!rc.exists()) {
                try (FileWriter w = new FileWriter(rc)) {
                    w.write("E=$(printf '\\033')\n"
                        + "PS1=\"${E}[38;5;208mdeck${E}[0m \\$PWD > \"\n"
                        + "alias ll='ls -la'\n"
                        + "alias sd='cd /sdcard'\n"
                        + "echo \"${E}[38;5;208mWelcome to RustDeck${E}[0m by MohFahmiMc\"\n"
                        + "echo 'Tap STORAGE, then type: sd'\n");
                }
            }
            Os.setenv("HOME", home.getPath(), true);
            Os.setenv("ENV", rc.getPath(), true);
            Os.setenv("TERM", "dumb", true);
            int fd = openShell();
            if (fd < 0) throw new IOException("cannot open terminal");
            pty = ParcelFileDescriptor.adoptFd(fd);
            writer = new FileOutputStream(pty.getFileDescriptor());
            new Thread(this::read).start();
        } catch (Exception e) {
            print(e + "\n");
        }
    }

    private void read() {
        char[] buf = new char[4096];
        try (Reader r = new InputStreamReader(new FileInputStream(pty.getFileDescriptor()))) {
            int n;
            while ((n = r.read(buf)) > 0) {
                String text = new String(buf, 0, n);
                runOnUiThread(() -> print(text));
            }
        } catch (IOException ignored) {
        }
    }

    private void send(String s) {
        try {
            writer.write(s.getBytes());
        } catch (Exception e) {
            print("shell closed, restart the app\n");
        }
    }

    private void print(String chunk) {
        String text = pending + chunk.replace("\r", "");
        pending = "";
        int esc = text.lastIndexOf(27);
        if (esc >= 0 && !ANSI.matcher(text.substring(esc)).lookingAt()) {
            pending = text.substring(esc);
            text = text.substring(0, esc);
        }
        Matcher m = ANSI.matcher(text);
        int from = 0;
        while (m.find()) {
            add(text.substring(from, m.start()));
            if (m.group(2).equals("m")) setColor(m.group(1));
            from = m.end();
        }
        add(text.substring(from));
        if (out.length() > 20000) {
            out.setText(out.getText().subSequence(out.length() - 15000, out.length()));
        }
        scroll.post(() -> scroll.fullScroll(ScrollView.FOCUS_DOWN));
    }

    private void add(String s) {
        SpannableString span = new SpannableString(s);
        span.setSpan(new ForegroundColorSpan(color), 0, s.length(), 0);
        out.append(span);
    }

    private void setColor(String codes) {
        if (codes.startsWith("38;5;208")) { color = 0xFFFF8700; return; }
        for (String c : codes.split(";")) {
            int n = c.matches("\\d{1,3}") ? Integer.parseInt(c) : 0;
            if (n == 0 || n == 39) color = Color.WHITE;
            else if (n >= 30 && n <= 37) color = COLORS[n - 30];
            else if (n >= 90 && n <= 97) color = COLORS[n - 90];
        }
    }

    private void storage() {
        if (Build.VERSION.SDK_INT >= 30) {
            startActivity(new Intent("android.settings.MANAGE_APP_ALL_FILES_ACCESS_PERMISSION",
                    Uri.parse("package:" + getPackageName())));
        } else {
            requestPermissions(new String[]{"android.permission.WRITE_EXTERNAL_STORAGE"}, 1);
        }
    }

    @Override
    protected void onDestroy() {
        try { if (pty != null) pty.close(); } catch (IOException ignored) { }
        super.onDestroy();
    }
}
