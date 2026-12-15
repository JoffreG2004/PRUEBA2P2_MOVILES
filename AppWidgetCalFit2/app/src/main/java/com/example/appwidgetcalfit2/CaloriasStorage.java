package com.example.appwidgetcalfit2;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Guarda y recupera los datos de la aplicación con SharedPreferences.
 * La usan tanto MainActivity como CaloriasWidget, así ambos leen la misma información.
 */
public class CaloriasStorage {

    private static final String NOMBRE_PREFS = "calfit_prefs";
    private static final String CLAVE_REGISTROS = "registros";
    private static final String CLAVE_META = "meta";
    private static final String CLAVE_FECHA = "fecha";

    public static final int META_POR_DEFECTO = 2000;

    private final SharedPreferences prefs;

    public CaloriasStorage(Context context) {
        prefs = context.getSharedPreferences(NOMBRE_PREFS, Context.MODE_PRIVATE);
    }

    /** Devuelve la fecha de hoy, por ejemplo "15/12/2026". */
    public static String fechaDeHoy() {
        return new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
    }

    /** Fecha corta para el encabezado, por ejemplo "15 dic". */
    public static String fechaCorta() {
        String texto = new SimpleDateFormat("d MMM", new Locale("es", "ES")).format(new Date());
        return texto.replace(".", "");
    }

    /** Escribe el número con punto de miles, por ejemplo 1250 -> "1.250". */
    public static String formatearNumero(int numero) {
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols();
        simbolos.setGroupingSeparator('.');
        return new DecimalFormat("#,###", simbolos).format(numero);
    }

    /**
     * Guarda la lista de alimentos como texto JSON, junto con la fecha de hoy.
     * Ejemplo: [{"nombre":"Arroz","calorias":200}]
     */
    public void guardarRegistros(List<Alimento> registros) {
        JSONArray arreglo = new JSONArray();
        try {
            for (Alimento alimento : registros) {
                JSONObject objeto = new JSONObject();
                objeto.put("nombre", alimento.getNombre());
                objeto.put("calorias", alimento.getCalorias());
                arreglo.put(objeto);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        prefs.edit()
                .putString(CLAVE_REGISTROS, arreglo.toString())
                .putString(CLAVE_FECHA, fechaDeHoy())
                .apply();
    }

    /**
     * Recupera los alimentos registrados hoy.
     * Si los registros guardados son de otro día, se devuelve una lista vacía
     * para que el conteo empiece de nuevo (control diario).
     */
    public List<Alimento> obtenerRegistros() {
        List<Alimento> registros = new ArrayList<>();

        String fechaGuardada = prefs.getString(CLAVE_FECHA, "");
        if (!fechaGuardada.equals(fechaDeHoy())) {
            return registros;
        }

        String texto = prefs.getString(CLAVE_REGISTROS, "[]");
        try {
            JSONArray arreglo = new JSONArray(texto);
            for (int i = 0; i < arreglo.length(); i++) {
                JSONObject objeto = arreglo.getJSONObject(i);
                registros.add(new Alimento(objeto.getString("nombre"), objeto.getInt("calorias")));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return registros;
    }

    public void guardarMeta(int meta) {
        prefs.edit().putInt(CLAVE_META, meta).apply();
    }

    public int obtenerMeta() {
        return prefs.getInt(CLAVE_META, META_POR_DEFECTO);
    }

    /** Suma las calorías de todos los alimentos registrados hoy. */
    public int calcularTotal() {
        int total = 0;
        for (Alimento alimento : obtenerRegistros()) {
            total += alimento.getCalorias();
        }
        return total;
    }

    /** Porcentaje de consumo respecto a la meta: (total * 100) / meta. */
    public int calcularPorcentaje() {
        int meta = obtenerMeta();
        if (meta <= 0) {
            return 0;
        }
        return calcularTotal() * 100 / meta;
    }

    /** Calorías que faltan para llegar a la meta (si se pasó, devuelve un número negativo). */
    public int calcularRestantes() {
        return obtenerMeta() - calcularTotal();
    }
}
