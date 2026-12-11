package mx.edu.itq.fixitq.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;

import java.util.Locale;

import mx.edu.itq.fixitq.R;
import mx.edu.itq.fixitq.databinding.ActivityDetailBinding;
import mx.edu.itq.fixitq.model.Incident;
import mx.edu.itq.fixitq.util.ImageUtils;
import mx.edu.itq.fixitq.viewmodel.IncidentViewModel;

public class DetailActivity extends AppCompatActivity {
    public static final String EXTRA_ID = "incident_id";

    private ActivityDetailBinding b;
    private IncidentViewModel vm;
    private Incident current;
    private String incidentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityDetailBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        setTitle(R.string.detail_title);

        incidentId = getIntent().getStringExtra(EXTRA_ID);
        if (incidentId == null) { finish(); return; }
        vm = new ViewModelProvider(this).get(IncidentViewModel.class);

        b.spStatus.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, Incident.ALL_STATUSES));

        vm.loadProfile();
        vm.getUser().observe(this, u ->
                b.adminPanel.setVisibility(u.isAdmin() ? View.VISIBLE : View.GONE));

        vm.getIncident(incidentId).observe(this, this::render);

        vm.getError().observe(this, m -> {
            if (m != null) { Toast.makeText(this, m, Toast.LENGTH_LONG).show(); vm.consumeError(); }
        });
        vm.getStatusUpdated().observe(this, ok -> {
            if (ok) {
                Toast.makeText(this, R.string.status_updated, Toast.LENGTH_SHORT).show();
                vm.consumeStatusUpdated();
            }
        });

        b.btnUpdateStatus.setOnClickListener(v ->
                vm.updateStatus(incidentId, String.valueOf(b.spStatus.getSelectedItem())));
        b.btnMap.setOnClickListener(v -> openMap());
    }

    private void render(Incident i) {
        current = i;
        b.tvTitle.setText(i.getTitle());
        b.tvDescription.setText(i.getDescription());
        b.tvCategory.setText(i.getCategory());
        b.tvReporter.setText(i.getReporterName());
        b.tvStatus.setText(i.getStatus());
        b.tvStatus.setTextColor(IncidentAdapter.statusColor(this, i.getStatus()));
        b.tvDate.setText(i.getCreatedAt() == null ? "…"
                : DateFormat.format("dd/MM/yyyy HH:mm", i.getCreatedAt()));
        b.tvCoords.setText(String.format(Locale.US, "%.5f, %.5f", i.getLatitude(), i.getLongitude()));
        byte[] photo = ImageUtils.base64ToBytes(i.getPhotoBase64());
        if (photo != null) Glide.with(this).load(photo).into(b.imgPhoto);
        else b.imgPhoto.setImageDrawable(null);
        for (int k = 0; k < Incident.ALL_STATUSES.length; k++) {
            if (Incident.ALL_STATUSES[k].equals(i.getStatus())) b.spStatus.setSelection(k);
        }
    }

    private void openMap() {
        if (current == null) return;
        Uri uri = Uri.parse(String.format(Locale.US, "geo:%f,%f?q=%f,%f(%s)",
                current.getLatitude(), current.getLongitude(),
                current.getLatitude(), current.getLongitude(),
                Uri.encode(current.getTitle())));
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        if (intent.resolveActivity(getPackageManager()) != null) startActivity(intent);
        else Toast.makeText(this, R.string.no_map_app, Toast.LENGTH_LONG).show();
    }
}
