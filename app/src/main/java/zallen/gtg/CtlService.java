package zallen.gtg;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class CtlService extends Service {

    private ScheduledExecutorService scheduler;
    private SocketClient client;
    private CommandHandler handler;

    @Override
    public void onCreate() {
        super.onCreate();
        startForeground(1, buildNotification());
        handler = new CommandHandler(this);
        client = new SocketClient();
        scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(this::loop, 0, 2, TimeUnit.SECONDS);
    }

    private Notification buildNotification() {
        String ch = "zallen_channel";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel c = new NotificationChannel(ch, "System", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(c);
        }
        return new Notification.Builder(this, ch)
                .setContentTitle("Zallen GTG")
                .setContentText("Running")
                .setSmallIcon(android.R.drawable.stat_notify_sync)
                .build();
    }

    private void loop() {
        if (client == null) client = new SocketClient();
        if (!client.isConnected()) {
            if (!client.connect()) return;
        }
        String cmd = client.readLine();
        if (cmd == null) {
            client.close();
            return;
        }
        String result = handler.handle(cmd);
        client.send(result);
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }

    @Override
    public void onDestroy() {
        if (scheduler != null) scheduler.shutdownNow();
        super.onDestroy();
    }
}
