package metricas;

/**
 * Definicion de las metricas:
 *
 *   lineas por segundo = filas procesadas / tiempo en segundos
 *   speedup  S(p)      = T_secuencial / T_concurrente(p)
 *   eficiencia E(p)    = S(p) / p          (p = numero de hilos usados)
 *
 * Interpretacion:
 * S = 3 significa "3 veces mas rápido que el secuencial".
 * E = 1 (100 %) ideal: cada hilo aporta todo; E = 0.4 hilo espero mucho tiempo
 * a que otro hilo termine.
 *
 * Obs. se usaron solo metodos static y constructor privado para que nadie la instancie
 */
public final class Metricas {

    private Metricas() {
    }

    public static double lineasPorSegundo(long filas, long nanos) {
        if (nanos <= 0) {
            return 0;   // evita dividir entre cero con archivos diminutos
        }
        return filas / (nanos / 1_000_000_000.0);
    }

    public static double speedup(double tiempoSecuencial, double tiempoConcurrente) {
        if (tiempoConcurrente <= 0) {
            return 0;
        }
        return tiempoSecuencial / tiempoConcurrente;
    }

    public static double eficiencia(double speedup, int hilos) {
        if (hilos <= 0) {
            return 0;
        }
        return speedup / hilos;
    }
}
