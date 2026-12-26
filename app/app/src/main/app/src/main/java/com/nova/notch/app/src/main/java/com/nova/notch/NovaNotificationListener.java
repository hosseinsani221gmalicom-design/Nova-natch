package com.nova.notch;

import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

public class NovaNotificationListener extends NotificationListenerService {

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        if (sbn == null || sbn.getNotification() == null) return;

        CharSequence title =
            sbn.getNotification().extras.getCharSequence("android.title");

        CharSequence text =
            sbn.getNotification().extras.getCharSequence("android.text");

        getSharedPreferences("nova", MODE_PRIVATE)
            .edit()
            .putString(
                "last_notice",
                (title == null ? "" : title.toString()) + " " +
                (text == null ? "" : text.toString())
            )
            .apply();
    }
}
