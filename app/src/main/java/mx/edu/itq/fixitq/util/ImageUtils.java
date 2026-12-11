package mx.edu.itq.fixitq.util;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.util.Base64;

import androidx.exifinterface.media.ExifInterface;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;

/** Comprime la foto de la cámara y la convierte a Base64 para guardarla en Firestore (límite 1 MiB por documento). */
public final class ImageUtils {
    private static final int MAX_SIDE = 800;
    private static final int JPEG_QUALITY = 65;

    private ImageUtils() { }

    public static String fileToBase64(File file) throws IOException {
        String path = file.getAbsolutePath();

        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, bounds);
        int sample = 1;
        while (Math.max(bounds.outWidth, bounds.outHeight) / sample > MAX_SIDE * 2) sample *= 2;

        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sample;
        Bitmap bmp = BitmapFactory.decodeFile(path, opts);
        if (bmp == null) throw new IOException("No se pudo leer la foto");

        int rotation = 0;
        int orientation = new ExifInterface(path)
                .getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
        if (orientation == ExifInterface.ORIENTATION_ROTATE_90) rotation = 90;
        else if (orientation == ExifInterface.ORIENTATION_ROTATE_180) rotation = 180;
        else if (orientation == ExifInterface.ORIENTATION_ROTATE_270) rotation = 270;

        float scale = Math.min(1f, (float) MAX_SIDE / Math.max(bmp.getWidth(), bmp.getHeight()));
        Matrix m = new Matrix();
        m.postScale(scale, scale);
        m.postRotate(rotation);
        Bitmap out = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), m, true);

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        out.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, bos);
        return Base64.encodeToString(bos.toByteArray(), Base64.NO_WRAP);
    }

    /** Devuelve los bytes de la imagen o null si no hay foto. */
    public static byte[] base64ToBytes(String b64) {
        if (b64 == null || b64.isEmpty()) return null;
        try {
            return Base64.decode(b64, Base64.NO_WRAP);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
