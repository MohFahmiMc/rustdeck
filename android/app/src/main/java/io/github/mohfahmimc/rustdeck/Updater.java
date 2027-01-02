package io.github.mohfahmimc.rustdeck;

import android.app.*;
import android.content.*;
import android.content.pm.PackageInstaller;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import java.io.*;
import java.net.*;
import java.util.function.Consumer;

class Updater {
    private static boolean busy;

    static void install(Activity a, String url, Consumer<String> log) {
        if (!a.getPackageManager().canRequestPackageInstalls()) {
            log.accept("Allow installs, then run: rust-update\r\n");
            a.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:" + a.getPackageName())));
            return;
        }
        if (busy) return;
        busy = true;
        new Thread(() -> {
            try {
                HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
                long total = c.getContentLengthLong(), done = 0;
                PackageInstaller pi = a.getPackageManager().getPackageInstaller();
                int id = pi.createSession(new PackageInstaller.SessionParams(
                        PackageInstaller.SessionParams.MODE_FULL_INSTALL));
                try (PackageInstaller.Session s = pi.openSession(id)) {
                    try (InputStream in = c.getInputStream();
                         OutputStream out = s.openWrite("apk", 0, -1)) {
                        byte[] buf = new byte[65536];
                        int n, last = -1;
                        while ((n = in.read(buf)) > 0) {
                            out.write(buf, 0, n);
                            done += n;
                            int pct = total > 0 ? (int) (done * 100 / total) : 0;
                            if (pct != last) {
                                last = pct;
                                String full = "████████████████████", empty = "░░░░░░░░░░░░░░░░░░░░";
                                int f = pct / 5;
                                char spin = "⠋⠙⠹⠸⠼⠴⠦⠧⠇⠏".charAt(pct % 10);
                                log.accept("\r  \u001b[38;5;208m" + spin + " \u001b[38;5;40m" + full.substring(0, f)
                                        + empty.substring(f) + "\u001b[0m " + pct + "%");
                            }
                        }
                        s.fsync(out);
                    }
                    log.accept("\r\n\r\n  \u001b[38;5;40m✓ Downloaded\u001b[0m\r\n  Tap Install. Your packages stay.\r\n");
                    a.getSharedPreferences("MainActivity", android.content.Context.MODE_PRIVATE)
                            .edit().putBoolean("got_update", true).apply();
                    int flags = PendingIntent.FLAG_UPDATE_CURRENT
                            | (Build.VERSION.SDK_INT >= 31 ? PendingIntent.FLAG_MUTABLE : 0);
                    s.commit(PendingIntent.getActivity(a, 2,
                            new Intent(a, MainActivity.class).setAction("install"), flags)
                            .getIntentSender());
                }
            } catch (Exception e) {
                log.accept("\r\nUpdate failed: " + e.getMessage() + "\r\n");
            }
            busy = false;
        }).start();
    }
}
