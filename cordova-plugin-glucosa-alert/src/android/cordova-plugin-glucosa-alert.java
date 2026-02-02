package io.ionic.starter;

import org.apache.cordova.CallbackContext;
import org.apache.cordova.CordovaPlugin;
import org.json.JSONArray;
import org.json.JSONException;

import android.content.Context;
import android.util.Log;

public class GlucoseAlert extends CordovaPlugin {
    private static final String TAG = "GlucoseAlertPlugin";

    @Override
    public boolean execute(String action, JSONArray args, CallbackContext callbackContext) throws JSONException {
        Log.d(TAG, "Ejecutando acción: " + action);

        try {
            Context context = this.cordova.getActivity().getApplicationContext();

            switch (action) {
                case "setAlarmEnabled":
                    boolean enabled = args.getBoolean(0);
                    Log.d(TAG, "Cambiando estado alarma a: " + enabled);

                    // Guardar en preferencias
                    LibreLinkNotificationListener.AlarmSettings.setEnabled(context, enabled);

                    // Si se desactiva, detener alarma
                    if (!enabled) {
                        LibreLinkNotificationListener.AlarmPlayer.stop();
                    }

                    callbackContext.success();
                    return true;

                case "stopAlarm":
                    Log.d(TAG, "Deteniendo alarma...");
                    LibreLinkNotificationListener.AlarmPlayer.stop();
                    callbackContext.success();
                    return true;

                case "getAlarmState":
                    boolean isEnabled = LibreLinkNotificationListener.AlarmSettings.isEnabled(context);
                    Log.d(TAG, "Estado alarma: " + isEnabled);
                    callbackContext.success(isEnabled ? 1 : 0);
                    return true;

                case "isAlarmPlaying":
                    // Necesitarás agregar un método estático en AlarmPlayer para verificar
                    boolean isPlaying = LibreLinkNotificationListener.AlarmPlayer.isAlarmPlaying();
                    callbackContext.success(isPlaying ? 1 : 0);
                    return true;

                default:
                    Log.e(TAG, "Acción desconocida: " + action);
                    callbackContext.error("Acción desconocida: " + action);
                    return false;
            }

        } catch (Exception e) {
            Log.e(TAG, "Error: " + e.getMessage(), e);
            callbackContext.error("Error: " + e.getMessage());
            return false;
        }
    }
}
