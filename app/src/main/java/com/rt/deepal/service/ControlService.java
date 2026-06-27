package com.rt.deepal.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.rt.deepal.MainActivity;
import com.rt.deepal.R;
import com.rt.deepal.auth.LoginHelper;
import com.rt.deepal.car.CommandExecutor;
import com.rt.deepal.net.MobileController;

/**
 * Foreground-сервис: держит SSE-соединение и цикл состояний живыми в фоне.
 * Поток запуска: userId -> CommandExecutor.initialize -> MobileController.initializeWithToken.
 */
public class ControlService extends Service {
    private static final String TAG = "ControlService";
    private static final String CHANNEL_ID = "deepal_control";
    private static final int NOTIFICATION_ID = 1001;

    private boolean started = false;

    public static void start(Context context) {
        Intent intent = new Intent(context, ControlService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent);
        } else {
            context.startService(intent);
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        startForeground(NOTIFICATION_ID, buildNotification("Запуск управления..."));
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (!started) {
            started = true;
            bootstrap();
        }
        return START_STICKY;
    }

    private void bootstrap() {
        LoginHelper.resolveUserId(getApplicationContext(), userId -> {
            if (userId == null || userId.isEmpty()) {
                Log.e(TAG, "No userId — control bridge not started");
                updateNotification("Нет userId — повтор позже");
                return;
            }
            CommandExecutor.getInstance().initialize(getApplicationContext());
            MobileController.getInstance(getApplicationContext()).initializeWithToken();
            updateNotification("Подключено к мосту управления");
            Log.i(TAG, "✅ Control bridge started for userId=" + userId);
        });
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Deepal Control", NotificationManager.IMPORTANCE_LOW);
            channel.setDescription("Удалённое управление автомобилем");
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null) nm.createNotificationChannel(channel);
        }
    }

    private Notification buildNotification(String text) {
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Deepal управление")
                .setContentText(text)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setOngoing(true)
                .build();
    }

    private void updateNotification(String text) {
        NotificationManager nm = getSystemService(NotificationManager.class);
        if (nm != null) nm.notify(NOTIFICATION_ID, buildNotification(text));
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
