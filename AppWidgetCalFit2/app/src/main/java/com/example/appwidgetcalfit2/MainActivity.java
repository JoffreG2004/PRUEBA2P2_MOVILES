package com.example.appwidgetcalfit2;

import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.progressindicator.CircularProgressIndicator;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private EditText edtAlimento;
    private EditText edtCalorias;
    private TextView txtEtiquetaRestantes;
    private TextView txtRestantes;
    private TextView txtPorcentaje;
    private TextView txtConsumoMeta;
    private TextView txtListaVacia;
    private CircularProgressIndicator anilloProgreso;
    private LinearLayout contenedorComidas;

    private CaloriasStorage storage;
    private List<Alimento> registros;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Barras del sistema transparentes con íconos claros (fondo oscuro)
        EdgeToEdge.enable(this,
                SystemBarStyle.dark(Color.TRANSPARENT),
                SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom);
            return insets;
        });

        // Mapeo de objetos
        edtAlimento = findViewById(R.id.edtAlimento);
        edtCalorias = findViewById(R.id.edtCalorias);
        txtEtiquetaRestantes = findViewById(R.id.txtEtiquetaRestantes);
        txtRestantes = findViewById(R.id.txtRestantes);
        txtPorcentaje = findViewById(R.id.txtPorcentaje);
        txtConsumoMeta = findViewById(R.id.txtConsumoMeta);
        txtListaVacia = findViewById(R.id.txtListaVacia);
        anilloProgreso = findViewById(R.id.anilloProgreso);
        contenedorComidas = findViewById(R.id.contenedorComidas);
        TextView txtFecha = findViewById(R.id.txtFecha);
        ImageButton btnAgregar = findViewById(R.id.btnAgregar);
        View filaMeta = findViewById(R.id.filaMeta);

        // Recuperar la información guardada en SharedPreferences
        storage = new CaloriasStorage(this);
        registros = storage.obtenerRegistros();

        txtFecha.setText(CaloriasStorage.fechaCorta());

        btnAgregar.setOnClickListener(v -> agregarRegistro());
        filaMeta.setOnClickListener(v -> mostrarDialogoMeta());

        mostrarComidas();
        actualizarResumen();
    }

    /** Requisitos 1 y 2: registrar un alimento con sus calorías. */
    private void agregarRegistro() {
        String nombre = edtAlimento.getText().toString().trim();
        int calorias = convertirNumero(edtCalorias.getText().toString().trim());

        if (TextUtils.isEmpty(nombre)) {
            edtAlimento.setError("Ingrese el nombre del alimento");
            return;
        }
        if (calorias <= 0) {
            edtCalorias.setError("Ingrese calorías mayores a 0");
            return;
        }

        registros.add(new Alimento(nombre, calorias));
        guardarYActualizar();

        edtAlimento.setText("");
        edtCalorias.setText("");
        edtAlimento.requestFocus();
        Toast.makeText(this, "Alimento registrado", Toast.LENGTH_SHORT).show();
    }

    /** Requisito 2: eliminar un registro después de confirmar. */
    private void confirmarEliminacion(int posicion) {
        Alimento alimento = registros.get(posicion);
        new AlertDialog.Builder(this)
                .setTitle("Eliminar registro")
                .setMessage("¿Desea eliminar " + alimento.getNombre() + "?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    registros.remove(posicion);
                    guardarYActualizar();
                    Toast.makeText(this, "Registro eliminado", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    /** Requisito 4: establecer la meta diaria (se abre al tocar el lápiz). */
    private void mostrarDialogoMeta() {
        EditText edtMeta = new EditText(this);
        edtMeta.setInputType(InputType.TYPE_CLASS_NUMBER);
        edtMeta.setText(String.valueOf(storage.obtenerMeta()));
        edtMeta.setSelectAllOnFocus(true);

        new AlertDialog.Builder(this)
                .setTitle("Meta diaria (kcal)")
                .setView(edtMeta)
                .setPositiveButton("Guardar", (dialog, which) -> {
                    int meta = convertirNumero(edtMeta.getText().toString().trim());
                    if (meta <= 0) {
                        Toast.makeText(this, "La meta debe ser mayor a 0", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    storage.guardarMeta(meta);
                    actualizarResumen();
                    CaloriasWidget.actualizarTodos(this);
                    Toast.makeText(this, "Meta guardada", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    /** Guarda en SharedPreferences, refresca la pantalla y actualiza el widget. */
    private void guardarYActualizar() {
        storage.guardarRegistros(registros);
        mostrarComidas();
        actualizarResumen();
        CaloriasWidget.actualizarTodos(this);
    }

    /** Dibuja una fila (item_comida.xml) por cada alimento de la lista "Comidas de hoy". */
    private void mostrarComidas() {
        contenedorComidas.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        for (int i = 0; i < registros.size(); i++) {
            Alimento alimento = registros.get(i);

            // Línea divisoria entre filas
            if (i > 0) {
                View divisor = new View(this);
                divisor.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, dp(1)));
                divisor.setBackgroundColor(Color.parseColor("#1F4A40"));
                contenedorComidas.addView(divisor);
            }

            View fila = inflater.inflate(R.layout.item_comida, contenedorComidas, false);
            ((TextView) fila.findViewById(R.id.txtNombreComida)).setText(alimento.getNombre());
            ((TextView) fila.findViewById(R.id.txtCaloriasComida))
                    .setText(CaloriasStorage.formatearNumero(alimento.getCalorias()) + " kcal");

            int posicion = i;
            fila.setOnClickListener(v -> confirmarEliminacion(posicion));
            contenedorComidas.addView(fila);
        }

        txtListaVacia.setVisibility(registros.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /** Requisitos 3 y 5: total del día, calorías restantes y porcentaje respecto a la meta. */
    private void actualizarResumen() {
        int total = storage.calcularTotal();
        int meta = storage.obtenerMeta();
        int restantes = storage.calcularRestantes();
        int porcentaje = storage.calcularPorcentaje();

        if (restantes >= 0) {
            txtEtiquetaRestantes.setText("Calorías restantes");
        } else {
            txtEtiquetaRestantes.setText("Meta superada por");
        }
        txtRestantes.setText(CaloriasStorage.formatearNumero(Math.abs(restantes)) + " kcal");
        txtPorcentaje.setText(porcentaje + "%");
        txtConsumoMeta.setText(CaloriasStorage.formatearNumero(total) + " de "
                + CaloriasStorage.formatearNumero(meta) + " kcal");
        anilloProgreso.setProgressCompat(Math.min(porcentaje, 100), true);
    }

    /** Convierte el texto a número; devuelve 0 si no es un número válido. */
    private int convertirNumero(String texto) {
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** Convierte dp a píxeles. */
    private int dp(int valor) {
        return Math.round(valor * getResources().getDisplayMetrics().density);
    }
}
