package com.example.apptosmetodologias;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;

public class UsuariosHelper {

    private static final String PREFS = "datos";
    private static final String KEY_USUARIOS = "usuarios";
    private static final String KEY_ULTIMO_EMAIL = "email";      // para precargar el login
    private static final String KEY_SESION = "sesion_email";     // quién ha iniciado sesión

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static JSONArray leer(Context c) {
        try {
            return new JSONArray(prefs(c).getString(KEY_USUARIOS, "[]"));
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    private static JSONObject buscar(JSONArray arr, String email) {
        for (int i = 0; i < arr.length(); i++) {
            JSONObject u = arr.optJSONObject(i);
            if (u != null && email.equalsIgnoreCase(u.optString("email"))) return u;
        }
        return null;
    }

    public static boolean existe(Context c, String email) {
        return buscar(leer(c), email.trim().toLowerCase()) != null;
    }

    /** password = null para cuentas de Google. Devuelve false si el email ya existe. */
    public static boolean registrar(Context c, String nombre, String apellido,
                                    String email, String password, String proveedor) {
        email = email.trim().toLowerCase();
        JSONArray arr = leer(c);
        if (buscar(arr, email) != null) return false;
        try {
            JSONObject u = new JSONObject();
            u.put("nombre", nombre);
            u.put("apellido", apellido);
            u.put("email", email);
            u.put("proveedor", proveedor); // "local" o "google"
            if (password != null) {
                String salt = nuevaSal();
                u.put("salt", salt);
                u.put("hash", hash(password, salt));
            }
            arr.put(u);
        } catch (JSONException e) {
            return false;
        }
        prefs(c).edit()
                .putString(KEY_USUARIOS, arr.toString())
                .putString(KEY_ULTIMO_EMAIL, email)
                .apply();
        return true;
    }

    /** Devuelve el usuario si email+password son correctos, o null. */
    public static JSONObject autenticar(Context c, String email, String password) {
        JSONObject u = buscar(leer(c), email.trim().toLowerCase());
        if (u == null || !u.has("hash")) return null;
        return hash(password, u.optString("salt")).equals(u.optString("hash")) ? u : null;
    }

    public static void iniciarSesion(Context c, String email) {
        prefs(c).edit()
                .putString(KEY_SESION, email.trim().toLowerCase())
                .putString(KEY_ULTIMO_EMAIL, email.trim().toLowerCase())
                .apply();
    }

    public static String getSesionEmail(Context c) {
        return prefs(c).getString(KEY_SESION, "");
    }

    public static String getUltimoEmail(Context c) {
        return prefs(c).getString(KEY_ULTIMO_EMAIL, "");
    }

    /** Devuelve los datos completos del usuario asociado a la sesión activa. */
    public static JSONObject getUsuarioSesion(Context c) {
        String email = getSesionEmail(c);

        if (email == null || email.trim().isEmpty()) {
            return null;
        }

        return buscar(leer(c), email.trim().toLowerCase());
    }

    /** Cierra la sesión sin borrar las cuentas registradas ni el email de acceso. */
    public static void cerrarSesion(Context c) {
        prefs(c).edit().remove(KEY_SESION).apply();
    }


    /** Pasa el usuario único de la versión anterior (clave "password") a la lista. */
    public static void migrarUsuarioAntiguo(Context c) {
        SharedPreferences p = prefs(c);
        if (!p.contains("password")) return;
        String email = p.getString("email", "");
        if (!email.isEmpty()) {
            boolean migrado = registrar(c, p.getString("nombre", ""), p.getString("apellido", ""),
                    email, p.getString("password", ""), "local");
            // La versión antigua no guardaba una clave de sesión: conserva el acceso
            // al perfil del usuario que ya estaba registrado en el dispositivo.
            if (migrado || existe(c, email)) iniciarSesion(c, email);
        }
        p.edit().remove("password").remove("nombre").remove("apellido").apply();
    }

    private static String nuevaSal() {
        byte[] s = new byte[16];
        new SecureRandom().nextBytes(s);
        return Base64.encodeToString(s, Base64.NO_WRAP);
    }

    private static String hash(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return Base64.encodeToString(
                    md.digest((salt + password).getBytes(StandardCharsets.UTF_8)), Base64.NO_WRAP);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}