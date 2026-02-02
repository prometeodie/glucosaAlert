package io.ionic.starter;

import android.app.NotificationManager;
import android.content.Context;

public class NotificationUtils {

    public static final int ALARM_NOTIFICATION_ID = 1000;

    public static void cancelAlarmNotification(Context context) {
        NotificationManager manager =
            (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        manager.cancel(ALARM_NOTIFICATION_ID);
    }
}
