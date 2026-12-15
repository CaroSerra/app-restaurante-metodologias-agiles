package com.example.apptosmetodologias;

public class Plato {

    private String nombre;
    private int precio;          // en euros
    private int iconoAlergeno;   // R.drawable.ic_xxx, o 0 si no tiene
    private int imagen;          // R.drawable.xxx, o 0 si no tiene

    // Constructor antiguo (sin imagen)
    public Plato(String nombre, int precio, int iconoAlergeno) {
        this(nombre, precio, iconoAlergeno, 0);
    }

    // Constructor nuevo (con imagen)
    public Plato(String nombre, int precio, int iconoAlergeno, int imagen) {
        this.nombre = nombre;
        this.precio = precio;
        this.iconoAlergeno = iconoAlergeno;
        this.imagen = imagen;
    }

    public String getNombre() { return nombre; }
    public int getPrecio() { return precio; }
    public int getIconoAlergeno() { return iconoAlergeno; }
    public int getImagen() { return imagen; }

}