package mx.edu.itq.fixitq.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import mx.edu.itq.fixitq.R;
import mx.edu.itq.fixitq.databinding.ActivityLoginBinding;
import mx.edu.itq.fixitq.util.ValidationUtils;
import mx.edu.itq.fixitq.viewmodel.AuthViewModel;

public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding b;
    private AuthViewModel vm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        vm = new ViewModelProvider(this).get(AuthViewModel.class);
        if (vm.isLoggedIn()) { goMain(); return; }

        b = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        setTitle(R.string.login_title);

        vm.getLoading().observe(this, l -> {
            b.progress.setVisibility(l ? View.VISIBLE : View.GONE);
            b.btnLogin.setEnabled(!l);
        });
        vm.getError().observe(this, m -> {
            if (m != null) { Toast.makeText(this, m, Toast.LENGTH_LONG).show(); vm.consumeError(); }
        });
        vm.getSuccess().observe(this, ok -> { if (ok) goMain(); });

        b.btnLogin.setOnClickListener(v -> {
            String email = String.valueOf(b.etEmail.getText());
            String pass = String.valueOf(b.etPassword.getText());
            b.tilEmail.setError(null);
            b.tilPassword.setError(null);
            boolean ok = true;
            if (!ValidationUtils.isValidEmail(email)) {
                b.tilEmail.setError(getString(R.string.error_invalid_email));
                ok = false;
            }
            if (!ValidationUtils.isValidPassword(pass)) {
                b.tilPassword.setError(getString(R.string.error_invalid_password));
                ok = false;
            }
            if (ok) vm.login(email, pass);
        });
        b.btnGoRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void goMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
