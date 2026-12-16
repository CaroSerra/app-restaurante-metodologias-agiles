package com.example.apptosmetodologias;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

public class Plato {

    private String nombre;
    private int precio;          // en euros
    private int imagen;          // R.drawable.xxx, o 0 si no tiene
    private Set<String> alergenos;

    // Un plato sin alérgenos declarados.
    public Plato(String nombre, int precio, int imagen) {
        this(nombre, precio, imagen, new String[0]);
    }

    // Única fuente de verdad: los alérgenos reales del plato.
    // Tanto el filtro como los iconos se generan desde este Set.
    public Plato(String nombre, int precio, int imagen, String... alergenos) {
        this.nombre = nombre;
        this.precio = precio;
        this.imagen = imagen;
        this.alergenos = new LinkedHashSet<>();

        if (alergenos != null) {
            this.alergenos.addAll(Arrays.asList(alergenos));
        }
    }

    public String getNombre() { return nombre; }
    public int getPrecio() { return precio; }
    public int getImagen() { return imagen; }

    public Set<String> getAlergenos() {
        return new LinkedHashSet<>(alergenos);
    }
}
