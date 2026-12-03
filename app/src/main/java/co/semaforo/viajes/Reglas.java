package co.semaforo.viajes;

/** Una oferta alcanza un nivel solo si cumple TODOS sus límites. */
public final class Reglas {
    public enum Nivel { ORO, PLATA, BRONCE }

    public static final class Limite {
        public final double minPorKm, minPrecio, maxRecogidaKm, minCalificacion;

        public Limite(double minPorKm, double minPrecio, double maxRecogidaKm, double minCalificacion) {
            this.minPorKm = minPorKm;
            this.minPrecio = minPrecio;
            this.maxRecogidaKm = maxRecogidaKm;
            this.minCalificacion = minCalificacion;
        }

        boolean cumple(Oferta o) {
            return o.precioPorKm() >= minPorKm && o.precio >= minPrecio
                && o.recogidaKm <= maxRecogidaKm && o.calificacion >= minCalificacion;
        }
    }

    public static Nivel clasificar(Oferta o, Limite oro, Limite plata) {
        if (oro.cumple(o)) return Nivel.ORO;
        if (plata.cumple(o)) return Nivel.PLATA;
        return Nivel.BRONCE;
    }
}
