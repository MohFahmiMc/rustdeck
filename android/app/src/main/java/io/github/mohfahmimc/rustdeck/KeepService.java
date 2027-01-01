package io.github.mohfahmimc.rustdeck;

import android.app.*;
import android.content.Intent;
import android.os.IBinder;

public class KeepService extends Service {
    @Override
    public int onStartCommand(Intent intent, int flags, int id) {
        if (intent != null && "exit".equals(intent.getAction())) {
            stopForeground(true);
            stopSelf();
            android.os.Process.killProcess(android.os.Process.myPid());
        }
        getSystemService(NotificationManager.class).createNotificationChannel(
                new NotificationChannel("run", "Sessions", NotificationManager.IMPORTANCE_LOW));
        PendingIntent open = PendingIntent.getActivity(this, 0,
                new Intent(this, MainActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP), PendingIntent.FLAG_IMMUTABLE);
        PendingIntent exit = PendingIntent.getService(this, 1,
                new Intent(this, KeepService.class).setAction("exit"), PendingIntent.FLAG_IMMUTABLE);
        startForeground(1, new Notification.Builder(this, "run")
                .setSmallIcon(R.drawable.icon)
                .setContentTitle("RustDeck is running")
                .setContentIntent(open)
                .addAction(new Notification.Action.Builder(null, "Exit", exit).build())
                .build());
        return START_NOT_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}
