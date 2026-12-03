package co.semaforo.viajes;

import android.accessibilityservice.AccessibilityService;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Solo lee la pantalla de inDrive y muestra un aviso. No toca ni acepta nada. */
public class LectorService extends AccessibilityService {
    private final Handler manejador = new Handler(Looper.getMainLooper());
    private boolean pendiente;
    private TextView aviso;

    private final Runnable leer = () -> { pendiente = false; revisar(); };
    private final Runnable ocultar = this::quitarAviso;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent e) {
        if (!pendiente) {              // máximo una lectura cada 300 ms: ahorra batería
            pendiente = true;
            manejador.postDelayed(leer, 300);
        }
    }

    private void revisar() {
        AccessibilityNodeInfo raiz = getRootInActiveWindow();
        if (raiz == null || !"sinet.startup.inDriver".contentEquals(String.valueOf(raiz.getPackageName()))) {
            quitarAviso();
            return;
        }
        List<String> textos = new ArrayList<>();
        recoger(raiz, textos, 0);
        Ajustes.abrir(this).edit().putString("diagnostico", String.join("\n", textos)).apply();

        List<Oferta> ofertas = Analizador.analizar(textos);
        if (ofertas.isEmpty()) { quitarAviso(); return; }

        Reglas.Limite oro = Ajustes.limite(Ajustes.abrir(this), "oro");
        Reglas.Limite plata = Ajustes.limite(Ajustes.abrir(this), "plata");
        Oferta mejor = null;
        Reglas.Nivel nivel = null;
        for (Oferta o : ofertas) {
            Reglas.Nivel n = Reglas.clasificar(o, oro, plata);
            if (mejor == null || n.ordinal() < nivel.ordinal()
                    || (n == nivel && o.precioPorKm() > mejor.precioPorKm())) {
                mejor = o;
                nivel = n;
            }
        }
        mostrar(mejor, nivel);
    }

    private void recoger(AccessibilityNodeInfo n, List<String> salida, int nivel) {
        if (n == null || nivel > 40 || salida.size() > 300) return;
        if (n.isVisibleToUser()) {
            CharSequence t = n.getText() != null ? n.getText() : n.getContentDescription();
            if (t != null) {
                for (String linea : t.toString().split("\n")) salida.add(linea);
            }
        }
        for (int i = 0; i < n.getChildCount(); i++) recoger(n.getChild(i), salida, nivel + 1);
    }

    private void mostrar(Oferta o, Reglas.Nivel nivel) {
        WindowManager wm = getSystemService(WindowManager.class);
        if (aviso == null) {
            aviso = new TextView(this);
            aviso.setTextSize(18);
            aviso.setTextColor(Color.BLACK);
            aviso.setGravity(Gravity.CENTER);
            aviso.setPadding(40, 24, 40, 24);
            WindowManager.LayoutParams p = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                PixelFormat.TRANSLUCENT);
            p.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
            p.y = 120;
            wm.addView(aviso, p);
        }
        GradientDrawable fondo = new GradientDrawable();
        fondo.setCornerRadius(36);
        fondo.setColor(nivel == Reglas.Nivel.ORO ? 0xFFFFC83D
            : nivel == Reglas.Nivel.PLATA ? 0xFFD5DBE1 : 0xFFD08B5B);
        aviso.setBackground(fondo);
        aviso.setText(String.format(Locale.getDefault(),
            "%s  ·  $%,.0f/km\nRecogida %.1f km · Viaje %.1f km · ★ %.2f",
            nivel.name(), o.precioPorKm(), o.recogidaKm, o.viajeKm, o.calificacion));
        manejador.removeCallbacks(ocultar);
        manejador.postDelayed(ocultar, 8000);
    }

    private void quitarAviso() {
        if (aviso != null) {
            getSystemService(WindowManager.class).removeView(aviso);
            aviso = null;
        }
    }

    @Override public void onInterrupt() { quitarAviso(); }

    @Override
    public void onDestroy() {
        manejador.removeCallbacksAndMessages(null);
        quitarAviso();
        super.onDestroy();
    }
}
