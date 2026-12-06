import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import interfaz.Menu;
import io.EscritorSincronizado;
import io.LogErrores;
import metricas.Benchmark;
import metricas.Metricas;
import modelos.Consulta;
import procesamiento.ManagerConcurrente;
import procesamiento.Procesador;
import procesamiento.ProcesadorSecuencial;

public class App {

    /** CSV que se usa por defecto. Se ejecuta desde la raíz del repositorio. */
    private static final Path RUTA_POR_DEFECTO = Path.of("Datos", "muestra.csv");

    public static void main(String[] args) {
        Scanner entrada = new Scanner(System.in,
        System.getProperty("stdin.encoding", System.getProperty("native.encoding")));
        Consulta consulta = new Menu(entrada, RUTA_POR_DEFECTO).ejecutar();

        if (consulta == null) {
            System.out.println("Hasta luego.");
            return;
        }
        int modo = elegirModo(entrada);   // antes de cerrar el Scanner
        entrada.close();

        // toAbsolutePath() se usa para que getParent() nunca sea null
        Path carpetaCsv = consulta.getRuta().toAbsolutePath().getParent();
        String marca = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        Path carpeta = carpetaCsv.resolve("Resultados_" + marca);

        try {
            Files.createDirectories(carpeta);
            switch (modo) {
                case 1 -> correr(new ProcesadorSecuencial(), consulta, carpeta, "salida.csv", "errores.log");
                case 2 -> correr(new ManagerConcurrente(), consulta, carpeta, "salida.csv", "errores.log");
                case 3 -> comparar(consulta, carpeta);
                case 4 -> System.out.println("Tabla: " + new Benchmark(consulta, carpeta, 3).ejecutar());
                default -> System.out.println("Modo no válido.");
            }
        } catch (IOException e) {
            System.out.println("Error de entrada/salida: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("El procesamiento fue interrumpido.");
        }
    }

    private static int elegirModo(Scanner entrada) {
        System.out.println("1. Secuencial");
        System.out.println("2. Con hilos (Manager-Worker)");
        System.out.println("3. Ambos y comparar");
        System.out.println("4. Experimento de rendimiento (rendimiento.csv)");
        while (true) {
            System.out.print("Modo: ");
            try {
                int m = Integer.parseInt(entrada.nextLine().strip());
                if (m >= 1 && m <= 4) {
                    return m;
                }
            } catch (NumberFormatException e) {
                // se vuelve a preguntar
            }
            System.out.println("Escribe 1, 2, 3 o 4.");
        }
    }

    /** Corre un procesador; salida y log se cierran en finally aunque haya error */
    private static void correr(Procesador p, Consulta consulta, Path carpeta,
                               String nombreSalida, String nombreLog) throws IOException, InterruptedException {
        File archivoSalida = carpeta.resolve(nombreSalida).toFile();
        File archivoLog = carpeta.resolve(nombreLog).toFile();
        System.out.println("=== " + p.nombre() + " ===");
        EscritorSincronizado salida = new EscritorSincronizado(archivoSalida);
        LogErrores log = new LogErrores(archivoLog);
        try {
            p.procesar(consulta, salida, log);
        } finally {
            salida.cerrar();
            log.cerrar();
        }
        System.out.println("Resultados en " + archivoSalida + " y " + archivoLog);

        Path resumen = carpeta.resolve(nombreSalida.replace("salida", "resumen_estadistico"));
        p.getEstadisticas().escribirCsv(resumen);
        System.out.println("Resumen estadístico en " + resumen);
    }

    /** Secuencial vs hilos con salidas separadas y metricas de comparacion */
    private static void comparar(Consulta consulta, Path carpeta) throws IOException, InterruptedException {
        Procesador sec = new ProcesadorSecuencial();
        correr(sec, consulta, carpeta, "salida_secuencial.csv", "errores_secuencial.log");
        Procesador con = new ManagerConcurrente();
        correr(con, consulta, carpeta, "salida_hilos.csv", "errores_hilos.log");

        double speedup = Metricas.speedup(sec.getMilis(), con.getMilis());
        System.out.println("========== Comparacion ==========");
        System.out.println("Tiempo secuencial:  " + sec.getMilis() + " ms");
        System.out.println("Tiempo concurrente: " + con.getMilis() + " ms (" + con.getHilos() + " hilos)");
        System.out.printf("Lineas/s: %,.0f (sec) vs %,.0f (hilos)%n",
                Metricas.lineasPorSegundo(sec.getFilasLeidas(), sec.getMilis() * 1_000_000),
                Metricas.lineasPorSegundo(con.getFilasLeidas(), con.getMilis() * 1_000_000));
        System.out.printf("Speedup: %.2f | Eficiencia: %.1f %%%n",
                speedup, Metricas.eficiencia(speedup, con.getHilos()) * 100);
    }
}