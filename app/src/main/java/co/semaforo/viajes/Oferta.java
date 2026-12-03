package co.semaforo.viajes;

public final class Oferta {
    public final double recogidaKm, viajeKm, calificacion, precio;

    public Oferta(double recogidaKm, double viajeKm, double calificacion, double precio) {
        this.recogidaKm = recogidaKm;
        this.viajeKm = viajeKm;
        this.calificacion = calificacion;
        this.precio = precio;
    }

    public double precioPorKm() {
        double total = recogidaKm + viajeKm;
        return total > 0 ? precio / total : 0;
    }
}
