package co.semaforo.viajes;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Convierte los textos de la pantalla en ofertas. Java puro, se prueba sin Android. */
public final class Analizador {
    private static final Pattern DISTANCIA =
        Pattern.compile("(?<![\\d.,])(\\d+(?:[.,]\\d+)?)\\s*(km|m|metros)(?![\\p{L}\\d])", Pattern.CASE_INSENSITIVE);
    private static final Pattern PRECIO =
        Pattern.compile("(?:COP|\\$)\\s*(\\d{1,3}(?:[.,\\s\\u00a0]\\d{3})+|\\d+)", Pattern.CASE_INSENSITIVE);
    // "4.92", "★ 4,9", "4.85 (120)"
    private static final Pattern CALIFICACION =
        Pattern.compile("^[★⭐\\s]*([1-5][.,]\\d{1,2})\\s*(?:[★⭐])?\\s*(?:\\(\\s*\\d+[^)]*\\))?$");

    /** Supone que en cada tarjeta la primera distancia es la recogida y la segunda el viaje. */
    public static List<Oferta> analizar(List<String> textos) {
        List<Oferta> ofertas = new ArrayList<>();
        Double recogida = null, viaje = null, nota = null, precio = null;
        for (String crudo : textos) {
            String t = crudo.trim();
            Matcher c = CALIFICACION.matcher(t);
            if (c.matches()) {
                if (nota != null) { recogida = viaje = precio = null; } // empieza otra tarjeta
                nota = numero(c.group(1));
            } else {
                Matcher p = PRECIO.matcher(t);
                if (p.find() && precio == null) {
                    precio = Double.parseDouble(p.group(1).replaceAll("\\D", ""));
                }
                Matcher d = DISTANCIA.matcher(t);
                while (d.find()) {
                    double km = numero(d.group(1));
                    if (!d.group(2).equalsIgnoreCase("km")) km /= 1000;
                    if (recogida == null) recogida = km;
                    else if (viaje == null) viaje = km;
                }
            }
            if (recogida != null && viaje != null && nota != null && precio != null) {
                ofertas.add(new Oferta(recogida, viaje, nota, precio));
                recogida = viaje = nota = precio = null;
            }
        }
        return ofertas;
    }

    private static double numero(String s) {
        return Double.parseDouble(s.replace(',', '.'));
    }
}
