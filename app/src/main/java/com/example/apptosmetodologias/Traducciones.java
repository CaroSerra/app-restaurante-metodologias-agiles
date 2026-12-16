package com.example.apptosmetodologias;

import android.content.Context;

import java.util.HashMap;
import java.util.Map;

/**
 * Traduce los datos de ejemplo de los restaurantes (platos, días, direcciones,
 * reseñas de muestra) y los nombres de los alérgenos, que están escritos en
 * español en DatosPrueba y AlergenosHelper. Se traduce al mostrar, con el
 * Context de la pantalla, así sigue el idioma elegido.
 * Lo que no esté en la lista (nombres propios, reseñas que escribe el usuario…)
 * se muestra tal cual.
 */
public final class Traducciones {

    private static final Map<String, Integer> MAPA = new HashMap<>();

    static {
        MAPA.put("Restaurante La Plaza", R.string.dato_rest_la_plaza);
        MAPA.put("Restaurante 1899", R.string.dato_rest_1899);
        MAPA.put("Avenida de La Paloma", R.string.dato_dir_paloma);
        MAPA.put("Calle Recoletos", R.string.dato_dir_recoletos);
        MAPA.put("Calle Colmenar", R.string.dato_dir_colmenar);
        MAPA.put("De lunes a domingo.", R.string.dato_dias_lun_dom);
        MAPA.put("De martes a domingo.", R.string.dato_dias_mar_dom);
        MAPA.put("De lunes a sábado.", R.string.dato_dias_lun_sab);
        MAPA.put("Salmón al curry", R.string.dato_plato_salmon_curry);
        MAPA.put("Trucha", R.string.dato_plato_trucha);
        MAPA.put("Arroz con leche", R.string.dato_plato_arroz_leche);
        MAPA.put("Tortilla de patata", R.string.dato_plato_tortilla);
        MAPA.put("Dorada a la plancha", R.string.dato_plato_dorada);
        MAPA.put("Bagre frito", R.string.dato_plato_bagre);
        MAPA.put("Salmón", R.string.dato_plato_salmon);
        MAPA.put("Croquetas caseras", R.string.dato_plato_croquetas);
        MAPA.put("Merluza", R.string.dato_plato_merluza);
        MAPA.put("Lubina", R.string.dato_plato_lubina);
        MAPA.put("Flan casero", R.string.dato_plato_flan);
        MAPA.put("Rapidez y buena comida.", R.string.dato_resena_rapidez);
        MAPA.put("Buen sitio, aunque algo lento.", R.string.dato_resena_lento);
        MAPA.put("Muy buena atención.", R.string.dato_resena_atencion);
        MAPA.put("Gluten", R.string.dato_alergeno_gluten);
        MAPA.put("Crustáceos", R.string.dato_alergeno_crustaceos);
        MAPA.put("Huevos", R.string.dato_alergeno_huevos);
        MAPA.put("Pescado", R.string.dato_alergeno_pescado);
        MAPA.put("Cacahuetes", R.string.dato_alergeno_cacahuetes);
        MAPA.put("Soja", R.string.dato_alergeno_soja);
        MAPA.put("Leche", R.string.dato_alergeno_leche);
        MAPA.put("Frutos de cáscara", R.string.dato_alergeno_frutos);
        MAPA.put("Moluscos", R.string.dato_alergeno_moluscos);
        MAPA.put("Apio", R.string.dato_alergeno_apio);
        MAPA.put("Granos de sésamo", R.string.dato_alergeno_sesamo);
        MAPA.put("Mostaza", R.string.dato_alergeno_mostaza);
        MAPA.put("Altramuz", R.string.dato_alergeno_altramuz);
    }

    private Traducciones() {
    }

    public static String t(Context c, String original) {
        Integer id = MAPA.get(original);
        return id == null ? original : c.getString(id);
    }

    public static String horarioDireccion(Context c, Restaurante r) {
        return r.getHorario() + " " + t(c, r.getDireccion());
    }
}
