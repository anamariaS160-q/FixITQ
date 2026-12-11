package mx.edu.itq.fixitq.service;

import androidx.annotation.NonNull;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import mx.edu.itq.fixitq.repository.AuthRepository;
import mx.edu.itq.fixitq.util.NotificationHelper;

public class FixITQMessagingService extends FirebaseMessagingService {

    @Override
    public void onNewToken(@NonNull String token) {
        new AuthRepository().saveFcmToken(token);
    }

    /** Mensajes FCM con la app en primer plano (en segundo plano los muestra el sistema). */
    @Override
    public void onMessageReceived(@NonNull RemoteMessage message) {
        RemoteMessage.Notification n = message.getNotification();
        if (n == null) return;
        NotificationHelper.show(this, n.getTitle(), n.getBody());
    }
}
