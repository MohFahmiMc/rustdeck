package io.github.mohfahmimc.rustdeck;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;

public class LegalActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        String mode = getIntent().getStringExtra("mode");
        String title, body;
        if ("privacy".equals(mode)) {
            title = "Privacy Policy";
            body = "RustDeck does not collect, transmit or sell your personal data. "
                + "Everything you type or install runs on your own device.\n\n"
                + "- Terminal content, files and packages stay on your device.\n"
                + "- The AI Helper plugin sends only what you type to Anthropic's API, "
                + "using a key you provide. RustDeck does not see or store that key.\n"
                + "- Checking for updates contacts GitHub to read the latest release tag.\n"
                + "- No analytics, ads or trackers are included.\n\n"
                + "Contact: github.com/MohFahmiMc/rustdeck/issues";
        } else if ("terms".equals(mode)) {
            title = "Terms of Service";
            body = "RustDeck is provided as-is, without warranty of any kind. "
                + "You are responsible for what you install and run through it.\n\n"
                + "- Do not use RustDeck for illegal activity.\n"
                + "- Packages are downloaded from third-party mirrors; their content "
                + "is not reviewed by the RustDeck author.\n"
                + "- The author is not liable for data loss, device damage or any "
                + "other harm arising from use of this app.\n"
                + "- The app may stop working if Android, Termux or GitHub change "
                + "how they work.\n\n"
                + "By installing RustDeck you accept these terms.";
        } else {
            title = "Open Source Acknowledgments";
            body = "RustDeck is built on the work of these projects:\n\n"
                + "Termux (terminal-view, terminal-emulator, bootstrap, packages)\n"
                + "https://github.com/termux\nLicense: GPL-3.0 and Apache-2.0\n\n"
                + "proot\nhttps://github.com/termux/proot\nLicense: GPL-2.0\n\n"
                + "AndroidX (drawerlayout)\nhttps://developer.android.com/jetpack/androidx\n"
                + "License: Apache-2.0\n\n"
                + "org.json\nLicense: public domain / JSON license\n\n"
                + "RustDeck itself is licensed under GPL-3.0.\n"
                + "Full text: github.com/MohFahmiMc/rustdeck/blob/main/LICENSE";
        }
        setTitle(title);
        TextView t = new TextView(this);
        t.setText(body);
        t.setTextIsSelectable(true);
        t.setPadding(40, 40, 40, 20);
        t.setLineSpacing(6, 1.1f);
        Button open = new Button(this);
        open.setText("View on GitHub");
        open.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_VIEW,
                Uri.parse("https://github.com/MohFahmiMc/rustdeck"))));
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(0, 0, 0, 40);
        page.addView(t);
        page.addView(open);
        ScrollView scroll = new ScrollView(this);
        scroll.setFitsSystemWindows(true);
        scroll.addView(page);
        setContentView(scroll);
    }
}
