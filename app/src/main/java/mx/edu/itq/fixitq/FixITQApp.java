package mx.edu.itq.fixitq;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;

public class FixITQApp extends Application {
    public static final String CHANNEL_ID = "fixitq_channel";

    @Override
    public void onCreate() {
        super.onCreate();
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID, "Incidencias FixITQ", NotificationManager.IMPORTANCE_HIGH);
        channel.setDescription("Avisos de nuevas incidencias y cambios de estado");
        getSystemService(NotificationManager.class).createNotificationChannel(channel);
    }
}
