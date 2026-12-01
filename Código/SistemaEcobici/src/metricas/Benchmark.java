package metricas;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.TreeSet;

import io.EscritorSincronizado;
import io.LogErrores;
import modelos.Consulta;
import procesamiento.ManagerConcurrente;
import procesamiento.Procesador;
import procesamiento.ProcesadorSecuencial;

/**
 * Descarta primera corrida porque tarda más tiempo por inicializacion de la JVM
 *  - secuencial: promedio de R repeticiones -> T_sec
 *  - hilos con p = 1, 2, 4, ..., 2×CPU partes: promedio de R repeticiones
 *  - speedup = T_sec / T_p,
 *  - eficiencia = speedup / hilos
 * Escribe rendimiento.csv e indica la configuracion con mayor speedup
 */
public class Benchmark {

    private final Consulta consulta;
    private final Path carpeta;
    private final int repeticiones;

    public Benchmark(Consulta consulta, Path carpeta, int repeticiones) {
        this.consulta = consulta;
        this.carpeta = carpeta;
        this.repeticiones = Math.max(1, repeticiones);
    }

    public Path ejecutar() throws IOException, InterruptedException {
        int cpus = Runtime.getRuntime().availableProcessors();
        correrUnaVez(new ProcesadorSecuencial());   // calentamiento, no se usa

        Path csv = carpeta.resolve("rendimiento.csv");
        StringBuilder tabla = new StringBuilder("modo,partes,hilos,tiempo_ms,lineas_por_segundo,speedup,eficiencia\n");

        ProcesadorSecuencial sec = new ProcesadorSecuencial();
        double tSec = promedioMilis(sec);
        agregar(tabla, sec, 1, tSec, tSec);

        TreeSet<Integer> configuraciones = new TreeSet<>();   // ordenadas y sin repetir
        for (int p = 1; p <= 2 * cpus; p *= 2) {
            configuraciones.add(p);
        }
        configuraciones.add(cpus);
        configuraciones.add(2 * cpus);

        double mejorSpeedup = 0;
        int mejorP = 1;
        for (int p : configuraciones) {
            ManagerConcurrente m = new ManagerConcurrente(p);
            double t = promedioMilis(m);
            double s = agregar(tabla, m, p, t, tSec);
            if (s > mejorSpeedup) {
                mejorSpeedup = s;
                mejorP = p;
            }
        }

        Files.writeString(csv, tabla, StandardCharsets.UTF_8);
        System.out.println("\n Rendimiento (" + cpus + " procesadores, " + repeticiones + " repeticiones) ");
        System.out.print(tabla);
        System.out.printf("Optimo: %d partes/hilos (speedup %.2f)%n", mejorP, mejorSpeedup);
        return csv;
    }

    /** Agrega una fila a la tabla y devuelve el speedup. Locale.ROOT = punto decimal siempre. */
    private double agregar(StringBuilder tabla, Procesador p, int partes, double t, double tSec) {
        double s = Metricas.speedup(tSec, t);
        double e = Metricas.eficiencia(s, p.getHilos());
        double lps = Metricas.lineasPorSegundo(p.getFilasLeidas(), (long) (t * 1_000_000));
        tabla.append(String.format(Locale.ROOT, "%s,%d,%d,%.1f,%.0f,%.4f,%.4f%n",
                p.nombre(), partes, p.getHilos(), t, lps, s, e));
        return s;
    }

    private double promedioMilis(Procesador p) throws IOException, InterruptedException {
        long suma = 0;
        for (int i = 0; i < repeticiones; i++) {
            correrUnaVez(p);
            suma += p.getMilis();
        }
        return (double) suma / repeticiones;
    }

    /** Una corrida con su propia salida y log Obs. se sobrescriben en cada corrida). */
    private void correrUnaVez(Procesador p) throws IOException, InterruptedException {
        File salida = carpeta.resolve("benchmark_salida.csv").toFile();
        File log = carpeta.resolve("benchmark_errores.log").toFile();
        EscritorSincronizado es = new EscritorSincronizado(salida);
        LogErrores le = new LogErrores(log);
        try {
            p.procesar(consulta, es, le);
        } finally {   // se cierran aunque procesar() falle
            es.cerrar();
            le.cerrar();
        }
    }
}
