package io.ionic.starter;

import android.app.*;
import android.content.*;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.util.Log;
import android.widget.Toast;

import androidx.core.app.NotificationCompat;

public class LibreLinkNotificationListener extends NotificationListenerService {

    private static MediaPlayer mediaPlayer;
    private static final String TAG = "GLUCOSA_ALERT";

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "Servicio creado");
    }

    @Override
    public void onListenerConnected() {
        super.onListenerConnected();
        Log.d(TAG, "Conectado a notificaciones");
        Toast.makeText(this, "✅ Monitoreo ACTIVO", Toast.LENGTH_LONG).show();

        // Iniciar servicio foreground
        startForegroundService();
    }

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        String packageName = sbn.getPackageName();
        Log.d(TAG, "Notificación de: " + packageName);

        // Verificar si es LibreLink
        if (packageName == null || !packageName.toLowerCase().contains("libre")) {
            return;
        }

        // Extraer contenido
        String title = getExtra(sbn, "android.title");
        String text = getExtra(sbn, "android.text");

        Log.d(TAG, "Título: " + title);
        Log.d(TAG, "Texto: " + text);

        // Procesar
        processNotification(title, text);
    }

    private String getExtra(StatusBarNotification sbn, String key) {
        try {
            CharSequence cs = sbn.getNotification().extras.getCharSequence(key);
            return cs != null ? cs.toString() : "";
        } catch (Exception e) {
            return "";
        }
    }

    private void processNotification(String title, String text) {
        String content = (title + " " + text).toLowerCase();

        // Buscar alertas
        boolean isAlert = content.contains("baja") ||
                         content.contains("low") ||
                         content.contains("alta") ||
                         content.contains("high") ||
                         content.contains("glucosa") ||
                         content.contains("↓") ||
                         content.contains("↑");

        if (!isAlert) {
            Log.d(TAG, "No es alerta de glucosa");
            return;
        }

        Log.d(TAG, "🚨 ¡ALERTA DETECTADA!");

        // Verificar si la alarma está activa
        SharedPreferences prefs = getSharedPreferences("alarm_prefs", MODE_PRIVATE);
        boolean alarmEnabled = prefs.getBoolean("enabled", true);

        if (!alarmEnabled) {
            Log.d(TAG, "Alarma desactivada por usuario");
            return;
        }

        // Activar alarma
        playAlarm();

        // Mostrar notificación
        showAlarmNotification(title, text);

        // Toast
        Toast.makeText(this, "🚨 ALERTA DE GLUCOSA", Toast.LENGTH_LONG).show();
    }

    private void playAlarm() {
        try {
            // Detener si ya está sonando
            stopAlarm();

            // Configurar audio
            AudioManager audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
            int maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM);
            audioManager.setStreamVolume(AudioManager.STREAM_ALARM, maxVolume, 0);

            // Crear media player
            mediaPlayer = new MediaPlayer();
            mediaPlayer.setAudioAttributes(
                new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            );

            // Usar alarma del sistema
            Uri alarmSound = Settings.System.DEFAULT_ALARM_ALERT_URI;
            mediaPlayer.setDataSource(this, alarmSound);
            mediaPlayer.setLooping(true);
            mediaPlayer.prepare();
            mediaPlayer.start();

            Log.d(TAG, "Alarma activada");

            // Detener automáticamente después de 30 segundos
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                stopAlarm();
                Log.d(TAG, "Alarma detenida automáticamente");
            }, 30000);

        } catch (Exception e) {
            Log.e(TAG, "Error en alarma: " + e.getMessage());
        }
    }

    public static void stopAlarm() {
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
                mediaPlayer.release();
            } catch (Exception e) {
                Log.e(TAG, "Error deteniendo alarma: " + e.getMessage());
            }
            mediaPlayer = null;
        }
    }

    private void showAlarmNotification(String title, String text) {
        try {
            String channelId = "alarm_channel";

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                NotificationChannel channel = new NotificationChannel(
                    channelId,
                    "Alertas",
                    NotificationManager.IMPORTANCE_HIGH
                );
                getSystemService(NotificationManager.class).createNotificationChannel(channel);
            }

            // Intent para detener alarma
            Intent stopIntent = new Intent(this, StopAlarmReceiver.class);
            PendingIntent stopPendingIntent = PendingIntent.getBroadcast(
                this, 0, stopIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            Notification notification = new NotificationCompat.Builder(this, channelId)
                .setContentTitle("🚨 Alerta de Glucosa")
                .setContentText(title)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setOngoing(true)
                .addAction(R.mipmap.ic_launcher, "DETENER", stopPendingIntent)
                .build();

            NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            manager.notify(1000, notification);

        } catch (Exception e) {
            Log.e(TAG, "Error notificación: " + e.getMessage());
        }
    }

    private void startForegroundService() {
        try {
            String channelId = "monitor_channel";

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                NotificationChannel channel = new NotificationChannel(
                    channelId,
                    "Monitor",
                    NotificationManager.IMPORTANCE_LOW
                );
                getSystemService(NotificationManager.class).createNotificationChannel(channel);
            }

            Notification notification = new NotificationCompat.Builder(this, channelId)
                .setContentTitle("📊 Monitoreo LibreLink")
                .setContentText("Escuchando alertas...")
                .setSmallIcon(R.mipmap.ic_launcher)
                .setOngoing(true)
                .build();

            startForeground(1, notification);

        } catch (Exception e) {
            Log.e(TAG, "Error foreground: " + e.getMessage());
        }
    }

    @Override
    public void onDestroy() {
        stopAlarm();
        super.onDestroy();
    }
}
