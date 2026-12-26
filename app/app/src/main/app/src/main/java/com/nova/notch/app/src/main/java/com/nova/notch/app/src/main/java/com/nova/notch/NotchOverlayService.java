package com.nova.notch;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class NotchOverlayService extends Service {

    private WindowManager wm;
    private View pill;
    private TextView info;
    private final Handler handler = new Handler();

    private final Runnable update = new Runnable() {
        @Override
        public void run() {
            if (info != null) {
                Intent battery = registerReceiver(
                    null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED)
                );

                int level = battery == null ? 0 :
                    battery.getIntExtra("level", 0);

                String time = new SimpleDateFormat(
                    "HH:mm", Locale.getDefault()
                ).format(new Date());

                info.setText(time + "     " + level + "%");
            }

            handler.postDelayed(this, 30000);
        }
    };

    private int dp(float value) {
        return (int)(value *
            getResources().getDisplayMetrics().density);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        startForeground(12, createNotification());
    }

    private Notification createNotification() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(
                "nova_notch",
                "NOVA NOTCH",
                NotificationManager.IMPORTANCE_LOW
            );

            getSystemService(NotificationManager.class)
                .createNotificationChannel(channel);
        }

        return new Notification.Builder(this, "nova_notch")
            .setContentTitle("NOVA NOTCH")
            .setContentText("ناچ شناور فعال است")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        if (!android.provider.Settings.canDrawOverlays(this)) {
            stopSelf();
            return START_NOT_STICKY;
        }

        wm = (WindowManager)getSystemService(WINDOW_SERVICE);

        NeonNotchView frame = new NeonNotchView(this);

        info = new TextView(this);
        info.setTextColor(Color.WHITE);
        info.setTextSize(12);
        info.setGravity(Gravity.CENTER);

        frame.addView(info, new FrameLayout.LayoutParams(
            -1, -1
        ));

        pill = frame;

        WindowManager.LayoutParams params =
            new WindowManager.LayoutParams(
                dp(190),
                dp(42),
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                android.graphics.PixelFormat.TRANSLUCENT
            );

        params.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        params.y = dp(8);

        try {
            wm.addView(pill, params);
        } catch (Exception e) {
            stopSelf();
            return START_NOT_STICKY;
        }

        update.run();
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(update);

        if (wm != null && pill != null) {
            try {
                wm.removeView(pill);
            } catch (Exception ignored) {}
        }

        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
