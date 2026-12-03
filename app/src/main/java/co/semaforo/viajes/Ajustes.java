package co.semaforo.viajes;

import android.content.Context;
import android.content.SharedPreferences;

final class Ajustes {
    static final String[] CLAVES = {"porKm", "precio", "recogida", "nota"};
    static final String[] ETIQUETAS = {"Mínimo $ por km (recogida + viaje)", "Precio mínimo del viaje ($)",
        "Recogida máxima (km)", "Calificación mínima del usuario"};
    // Valores de partida: cada conductor debe poner los suyos.
    static final float[] ORO = {1800, 8000, 1.5f, 4.8f};
    static final float[] PLATA = {1300, 6000, 2.5f, 4.5f};

    static SharedPreferences abrir(Context c) {
        return c.getSharedPreferences("ajustes", Context.MODE_PRIVATE);
    }

    static float leer(SharedPreferences s, String nivel, int i) {
        return s.getFloat(nivel + CLAVES[i], (nivel.equals("oro") ? ORO : PLATA)[i]);
    }

    static Reglas.Limite limite(SharedPreferences s, String nivel) {
        return new Reglas.Limite(leer(s, nivel, 0), leer(s, nivel, 1), leer(s, nivel, 2),
            // redondeo para que 4.8 (float) no quede por encima de 4.8 (double)
            Math.round(leer(s, nivel, 3) * 100) / 100.0);
    }
}
