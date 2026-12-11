package mx.edu.itq.fixitq.util;

import java.util.regex.Pattern;

/** Reglas de validación puras (sin dependencias de Android) para poder probarlas con JUnit. */
public final class ValidationUtils {
    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private ValidationUtils() { }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL.matcher(email.trim()).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    public static boolean isValidName(String name) {
        return name != null && name.trim().length() >= 3;
    }

    public static boolean isValidTitle(String title) {
        if (title == null) return false;
        int len = title.trim().length();
        return len >= 5 && len <= 80;
    }

    public static boolean isValidDescription(String description) {
        if (description == null) return false;
        int len = description.trim().length();
        return len >= 10 && len <= 500;
    }

    public static boolean isValidCoordinates(double lat, double lng) {
        return lat >= -90 && lat <= 90 && lng >= -180 && lng <= 180
                && !(lat == 0 && lng == 0);
    }
}
