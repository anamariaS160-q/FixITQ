package mx.edu.itq.fixitq.util;

public interface Callback<T> {
    void onSuccess(T result);
    void onError(String message);
}
