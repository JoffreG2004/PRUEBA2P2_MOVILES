package com.example.appwidgetcalfit2;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

/**
 * App Widget que muestra en la pantalla de inicio las calorías consumidas,
 * la meta diaria y el porcentaje alcanzado.
 */
public class CaloriasWidget extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        super.onUpdate(context, appWidgetManager, appWidgetIds);
        // Actualizar cada widget que el usuario haya colocado en la pantalla
        for (int appWidgetId : appWidgetIds) {
            actualizarWidget(context, appWidgetManager, appWidgetId);
        }
    }

    /**
     * Lo llama MainActivity cada vez que cambian los datos,
     * para que todos los widgets colocados muestren la información nueva.
     */
    public static void actualizarTodos(Context context) {
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
        ComponentName componente = new ComponentName(context, CaloriasWidget.class);
        int[] ids = appWidgetManager.getAppWidgetIds(componente);
        for (int appWidgetId : ids) {
            actualizarWidget(context, appWidgetManager, appWidgetId);
        }
    }

    private static void actualizarWidget(Context context, AppWidgetManager appWidgetManager, int appWidgetId) {
        // 1. Leer los datos guardados en SharedPreferences
        CaloriasStorage storage = new CaloriasStorage(context);
        int total = storage.calcularTotal();
        int meta = storage.obtenerMeta();
        int restantes = storage.calcularRestantes();
        int porcentaje = storage.calcularPorcentaje();

        // 2. Crear la interfaz del widget a partir del layout
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_calorias);

        // 3. Mostrar los datos en el widget: consumidas, meta y porcentaje
        views.setTextViewText(R.id.txtWidgetPorcentaje, porcentaje + "%");
        views.setTextViewText(R.id.txtWidgetEtiqueta,
                restantes >= 0 ? "Calorías restantes" : "Meta superada por");
        views.setTextViewText(R.id.txtWidgetRestantes,
                CaloriasStorage.formatearNumero(Math.abs(restantes)) + " kcal");
        views.setTextViewText(R.id.txtWidgetConsumoMeta,
                CaloriasStorage.formatearNumero(total) + " de "
                        + CaloriasStorage.formatearNumero(meta) + " kcal");
        views.setProgressBar(R.id.progressWidget, 100, Math.min(porcentaje, 100), false);

        // 4. Botón que abre la aplicación principal mediante un PendingIntent
        Intent intent = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        views.setOnClickPendingIntent(R.id.btnAbrirApp, pendingIntent);
        views.setOnClickPendingIntent(R.id.raizWidget, pendingIntent); // tocar el widget también abre la app

        // 5. Enviar la nueva vista al widget
        appWidgetManager.updateAppWidget(appWidgetId, views);
    }
}
