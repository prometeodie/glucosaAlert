package io.ionic.starter;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.widget.Toast;

public class StopAlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d("GLUCOSA_ALERT", "Deteniendo alarma");
        LibreLinkNotificationListener.stopAlarm();
        Toast.makeText(context, "Alarma detenida", Toast.LENGTH_SHORT).show();
    }
}
