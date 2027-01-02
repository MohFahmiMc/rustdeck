package io.github.mohfahmimc.rustdeck;

import android.app.Activity;
import android.os.Bundle;
import android.widget.*;
import java.io.*;
import java.util.Scanner;

public class VersionActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setTitle("Version & Changelog");
        String version = "?";
        try {
            version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception ignored) { }
        StringBuilder log = new StringBuilder("RustDeck v" + version + "\n\n");
        try (InputStream in = getAssets().open("CHANGELOG.md");
             Scanner sc = new Scanner(in, "UTF-8")) {
            log.append(sc.useDelimiter("\\A").next());
        } catch (IOException e) {
            log.append("Changelog not bundled with this build.");
        }
        TextView t = new TextView(this);
        t.setText(log.toString());
        t.setTextIsSelectable(true);
        t.setPadding(40, 40, 40, 60);
        t.setLineSpacing(6, 1.1f);
        ScrollView scroll = new ScrollView(this);
        scroll.setFitsSystemWindows(true);
        scroll.addView(t);
        setContentView(scroll);
    }
}
