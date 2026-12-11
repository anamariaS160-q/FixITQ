package mx.edu.itq.fixitq.model;

import com.google.firebase.firestore.DocumentId;

public class User {
    public static final String ROLE_STUDENT = "student";
    public static final String ROLE_ADMIN = "admin";

    @DocumentId
    private String uid;
    private String name;
    private String email;
    private String role = ROLE_STUDENT;
    private String fcmToken;

    public User() { }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getFcmToken() { return fcmToken; }
    public void setFcmToken(String fcmToken) { this.fcmToken = fcmToken; }

    public boolean isAdmin() { return ROLE_ADMIN.equals(role); }
}
