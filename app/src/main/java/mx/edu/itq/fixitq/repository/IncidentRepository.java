package mx.edu.itq.fixitq.repository;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

import java.util.Collections;
import java.util.Date;
import java.util.List;

import mx.edu.itq.fixitq.model.Incident;
import mx.edu.itq.fixitq.model.User;
import mx.edu.itq.fixitq.util.Callback;

public class IncidentRepository {
    private static final String COLLECTION = "incidents";

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    /** Admin ve todas; el estudiante solo las suyas. Tiempo real vía SnapshotListener. */
    public LiveData<List<Incident>> listenIncidents(User user) {
        Query q = db.collection(COLLECTION);
        if (!user.isAdmin()) q = q.whereEqualTo("reporterId", user.getUid());
        return new QueryLiveData(q);
    }

    public LiveData<Incident> listenIncident(String id) {
        return new DocLiveData(db.collection(COLLECTION).document(id));
    }

    /** La foto ya viene comprimida en Base64 dentro del propio documento (sin Storage). */
    public void create(Incident incident, Callback<Void> cb) {
        incident.setStatus(Incident.STATUS_PENDING);
        db.collection(COLLECTION).document().set(incident)
                .addOnSuccessListener(v -> cb.onSuccess(null))
                .addOnFailureListener(e -> cb.onError(e.getLocalizedMessage()));
    }

    public void updateStatus(String id, String status, Callback<Void> cb) {
        db.collection(COLLECTION).document(id).update("status", status)
                .addOnSuccessListener(v -> cb.onSuccess(null))
                .addOnFailureListener(e -> cb.onError(e.getLocalizedMessage()));
    }

    // ---- LiveData que registran/quitan el listener según el ciclo de vida ----

    private static class QueryLiveData extends LiveData<List<Incident>> {
        private final Query query;
        private ListenerRegistration registration;

        QueryLiveData(Query query) { this.query = query; }

        @Override
        protected void onActive() {
            registration = query.addSnapshotListener((snap, e) -> {
                if (snap == null) return;
                List<Incident> list = snap.toObjects(Incident.class);
                Collections.sort(list, (a, b) -> {
                    Date da = a.getCreatedAt(), dbb = b.getCreatedAt();
                    if (da == null && dbb == null) return 0;
                    if (da == null) return -1;   // pendiente de timestamp = más nueva
                    if (dbb == null) return 1;
                    return dbb.compareTo(da);
                });
                setValue(list);
            });
        }

        @Override
        protected void onInactive() {
            if (registration != null) { registration.remove(); registration = null; }
        }
    }

    private static class DocLiveData extends LiveData<Incident> {
        private final DocumentReference ref;
        private ListenerRegistration registration;

        DocLiveData(@NonNull DocumentReference ref) { this.ref = ref; }

        @Override
        protected void onActive() {
            registration = ref.addSnapshotListener((snap, e) -> {
                if (snap != null && snap.exists()) setValue(snap.toObject(Incident.class));
            });
        }

        @Override
        protected void onInactive() {
            if (registration != null) { registration.remove(); registration = null; }
        }
    }
}
