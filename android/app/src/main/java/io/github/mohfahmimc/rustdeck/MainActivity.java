package io.github.mohfahmimc.rustdeck;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import java.io.*;

public class MainActivity extends Activity {
    private TextView out;
    private ScrollView scroll;
    private Process shell;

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
        in.setTextColor(Color.rgb(255, 135, 0));
        in.setHint("command");
        in.setHintTextColor(Color.GRAY);
        in.setSingleLine(true);
        in.setImeOptions(EditorInfo.IME_ACTION_SEND);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);
        root.setPadding(16, 16, 16, 16);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        root.addView(in);
        setContentView(root);

        print("Welcome to RustDeck\nby MohFahmiMc\n\n");
        try {
            ProcessBuilder pb = new ProcessBuilder("/system/bin/sh");
            pb.directory(getFilesDir());
            pb.environment().put("HOME", getFilesDir().getPath());
            pb.redirectErrorStream(true);
            shell = pb.start();
            new Thread(this::read).start();
        } catch (IOException e) {
            print(e + "\n");
        }

        in.setOnEditorActionListener((v, id, event) -> {
            String cmd = in.getText().toString();
            in.setText("");
            if (cmd.equals("clear")) {
                out.setText("");
                return true;
            }
            print("$ " + cmd + "\n");
            try {
                shell.getOutputStream().write((cmd + "\n").getBytes());
                shell.getOutputStream().flush();
            } catch (Exception e) {
                print("shell closed, restart the app\n");
            }
            return true;
        });
    }

    private void read() {
        byte[] buf = new byte[4096];
        try (InputStream s = shell.getInputStream()) {
            int n;
            while ((n = s.read(buf)) > 0) {
                String text = new String(buf, 0, n);
                runOnUiThread(() -> print(text));
            }
        } catch (IOException ignored) {
        }
    }

    private void print(String text) {
        out.append(text);
        if (out.length() > 20000) {
            out.setText(out.getText().subSequence(out.length() - 15000, out.length()));
        }
        scroll.post(() -> scroll.fullScroll(ScrollView.FOCUS_DOWN));
    }

    @Override
    protected void onDestroy() {
        if (shell != null) shell.destroy();
        super.onDestroy();
    }
}
