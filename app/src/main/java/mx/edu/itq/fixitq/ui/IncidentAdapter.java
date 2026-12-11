package mx.edu.itq.fixitq.ui;

import android.content.Context;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

import mx.edu.itq.fixitq.R;
import mx.edu.itq.fixitq.databinding.ItemIncidentBinding;
import mx.edu.itq.fixitq.model.Incident;
import mx.edu.itq.fixitq.util.ImageUtils;

public class IncidentAdapter extends RecyclerView.Adapter<IncidentAdapter.VH> {
    public interface OnClick { void onClick(Incident incident); }

    private final List<Incident> items = new ArrayList<>();
    private final OnClick listener;

    public IncidentAdapter(OnClick listener) { this.listener = listener; }

    public void submit(List<Incident> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    /** Color según el estado (reutilizado por la pantalla de detalle). */
    public static int statusColor(Context c, String status) {
        int res = R.color.status_pending;
        if (Incident.STATUS_IN_PROGRESS.equals(status)) res = R.color.status_progress;
        else if (Incident.STATUS_RESOLVED.equals(status)) res = R.color.status_resolved;
        return ContextCompat.getColor(c, res);
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemIncidentBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Incident i = items.get(position);
        ItemIncidentBinding b = h.b;
        b.tvTitle.setText(i.getTitle());
        b.tvCategory.setText(i.getCategory());
        b.tvDate.setText(i.getCreatedAt() == null ? "…"
                : DateFormat.format("dd/MM/yyyy HH:mm", i.getCreatedAt()));
        b.tvStatus.setText(i.getStatus());
        b.tvStatus.setTextColor(statusColor(b.getRoot().getContext(), i.getStatus()));
        byte[] photo = ImageUtils.base64ToBytes(i.getPhotoBase64());
        if (photo != null) Glide.with(b.imgThumb).load(photo).centerCrop().into(b.imgThumb);
        else b.imgThumb.setImageDrawable(null);
        b.getRoot().setOnClickListener(v -> listener.onClick(i));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final ItemIncidentBinding b;
        VH(ItemIncidentBinding b) { super(b.getRoot()); this.b = b; }
    }
}
