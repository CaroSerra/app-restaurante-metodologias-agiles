package com.example.apptosmetodologias;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DatosPrueba {

    private static List<Restaurante> restaurantes;

    public static List<Restaurante> getRestaurantes() {
        if (restaurantes == null) {
            restaurantes = new ArrayList<>();

            restaurantes.add(new Restaurante(1,
                    "Restaurante La Plaza",
                    "9:00 - 0:00",
                    "Avenida de La Paloma",
                    "De lunes a domingo.",
                    4, 10,
                    40.4168, -3.7038,
                    R.drawable.rest1_portada,
                    new ArrayList<>(Arrays.asList(
                            new Plato("Salmón al curry", 20, R.drawable.ic_pescado, R.drawable.rest1_plato1),
                            new Plato("Trucha", 15, R.drawable.ic_pescado, R.drawable.rest1_plato2),
                            new Plato("Arroz con leche", 30, R.drawable.ic_lacteo, R.drawable.rest2_plato1),
                            new Plato("Tortilla de patata", 40, R.drawable.ic_huevo, R.drawable.rest2_plato2),
                            new Plato("Dorada a la plancha", 20, R.drawable.ic_pescado, R.drawable.rest1_plato2))),
                    new ArrayList<>(Arrays.asList(
                            new Resena("Carlos A.", 4, "Rapidez y buena comida.")))));

            restaurantes.add(new Restaurante(2,
                    "Casa Pepe",
                    "8:00 - 1:00",
                    "Calle Recoletos",
                    "De martes a domingo.",
                    3, 5,
                    40.4217, -3.6905,
                    R.drawable.rest2_portada,
                    new ArrayList<>(Arrays.asList(
                            new Plato("Bagre frito", 10, R.drawable.ic_pescado, R.drawable.rest2_plato1),
                            new Plato("Salmón", 25, R.drawable.ic_pescado, R.drawable.rest2_plato2),
                            new Plato("Croquetas caseras", 9, R.drawable.ic_lacteo, R.drawable.rest2_plato1))),
                    new ArrayList<>(Arrays.asList(
                            new Resena("Lucía M.", 3, "Buen sitio, aunque algo lento.")))));

            restaurantes.add(new Restaurante(3,
                    "Restaurante 1899",
                    "12:00 - 4:00",
                    "Calle Colmenar",
                    "De lunes a sábado.",
                    4, 7,
                    40.4105, -3.6990,
                    R.drawable.rest1_portada,
                    new ArrayList<>(Arrays.asList(
                            new Plato("Merluza", 18, R.drawable.ic_pescado, R.drawable.rest3_plato1),
                            new Plato("Lubina", 22, R.drawable.ic_pescado, R.drawable.rest3_plato2),
                            new Plato("Flan casero", 6, R.drawable.ic_huevo, R.drawable.rest3_plato1))),
                    new ArrayList<>(Arrays.asList(
                            new Resena("Javier R.", 4, "Muy buena atención.")))));

            restaurantes.add(new Restaurante(4,
                    "La Trattoria",
                    "13:00 - 23:30",
                    "Calle Fuencarral",
                    "De lunes a domingo.",
                    5, 8,
                    40.4254, -3.7010,
                    R.drawable.rest2_portada,
                    new ArrayList<>(Arrays.asList(
                            new Plato("Pizza margarita", 11, R.drawable.ic_lacteo, R.drawable.rest1_plato1),
                            new Plato("Lasaña boloñesa", 13, R.drawable.ic_lacteo, R.drawable.rest3_plato1),
                            new Plato("Tiramisú", 6, R.drawable.ic_huevo, R.drawable.rest2_plato2))),
                    new ArrayList<>(Arrays.asList(
                            new Resena("Marta S.", 5, "La mejor pizza del barrio.")))));

            restaurantes.add(new Restaurante(5,
                    "Sakura Sushi",
                    "13:30 - 0:00",
                    "Calle Alcalá",
                    "De martes a domingo.",
                    4, 6,
                    40.4189, -3.6921,
                    R.drawable.rest1_portada,
                    new ArrayList<>(Arrays.asList(
                            new Plato("Nigiri variado", 16, R.drawable.ic_pescado, R.drawable.rest3_plato1),
                            new Plato("Ramen", 12, R.drawable.ic_huevo, R.drawable.rest1_plato2),
                            new Plato("Gyozas", 7, R.drawable.ic_pescado, R.drawable.rest2_plato2))),
                    new ArrayList<>(Arrays.asList(
                            new Resena("Pablo G.", 4, "Pescado muy fresco.")))));

            restaurantes.add(new Restaurante(6,
                    "El Asador de Goya",
                    "12:30 - 0:30",
                    "Calle Goya",
                    "De lunes a domingo.",
                    3, 4,
                    40.4249, -3.6757,
                    R.drawable.rest2_portada,
                    new ArrayList<>(Arrays.asList(
                            new Plato("Chuletón", 28, 0, R.drawable.rest1_plato1),
                            new Plato("Patatas bravas", 7, 0, R.drawable.rest1_plato2),
                            new Plato("Croquetas de jamón", 9, R.drawable.ic_lacteo, R.drawable.rest3_plato1))),
                    new ArrayList<>(Arrays.asList(
                            new Resena("Elena T.", 3, "Buena carne, local ruidoso.")))));

            restaurantes.add(new Restaurante(7,
                    "Green Bowl",
                    "9:00 - 22:00",
                    "Calle Atocha",
                    "De lunes a sábado.",
                    4, 9,
                    40.4112, -3.6998,
                    R.drawable.rest1_portada,
                    new ArrayList<>(Arrays.asList(
                            new Plato("Bowl de quinoa", 10, 0, R.drawable.rest3_plato1),
                            new Plato("Hummus con crudités", 7, 0, R.drawable.rest3_plato2),
                            new Plato("Tarta de zanahoria", 5, R.drawable.ic_huevo, R.drawable.rest1_plato2))),
                    new ArrayList<>(Arrays.asList(
                            new Resena("Sofía L.", 4, "Opciones para todos los alérgenos.")))));
        }
        return restaurantes;
    }

    public static Restaurante buscarPorId(int id) {
        for (Restaurante r : getRestaurantes()) {
            if (r.getId() == id) {
                return r;
            }
        }
        return null;
    }
}