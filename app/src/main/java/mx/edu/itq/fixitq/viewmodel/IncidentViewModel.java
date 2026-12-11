package mx.edu.itq.fixitq.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;

import mx.edu.itq.fixitq.model.Incident;
import mx.edu.itq.fixitq.model.User;
import mx.edu.itq.fixitq.repository.AuthRepository;
import mx.edu.itq.fixitq.repository.IncidentRepository;
import mx.edu.itq.fixitq.util.Callback;

public class IncidentViewModel extends ViewModel {
    private final AuthRepository authRepo = new AuthRepository();
    private final IncidentRepository repo = new IncidentRepository();

    private final MutableLiveData<User> user = new MutableLiveData<>();
    private final MediatorLiveData<List<Incident>> incidents = new MediatorLiveData<>();
    private LiveData<List<Incident>> currentSource;

    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> saved = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<Boolean> statusUpdated = new MutableLiveData<>(false);

    public LiveData<User> getUser() { return user; }
    public LiveData<List<Incident>> getIncidents() { return incidents; }
    public LiveData<Boolean> getLoading() { return loading; }
    public LiveData<Boolean> getSaved() { return saved; }
    public LiveData<String> getError() { return error; }
    public LiveData<Boolean> getStatusUpdated() { return statusUpdated; }
    public void consumeError() { error.setValue(null); }
    public void consumeStatusUpdated() { statusUpdated.setValue(false); }

    public void loadProfile() {
        if (user.getValue() != null) return;
        authRepo.loadProfile(new Callback<User>() {
            @Override public void onSuccess(User u) { user.setValue(u); }
            @Override public void onError(String m) { error.setValue(m); }
        });
    }

    /** Escucha las incidencias según el rol del usuario (admin = todas, alumno = propias). */
    public void startListening(User u) {
        if (currentSource != null) incidents.removeSource(currentSource);
        currentSource = repo.listenIncidents(u);
        incidents.addSource(currentSource, incidents::setValue);
    }

    public LiveData<Incident> getIncident(String id) { return repo.listenIncident(id); }

    public void createIncident(Incident incident) {
        loading.setValue(true);
        repo.create(incident, new Callback<Void>() {
            @Override public void onSuccess(Void r) { loading.setValue(false); saved.setValue(true); }
            @Override public void onError(String m) { loading.setValue(false); error.setValue(m); }
        });
    }

    public void updateStatus(String id, String status) {
        loading.setValue(true);
        repo.updateStatus(id, status, new Callback<Void>() {
            @Override public void onSuccess(Void r) { loading.setValue(false); statusUpdated.setValue(true); }
            @Override public void onError(String m) { loading.setValue(false); error.setValue(m); }
        });
    }

    public void subscribeAdminTopic() { authRepo.subscribeAdminTopic(); }
    public void logout() { authRepo.logout(); }
}
