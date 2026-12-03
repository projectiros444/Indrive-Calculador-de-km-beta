import co.semaforo.viajes.*;
import java.util.List;

public class Pruebas {
    static void ok(boolean c, String que) {
        if (!c) throw new AssertionError(que);
        System.out.println("OK " + que);
    }
    public static void main(String[] a) {
        Reglas.Limite oro = new Reglas.Limite(1800, 8000, 1.5, 4.8), plata = new Reglas.Limite(1300, 6000, 2.5, 4.5);
        List<Oferta> r = Analizador.analizar(List.of("Ana", "4.92 (120)", "COP 12.000", "~800 m", "Calle 10 # 5-20", "5,2 km"));
        ok(r.size() == 1 && r.get(0).recogidaKm == 0.8 && r.get(0).viajeKm == 5.2 && r.get(0).precio == 12000, "lectura básica");
        ok(Reglas.clasificar(r.get(0), oro, plata) == Reglas.Nivel.ORO, "oro");
        r = Analizador.analizar(List.of("★ 4,6", "$ 9,000", "2 km", "4 km", "5.0", "$5.000", "3 km", "6 km"));
        ok(r.size() == 2, "dos tarjetas");
        ok(Reglas.clasificar(r.get(0), oro, plata) == Reglas.Nivel.PLATA, "plata");
        ok(Reglas.clasificar(r.get(1), oro, plata) == Reglas.Nivel.BRONCE, "bronce");
        ok(Analizador.analizar(List.of("4.9", "$8.000", "1 km")).isEmpty(), "tarjeta incompleta");
        ok(Analizador.analizar(List.of("4.9", "$8.000", "5 min", "Cra 7 #45 m 3")).isEmpty() , "minutos no son metros");
    }
}
