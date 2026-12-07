package procesamiento;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

import io.EscritorSincronizado;
import io.LogErrores;
import metricas.Estadisticas;
import modelos.Consulta;

/**
 * Se crea un solo Worker sobre el csv riginal (primera fila = 1) y llama a run() directamente
 */
public class ProcesadorSecuencial implements Procesador {

    private long milis;
    private long filasLeidas;
    private Estadisticas estadisticas;

    @Override
    public void procesar(Consulta consulta, EscritorSincronizado salida, LogErrores log)
            throws IOException {
        long inicio = System.currentTimeMillis();
        File csv = consulta.getRuta().toFile();

        // 1) Encabezado una vez, en hilos lo hace el Manager con divisor.getEncabezado()
        try (BufferedReader lector = new BufferedReader(new FileReader(csv))) {
            String encabezado = lector.readLine();
            if (encabezado == null) {
                throw new IOException("El CSV está vacío: " + csv);
            }
            salida.escribir(encabezado);
        }

        // 2) Un Worker sobre todo el archivo, en este hilo
        Worker unico = new Worker(csv, 1, consulta.getFiltros(), salida, log);
        unico.run();

        // 3) si el Worker guardo un error grave, se lanza
        if (unico.getError() != null) {
            throw new IOException("El procesamiento secuencial no pudo terminar: "
                    + unico.getError().getMessage(), unico.getError());
        }
        milis = System.currentTimeMillis() - inicio;
        filasLeidas = unico.getLeidas();
        estadisticas = unico.getEstadisticas();

        System.out.println("Filas procesadas: " + filasLeidas);
        System.out.println("Tiempo secuencial: " + milis + " ms");
    }

    @Override
    public long getMilis() {
        return milis;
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
        return 1;
    }

    @Override
    public String nombre() {
        return "Secuencial";
    }
}
