package mx.edu.itq.fixitq.model;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.ServerTimestamp;

import java.util.Date;

public class Incident {
    public static final String STATUS_PENDING = "Pendiente";
    public static final String STATUS_IN_PROGRESS = "En proceso";
    public static final String STATUS_RESOLVED = "Resuelta";
    public static final String[] ALL_STATUSES = {STATUS_PENDING, STATUS_IN_PROGRESS, STATUS_RESOLVED};

    @DocumentId
    private String id;
    private String title;
    private String description;
    private String category;
    private String status = STATUS_PENDING;
    private String photoBase64;
    private String reporterId;
    private String reporterName;
    private double latitude;
    private double longitude;
    @ServerTimestamp
    private Date createdAt;

    public Incident() { }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getPhotoBase64() { return photoBase64; }
    public void setPhotoBase64(String photoBase64) { this.photoBase64 = photoBase64; }
    public String getReporterId() { return reporterId; }
    public void setReporterId(String reporterId) { this.reporterId = reporterId; }
    public String getReporterName() { return reporterName; }
    public void setReporterName(String reporterName) { this.reporterName = reporterName; }
    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}
