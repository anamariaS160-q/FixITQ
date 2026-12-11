package mx.edu.itq.fixitq.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import mx.edu.itq.fixitq.R;
import mx.edu.itq.fixitq.databinding.ActivityMainBinding;
import mx.edu.itq.fixitq.model.Incident;
import mx.edu.itq.fixitq.model.User;
import mx.edu.itq.fixitq.util.NotificationHelper;
import mx.edu.itq.fixitq.viewmodel.IncidentViewModel;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding b;
    private IncidentViewModel vm;
    private IncidentAdapter adapter;
    private final Map<String, String> lastStatus = new HashMap<>();
    private boolean firstLoad = true;

    private final ActivityResultLauncher<String> notifPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> { });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        vm = new ViewModelProvider(this).get(IncidentViewModel.class);

        adapter = new IncidentAdapter(incident -> {
            Intent i = new Intent(this, DetailActivity.class);
            i.putExtra(DetailActivity.EXTRA_ID, incident.getId());
            startActivity(i);
        });
        b.recycler.setLayoutManager(new LinearLayoutManager(this));
        b.recycler.setAdapter(adapter);

        vm.getUser().observe(this, user -> {
            setTitle(user.isAdmin() ? R.string.all_reports_admin : R.string.my_reports);
            if (user.isAdmin()) vm.subscribeAdminTopic();
            vm.startListening(user);
        });
        vm.getIncidents().observe(this, list -> {
            adapter.submit(list);
            notifyChanges(list);
            b.tvEmpty.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
        });
        vm.getError().observe(this, m -> {
            if (m != null) { Toast.makeText(this, m, Toast.LENGTH_LONG).show(); vm.consumeError(); }
        });

        b.fabReport.setOnClickListener(v -> startActivity(new Intent(this, ReportActivity.class)));

        vm.loadProfile();
        askNotificationPermission();
    }

    /** Avisos locales: admin = nueva incidencia; estudiante = cambio de estado de su reporte. */
    private void notifyChanges(List<Incident> list) {
        User u = vm.getUser().getValue();
        if (list == null || u == null) return;
        if (!firstLoad) {
            for (Incident i : list) {
                String prev = lastStatus.get(i.getId());
                if (prev == null && u.isAdmin()) {
                    NotificationHelper.show(this, "Nueva incidencia", i.getCategory() + ": " + i.getTitle());
                } else if (prev != null && !prev.equals(i.getStatus()) && !u.isAdmin()) {
                    NotificationHelper.show(this, "Tu reporte cambió de estado",
                            "\"" + i.getTitle() + "\" ahora está: " + i.getStatus());
                }
            }
        }
        lastStatus.clear();
        for (Incident i : list) lastStatus.put(i.getId(), i.getStatus());
        firstLoad = false;
    }

    private void askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            vm.logout();
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
