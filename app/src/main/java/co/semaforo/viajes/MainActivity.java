package co.semaforo.viajes;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private final String[] niveles = {"oro", "plata"};
    private final EditText[][] campos = new EditText[2][4];
    private LinearLayout caja;

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        SharedPreferences s = Ajustes.abrir(this);
        caja = new LinearLayout(this);
        caja.setOrientation(LinearLayout.VERTICAL);
        caja.setPadding(48, 48, 48, 48);

        texto("Semáforo de Viajes", 26, 0xFFFFFFFF);
        boton("1. Activar el lector", () -> new AlertDialog.Builder(this)
            .setTitle("Permiso de accesibilidad")
            .setMessage("La app leerá lo que muestra inDrive (distancias, precio y calificación) "
                + "para clasificar cada viaje. Los datos se quedan en tu teléfono. No toca ni acepta nada.")
            .setPositiveButton("Abrir ajustes",
                (d, w) -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)))
            .setNegativeButton("Cancelar", null).show());

        for (int n = 0; n < 2; n++) {
            texto(n == 0 ? "ORO" : "PLATA", 22, n == 0 ? 0xFFFFC83D : 0xFFD5DBE1);
            for (int i = 0; i < 4; i++) {
                texto(Ajustes.ETIQUETAS[i], 14, 0xFFBBBBBB);
                EditText e = new EditText(this);
                e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
                float v = Ajustes.leer(s, niveles[n], i);
                e.setText(v == (int) v ? String.valueOf((int) v) : String.valueOf(v));
                caja.addView(e);
                campos[n][i] = e;
            }
        }
        texto("BRONCE: todo lo que no llegue a plata.", 14, 0xFFD08B5B);
        boton("2. Guardar", this::guardar);
        boton("Ver última lectura (diagnóstico)", () -> new AlertDialog.Builder(this)
            .setTitle("Textos leídos")
            .setMessage(s.getString("diagnostico", "Aún no hay lecturas."))
            .setPositiveButton("Cerrar", null).show());

        ScrollView desplazable = new ScrollView(this);
        desplazable.setFitsSystemWindows(true);
        desplazable.addView(caja);
        setContentView(desplazable);
    }

    private void guardar() {
        SharedPreferences.Editor ed = Ajustes.abrir(this).edit();
        try {
            for (int n = 0; n < 2; n++)
                for (int i = 0; i < 4; i++)
                    ed.putFloat(niveles[n] + Ajustes.CLAVES[i],
                        Float.parseFloat(campos[n][i].getText().toString().replace(',', '.')));
        } catch (NumberFormatException ex) {
            Toast.makeText(this, "Revisa los campos: solo números, sin puntos de miles", Toast.LENGTH_LONG).show();
            return;
        }
        ed.apply();
        Toast.makeText(this, "Guardado", Toast.LENGTH_SHORT).show();
    }

    private void texto(String t, int tam, int color) {
        TextView v = new TextView(this);
        v.setText(t);
        v.setTextSize(tam);
        v.setTextColor(color);
        v.setPadding(0, 24, 0, 0);
        caja.addView(v);
    }

    private void boton(String t, Runnable accion) {
        Button b = new Button(this);
        b.setText(t);
        b.setOnClickListener(v -> accion.run());
        caja.addView(b);
    }
}
