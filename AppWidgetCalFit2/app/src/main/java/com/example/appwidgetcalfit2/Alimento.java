package com.example.appwidgetcalfit2;

/**
 * Representa un registro de consumo: el nombre del alimento y sus calorías.
 */
public class Alimento {

    private final String nombre;
    private final int calorias;

    public Alimento(String nombre, int calorias) {
        this.nombre = nombre;
        this.calorias = calorias;
    }

    public String getNombre() {
        return nombre;
    }

    public int getCalorias() {
        return calorias;
    }

    // Texto que se muestra en la lista de la pantalla principal
    @Override
    public String toString() {
        return nombre + "  -  " + calorias + " kcal";
    }
}
