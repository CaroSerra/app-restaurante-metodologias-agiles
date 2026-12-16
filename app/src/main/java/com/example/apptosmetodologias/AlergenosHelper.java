package com.example.apptosmetodologias;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.Collection;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Guarda y lee los alérgenos de cada usuario (clave = email) en SharedPreferences "datos".
 * Se guarda por email, así que cada cuenta tiene sus propios alérgenos y familiares.
 */
public class AlergenosHelper {
    public static final String[] LISTA = {"Gluten","Crustáceos","Huevos","Pescado","Cacahuetes",
            "Soja","Leche","Frutos de cáscara","Moluscos","Apio","Granos de sésamo","Mostaza","Altramuz"};

    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences("datos", Context.MODE_PRIVATE);
    }
    private static String k(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    // ---------- Alérgenos del propio usuario ----------
    public static void guardarAlergenos(Context c, String email, Set<String> a) {
        sp(c).edit().putStringSet("alergenos_" + k(email), new HashSet<>(a)).apply();
    }
    public static Set<String> getAlergenos(Context c, String email) {
        return new HashSet<>(sp(c).getStringSet("alergenos_" + k(email), new HashSet<>()));
    }

    // ---------- Modo Familiar ----------
    public static void setModoFamiliar(Context c, String email, boolean activo) {
        sp(c).edit().putBoolean("modo_familiar_" + k(email), activo).apply();
    }
    public static boolean isModoFamiliar(Context c, String email) {
        return sp(c).getBoolean("modo_familiar_" + k(email), false);
    }

    // Familiares: JSON [{"nombre":"Ana","alergenos":["Leche","Soja"]}, ...]
    public static void guardarFamiliares(Context c, String email, JSONArray familiares) {
        sp(c).edit().putString("familiares_" + k(email), familiares.toString()).apply();
    }
    public static JSONArray getFamiliares(Context c, String email) {
        try { return new JSONArray(sp(c).getString("familiares_" + k(email), "[]")); }
        catch (JSONException e) { return new JSONArray(); }
    }

    /**
     * Todos los alérgenos a evitar para filtrar restaurantes:
     * los del usuario + los de sus familiares (solo si el Modo Familiar está activo).
     */
    public static Set<String> getTodosLosAlergenos(Context c, String email) {
        Set<String> todos = getAlergenos(c, email);
        if (!isModoFamiliar(c, email)) return todos;
        JSONArray fam = getFamiliares(c, email);
        for (int i = 0; i < fam.length(); i++) {
            if (fam.optJSONObject(i) == null) continue;
            JSONArray a = fam.optJSONObject(i).optJSONArray("alergenos");
            if (a != null) for (int j = 0; j < a.length(); j++) todos.add(a.optString(j));
        }
        return todos;
    }

    /**
     * true si el plato es apto: ninguno de los alérgenos que contiene está en "evitar".
     * Si el plato no declara alérgenos (null) se considera apto.
     */
    public static boolean esApto(Set<String> evitar, Collection<String> contiene) {
        if (evitar == null || evitar.isEmpty() || contiene == null) return true;
        for (String a : contiene) if (evitar.contains(a)) return false;
        return true;
    }

    // ---------- Filtro usado por las tarjetas y fichas de restaurante ----------
    public static Set<String> getAlergenosActivos(Context c) {
        return getTodosLosAlergenos(c, UsuariosHelper.getSesionEmail(c));
    }

    public static boolean esPlatoApto(Context c, Plato plato) {
        return esApto(getAlergenosActivos(c), plato.getAlergenos());
    }

    public static int contarPlatosAptos(Context c, Restaurante restaurante) {
        int total = 0;
        Set<String> evitar = getAlergenosActivos(c);
        for (Plato plato : restaurante.getPlatos()) {
            if (esApto(evitar, plato.getAlergenos())) total++;
        }
        return total;
    }

    public static String resumenAlergenos(Set<String> alergenos) {
        if (alergenos == null || alergenos.isEmpty()) return "";

        StringBuilder texto = new StringBuilder();
        for (String alergeno : LISTA) {
            if (!alergenos.contains(alergeno)) continue;
            if (texto.length() > 0) texto.append(" · ");
            texto.append(alergeno);
        }
        return texto.toString();
    }
}
