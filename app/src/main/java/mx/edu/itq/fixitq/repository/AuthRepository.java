package mx.edu.itq.fixitq.repository;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.HashMap;
import java.util.Map;

import mx.edu.itq.fixitq.model.User;
import mx.edu.itq.fixitq.util.Callback;

public class AuthRepository {
    public static final String ADMIN_TOPIC = "admins";

    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public boolean isLoggedIn() { return auth.getCurrentUser() != null; }

    public String getUid() {
        return auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
    }

    public void login(String email, String password, Callback<Void> cb) {
        auth.signInWithEmailAndPassword(email.trim(), password)
                .addOnSuccessListener(r -> { saveFcmToken(); cb.onSuccess(null); })
                .addOnFailureListener(e -> cb.onError(friendly(e)));
    }

    public void register(String name, String email, String password, Callback<Void> cb) {
        auth.createUserWithEmailAndPassword(email.trim(), password)
                .addOnSuccessListener(r -> {
                    String uid = r.getUser().getUid();
                    Map<String, Object> data = new HashMap<>();
                    data.put("name", name.trim());
                    data.put("email", email.trim());
                    data.put("role", User.ROLE_STUDENT);
                    db.collection("users").document(uid).set(data)
                            .addOnSuccessListener(v -> { saveFcmToken(); cb.onSuccess(null); })
                            .addOnFailureListener(e -> cb.onError(friendly(e)));
                })
                .addOnFailureListener(e -> cb.onError(friendly(e)));
    }

    public void loadProfile(Callback<User> cb) {
        String uid = getUid();
        if (uid == null) { cb.onError("Sesión no iniciada"); return; }
        db.collection("users").document(uid).get()
                .addOnSuccessListener(snap -> {
                    User u = snap.toObject(User.class);
                    if (u == null) cb.onError("Perfil no encontrado");
                    else cb.onSuccess(u);
                })
                .addOnFailureListener(e -> cb.onError(friendly(e)));
    }

    public void saveFcmToken() {
        FirebaseMessaging.getInstance().getToken()
                .addOnSuccessListener(this::saveFcmToken);
    }

    public void saveFcmToken(String token) {
        String uid = getUid();
        if (uid != null && token != null) {
            db.collection("users").document(uid).update("fcmToken", token);
        }
    }

    public void subscribeAdminTopic() {
        FirebaseMessaging.getInstance().subscribeToTopic(ADMIN_TOPIC);
    }

    public void logout() {
        FirebaseMessaging.getInstance().unsubscribeFromTopic(ADMIN_TOPIC);
        auth.signOut();
    }

    private String friendly(Exception e) {
        if (e instanceof FirebaseAuthInvalidCredentialsException
                || e instanceof FirebaseAuthInvalidUserException) {
            return "Correo o contraseña incorrectos";
        }
        if (e instanceof FirebaseAuthUserCollisionException) {
            return "Ese correo ya está registrado";
        }
        return e.getLocalizedMessage() != null ? e.getLocalizedMessage() : "Error desconocido";
    }
}
