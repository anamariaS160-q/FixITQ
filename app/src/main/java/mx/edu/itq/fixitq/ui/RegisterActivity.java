package mx.edu.itq.fixitq.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import mx.edu.itq.fixitq.R;
import mx.edu.itq.fixitq.databinding.ActivityRegisterBinding;
import mx.edu.itq.fixitq.util.ValidationUtils;
import mx.edu.itq.fixitq.viewmodel.AuthViewModel;

public class RegisterActivity extends AppCompatActivity {
    private ActivityRegisterBinding b;
    private AuthViewModel vm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        setTitle(R.string.register_title);
        vm = new ViewModelProvider(this).get(AuthViewModel.class);

        vm.getLoading().observe(this, l -> {
            b.progress.setVisibility(l ? View.VISIBLE : View.GONE);
            b.btnRegister.setEnabled(!l);
        });
        vm.getError().observe(this, m -> {
            if (m != null) { Toast.makeText(this, m, Toast.LENGTH_LONG).show(); vm.consumeError(); }
        });
        vm.getSuccess().observe(this, ok -> {
            if (ok) {
                Intent i = new Intent(this, MainActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(i);
            }
        });

        b.btnRegister.setOnClickListener(v -> {
            String name = String.valueOf(b.etName.getText());
            String email = String.valueOf(b.etEmail.getText());
            String pass = String.valueOf(b.etPassword.getText());
            b.tilName.setError(null);
            b.tilEmail.setError(null);
            b.tilPassword.setError(null);
            boolean ok = true;
            if (!ValidationUtils.isValidName(name)) {
                b.tilName.setError(getString(R.string.error_invalid_name)); ok = false;
            }
            if (!ValidationUtils.isValidEmail(email)) {
                b.tilEmail.setError(getString(R.string.error_invalid_email)); ok = false;
            }
            if (!ValidationUtils.isValidPassword(pass)) {
                b.tilPassword.setError(getString(R.string.error_invalid_password)); ok = false;
            }
            if (ok) vm.register(name, email, pass);
        });
        b.btnGoLogin.setOnClickListener(v -> finish());
    }
}
