
package com.nova.notch;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {

    private static final int REQUEST_NOTIFICATIONS = 1001;
    private LinearLayout root;
    private TextView overlayStatus;
    private TextView notificationStatus;

    private int bg = Color.rgb(10, 12, 20);
    private int panel = Color.rgb(22, 25, 38);
    private int accent = Color.rgb(0, 220, 190);
    private int white = Color.WHITE;
    private int muted = Color.rgb(160, 170, 190);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(bg);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(28), dp(22), dp(28));
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("NOVA NOTCH");
        title.setTextColor(accent);
        title.setTextSize(29);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("ناچ هوشمند و نئون متحرک اندروید");
        subtitle.setTextColor(muted);
        subtitle.setTextSize(14);
        subtitle.setGravity(Gravity.CENTER);
        addSpace(8);
        root.addView(subtitle);

        addSpace(28);
        addSection("وضعیت دسترسی‌ها");

        overlayStatus = addStatus("مجوز نمایش روی برنامه‌ها");
        notificationStatus = addStatus("دسترسی اعلان‌ها");

        addSpace(24);
        addSection("کنترل ناچ");

        addButton("فعال‌سازی ناچ", accent, v -> startNotch());
        addButton("توقف ناچ", Color.rgb(190, 65, 85), v -> {
            stopService(new Intent(this, NotchOverlayService.class));
            refreshStatus();
        });

        addSpace(20);
        addSection("تنظیم دسترسی‌ها");

        addButton("فعال‌سازی نمایش شناور", panel, v -> {
            if (!Settings.canDrawOverlays(this)) {
                Intent intent = new Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())
                );
                startActivity(intent);
            } else {
                refreshStatus();
            }
        });

        addButton("فعال‌سازی دسترسی اعلان‌ها", panel, v -> {
            startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
        });

        addSpace(28);

        TextView footer = new TextView(this);
        footer.setText("NOVA NOTCH  •  نسخه 1.0\nساخته‌شده برای استفاده شخصی");
        footer.setTextColor(muted);
        footer.setTextSize(11);
        footer.setGravity(Gravity.CENTER);
        root.addView(footer);

        setContentView(scroll);
        refreshStatus();
    }

    private void startNotch() {
        if (!Settings.canDrawOverlays(this)) {
            startActivity(new Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName())
            ));
            return;
        }

        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                new String[]{Manifest.permission.POST_NOTIFICATIONS},
                REQUEST_NOTIFICATIONS
            );
            return;
        }

        Intent service = new Intent(this, NotchOverlayService.class);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(service);
        } else {
            startService(service);
        }

        refreshStatus();
    }

    @Override
    public void onRequestPermissionsResult(
        int requestCode,
        String[] permissions,
        int[] grantResults
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_NOTIFICATIONS &&
            grantResults.length > 0 &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startNotch();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStatus();
    }

    private void refreshStatus() {
        if (overlayStatus == null || notificationStatus == null) return;

        boolean overlay = Settings.canDrawOverlays(this);
        overlayStatus.setText(
            "نمایش شناور: " + (overlay ? "فعال" : "غیرفعال")
        );
        overlayStatus.setTextColor(overlay ? accent : Color.rgb(255, 110, 110));

        boolean listener = false;
        String enabled = Settings.Secure.getString(
            getContentResolver(),
            "enabled_notification_listeners"
        );

        if (enabled != null) {
            listener = enabled.contains(getPackageName());
        }

        notificationStatus.setText(
            "دسترسی اعلان‌ها: " + (listener ? "فعال" : "غیرفعال")
        );
        notificationStatus.setTextColor(
            listener ? accent : Color.rgb(255, 110, 110)
        );
    }

    private TextView addStatus(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextColor(white);
        view.setTextSize(14);
        view.setPadding(dp(15), dp(14), dp(15), dp(14));
        view.setBackgroundColor(panel);

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = dp(8);
        root.addView(view, params);

        return view;
    }

    private void addSection(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextColor(white);
        view.setTextSize(17);
        view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        view.setPadding(0, 0, 0, dp(12));
        root.addView(view);
    }

    private void addButton(
        String text,
        int color,
        View.OnClickListener listener
    ) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextColor(white);
        button.setTextSize(14);
        button.setAllCaps(false);
        button.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(color)
        );
        button.setOnClickListener(listener);

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(-1, dp(52));
        params.bottomMargin = dp(10);
        root.addView(button, params);
    }

    private void addSpace(int height) {
        View space = new View(this);
        root.addView(space, new LinearLayout.LayoutParams(1, dp(height)));
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }
}
