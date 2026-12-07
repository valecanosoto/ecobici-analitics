package procesamiento;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import io.DivisorArchivo;
import io.EscritorSincronizado;
import io.GestorTemporal;
import io.LogErrores;
import metricas.Estadisticas;
import modelos.Consulta;



/** Versión con hilos (Manager-Worker): una parte del CSV por procesador y un Worker por parte. */
public class ManagerConcurrente implements Procesador {

    private final int numPartes;      // cuántos subarchivos e hilos usar
    private long milis;               // tiempo total de la ultima ejecucion
    private long milisDivision;       // de ese total, cuanto tomo dividir
    private long filasLeidas;
    private int hilos;
    private Estadisticas estadisticas;

    public ManagerConcurrente() {
        this(Runtime.getRuntime().availableProcessors());
    }

    /** Para el benchmark: 1, 2, 4, ..., 2×CPU partes. */
    public ManagerConcurrente(int numPartes) {
        if (numPartes < 1) {
            throw new IllegalArgumentException("Debe haber al menos 1 parte");
        }
        this.numPartes = numPartes;
    }

    @Override
    public void procesar(Consulta consulta, EscritorSincronizado salida, LogErrores log)
            throws IOException, InterruptedException {
        long inicio = System.currentTimeMillis();
        GestorTemporal temporal = new GestorTemporal();
        try {
            // 1) Dividir: una parte por procesador.
            int procesadores = numPartes;
            DivisorArchivo divisor = new DivisorArchivo();
            List<File> partes = divisor.dividir(consulta.getRuta().toFile(), procesadores,
                    temporal.getCarpeta());
            long finDivision = System.currentTimeMillis();

            salida.escribir(divisor.getEncabezado());   // una sola vez, antes de los Workers

            // 2) Un Worker por parte en un pool fijo.
            ExecutorService pool = Executors.newFixedThreadPool(partes.size());
            List<Worker> workers = new ArrayList<>();
            for (int i = 0; i < partes.size(); i++) {
                Worker worker = new Worker(partes.get(i), divisor.getPrimeraFila(i),
                        consulta.getFiltros(), salida, log);
                workers.add(worker);
                pool.execute(worker);
            }

            // 3) Esperar a que terminen.
            pool.shutdown();
            while (!pool.isTerminated()) {
                Thread.sleep(10);   // sin sleep, main ocupa un procesador mientras espera
            }
            long fin = System.currentTimeMillis();

            // 4) Revisar errores y sumar filas.
            long filas = 0;
            Estadisticas globales = new Estadisticas();
            for (Worker worker : workers) {
                if (worker.getError() != null) {
                    throw new IOException("Un Worker no pudo terminar: " + worker.getError().getMessage());
                }
                filas += worker.getLeidas();
                globales.combinar(worker.getEstadisticas());   // los hilos ya terminaron
            }

            long ms = fin - inicio;
            System.out.println("Hilos: " + partes.size() + ", uno por parte");
            System.out.println("Filas procesadas: " + filas);
            System.out.println("Tiempo con hilos: " + ms + " ms (dividir: " + (finDivision - inicio) + " ms)");
            System.out.println("Filas por segundo: " + filas * 1000.0 / ms);

            // guardar resultados para App y Benchmark
            this.milis = ms;
            this.milisDivision = finDivision - inicio;
            this.filasLeidas = filas;
            this.hilos = partes.size();
            this.estadisticas = globales;
        } finally {
            temporal.borrar();
        }
    }

    //getters del contrato Procesador
    @Override
    public long getMilis() {
        return milis;
    }

    public long getMilisDivision() {
        return milisDivision;
    }

    @Override
    public long getFilasLeidas() {
        return filasLeidas;
    }

    @Override
    public Estadisticas getEstadisticas() {
        return estadisticas;
    }

    @Override
    public int getHilos() {
        return hilos;
    }

    @Override
    public String nombre() {
        return "Hilos (" + numPartes + " partes)";
    }
}

