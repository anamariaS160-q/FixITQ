package mx.edu.itq.fixitq.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import mx.edu.itq.fixitq.repository.AuthRepository;
import mx.edu.itq.fixitq.util.Callback;

public class AuthViewModel extends ViewModel {
    private final AuthRepository repo = new AuthRepository();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> success = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();

    public LiveData<Boolean> getLoading() { return loading; }
    public LiveData<Boolean> getSuccess() { return success; }
    public LiveData<String> getError() { return error; }
    public boolean isLoggedIn() { return repo.isLoggedIn(); }
    public void consumeError() { error.setValue(null); }

    private final Callback<Void> callback = new Callback<Void>() {
        @Override public void onSuccess(Void r) { loading.setValue(false); success.setValue(true); }
        @Override public void onError(String m) { loading.setValue(false); error.setValue(m); }
    };

    public void login(String email, String password) {
        loading.setValue(true);
        repo.login(email, password, callback);
    }

    public void register(String name, String email, String password) {
        loading.setValue(true);
        repo.register(name, email, password, callback);
    }
}
