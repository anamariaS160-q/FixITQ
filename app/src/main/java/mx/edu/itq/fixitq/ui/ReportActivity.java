package mx.edu.itq.fixitq.ui;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.firebase.auth.FirebaseAuth;

import java.io.File;
import java.io.IOException;
import java.util.Map;

import mx.edu.itq.fixitq.R;
import mx.edu.itq.fixitq.databinding.ActivityReportBinding;
import mx.edu.itq.fixitq.model.Incident;
import mx.edu.itq.fixitq.model.User;
import mx.edu.itq.fixitq.util.ImageUtils;
import mx.edu.itq.fixitq.util.ValidationUtils;
import mx.edu.itq.fixitq.viewmodel.IncidentViewModel;

public class ReportActivity extends AppCompatActivity {
    private ActivityReportBinding b;
    private IncidentViewModel vm;
    private FusedLocationProviderClient fused;

    private Uri pendingUri;
    private File pendingFile;
    private String photoBase64;
    private Double lat, lng;

    private final ActivityResultLauncher<Uri> takePicture =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), ok -> {
                if (ok) {
                    Glide.with(this).load(pendingFile).centerCrop().into(b.imgPreview);
                    processPhoto(pendingFile);
                }
            });

    private final ActivityResultLauncher<String> cameraPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) launchCamera();
                else Toast.makeText(this, R.string.error_camera_denied, Toast.LENGTH_LONG).show();
            });

    private final ActivityResultLauncher<String[]> locationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),
                    (Map<String, Boolean> result) -> {
                        if (Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_FINE_LOCATION))
                                || Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_COARSE_LOCATION))) {
                            fetchLocation();
                        } else {
                            Toast.makeText(this, R.string.error_location_denied, Toast.LENGTH_LONG).show();
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityReportBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        setTitle(R.string.report_title);

        vm = new ViewModelProvider(this).get(IncidentViewModel.class);
        fused = LocationServices.getFusedLocationProviderClient(this);
        vm.loadProfile();

        b.spCategory.setAdapter(ArrayAdapter.createFromResource(this, R.array.categories,
                android.R.layout.simple_spinner_dropdown_item));

        vm.getLoading().observe(this, l -> {
            b.progress.setVisibility(l ? View.VISIBLE : View.GONE);
            b.btnSubmit.setEnabled(!l);
        });
        vm.getError().observe(this, m -> {
            if (m != null) { Toast.makeText(this, m, Toast.LENGTH_LONG).show(); vm.consumeError(); }
        });
        vm.getSaved().observe(this, ok -> {
            if (ok) {
                Toast.makeText(this, R.string.report_sent, Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        b.btnPhoto.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED) launchCamera();
            else cameraPermission.launch(Manifest.permission.CAMERA);
        });
        b.btnLocation.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED) fetchLocation();
            else locationPermission.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION});
        });
        b.btnSubmit.setOnClickListener(v -> submit());
    }

    private void launchCamera() {
        try {
            File dir = new File(getCacheDir(), "photos");
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
            File f = File.createTempFile("incident_", ".jpg", dir);
            pendingFile = f;
            pendingUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", f);
            takePicture.launch(pendingUri);
        } catch (IOException e) {
            Toast.makeText(this, e.getLocalizedMessage(), Toast.LENGTH_LONG).show();
        }
    }

    /** Comprime y convierte la foto a Base64 en un hilo aparte. */
    private void processPhoto(File file) {
        photoBase64 = null;
        b.btnSubmit.setEnabled(false);
        new Thread(() -> {
            String result = null;
            try {
                result = ImageUtils.fileToBase64(file);
            } catch (IOException ignored) { }
            final String r = result;
            runOnUiThread(() -> {
                photoBase64 = r;
                b.btnSubmit.setEnabled(true);
                if (r == null) {
                    Toast.makeText(this, R.string.error_photo_required, Toast.LENGTH_LONG).show();
                }
            });
        }).start();
    }

    @SuppressLint("MissingPermission")
    private void fetchLocation() {
        fused.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener(loc -> {
                    if (loc == null) {
                        Toast.makeText(this, R.string.error_location_unavailable, Toast.LENGTH_LONG).show();
                        return;
                    }
                    lat = loc.getLatitude();
                    lng = loc.getLongitude();
                    b.tvLocation.setText(getString(R.string.location_fmt, lat, lng));
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, R.string.error_location_unavailable, Toast.LENGTH_LONG).show());
    }

    private void submit() {
        String title = String.valueOf(b.etTitle.getText());
        String desc = String.valueOf(b.etDescription.getText());
        b.tilTitle.setError(null);
        b.tilDescription.setError(null);

        if (!ValidationUtils.isValidTitle(title)) {
            b.tilTitle.setError(getString(R.string.error_invalid_title)); return;
        }
        if (!ValidationUtils.isValidDescription(desc)) {
            b.tilDescription.setError(getString(R.string.error_invalid_description)); return;
        }
        if (photoBase64 == null) {
            Toast.makeText(this, R.string.error_photo_required, Toast.LENGTH_LONG).show(); return;
        }
        if (lat == null || lng == null || !ValidationUtils.isValidCoordinates(lat, lng)) {
            Toast.makeText(this, R.string.error_location_required, Toast.LENGTH_LONG).show(); return;
        }

        User u = vm.getUser().getValue();
        Incident inc = new Incident();
        inc.setTitle(title.trim());
        inc.setDescription(desc.trim());
        inc.setCategory(String.valueOf(b.spCategory.getSelectedItem()));
        inc.setLatitude(lat);
        inc.setLongitude(lng);
        inc.setReporterId(FirebaseAuth.getInstance().getUid());
        inc.setReporterName(u != null ? u.getName() : "Anónimo");
        inc.setPhotoBase64(photoBase64);
        vm.createIncident(inc);
    }
}
