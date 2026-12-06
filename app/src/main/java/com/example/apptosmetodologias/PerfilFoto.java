package com.example.apptosmetodologias;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.widget.ImageView;

import androidx.annotation.DrawableRes;

import com.google.android.material.imageview.ShapeableImageView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/**
 * Foto de perfil del usuario con sesión iniciada. Se copia (reducida) al
 * almacenamiento interno de la app, así no depende del permiso ni de que la
 * imagen original siga existiendo. Una foto por usuario.
 */
public final class PerfilFoto {

    private static final int LADO_MAXIMO_PX = 720;

    private PerfilFoto() {
    }

    private static File archivo(Context c) {
        String email = UsuariosHelper.getSesionEmail(c);
        String clave = Integer.toHexString((email == null ? "" : email.trim().toLowerCase()).hashCode());
        return new File(c.getFilesDir(), "foto_perfil_" + clave + ".jpg");
    }

    /** Lee la imagen elegida, la reduce, corrige la rotación y la guarda. Llamar fuera del hilo principal. */
    public static boolean guardar(Context c, Uri uri) {
        try {
            BitmapFactory.Options opciones = new BitmapFactory.Options();
            opciones.inJustDecodeBounds = true;
            try (InputStream in = c.getContentResolver().openInputStream(uri)) {
                BitmapFactory.decodeStream(in, null, opciones);
            }
            if (opciones.outWidth <= 0 || opciones.outHeight <= 0) return false;

            int muestreo = 1;
            while (opciones.outWidth / (muestreo * 2) >= LADO_MAXIMO_PX
                    && opciones.outHeight / (muestreo * 2) >= LADO_MAXIMO_PX) {
                muestreo *= 2;
            }
            opciones.inJustDecodeBounds = false;
            opciones.inSampleSize = muestreo;

            Bitmap bitmap;
            try (InputStream in = c.getContentResolver().openInputStream(uri)) {
                bitmap = BitmapFactory.decodeStream(in, null, opciones);
            }
            if (bitmap == null) return false;

            int grados = 0;
            try (InputStream in = c.getContentResolver().openInputStream(uri)) {
                int orientacion = new ExifInterface(in).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
                if (orientacion == ExifInterface.ORIENTATION_ROTATE_90) grados = 90;
                else if (orientacion == ExifInterface.ORIENTATION_ROTATE_180) grados = 180;
                else if (orientacion == ExifInterface.ORIENTATION_ROTATE_270) grados = 270;
            } catch (Exception ignored) {
                // sin EXIF: se deja tal cual
            }
            if (grados != 0) {
                Matrix m = new Matrix();
                m.postRotate(grados);
                bitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), m, true);
            }

            try (FileOutputStream out = new FileOutputStream(archivo(c))) {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** Pone la foto guardada en el avatar (sin aro) o, si no hay, el icono verde por defecto. */
    public static void aplicar(Context c, ShapeableImageView avatar, int aroDp) {
        aplicar(c, avatar, aroDp, R.drawable.ic_perfil_grande);
    }

    /** Igual que arriba, pero con el icono por defecto que se quiera (p. ej. el negro de la barra del mapa). */
    public static void aplicar(Context c, ShapeableImageView avatar, int aroDp,
                               @DrawableRes int iconoPorDefecto) {
        File f = archivo(c);
        Bitmap bitmap = f.exists() ? BitmapFactory.decodeFile(f.getPath()) : null;

        if (bitmap == null) {
            avatar.setStrokeWidth(0f);
            avatar.setPadding(0, 0, 0, 0);
            avatar.setScaleType(ImageView.ScaleType.FIT_CENTER);
            avatar.setImageResource(iconoPorDefecto);
            return;
        }

        // Con foto: recortada en círculo y sin aro (aroDp se ignora; se conserva por compatibilidad)
        avatar.setStrokeWidth(0f);
        avatar.setPadding(0, 0, 0, 0);
        avatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
        avatar.setImageBitmap(bitmap);
    }
}
