package procesamiento;

import java.io.IOException;

import io.EscritorSincronizado;
import io.LogErrores;
import metricas.Estadisticas;
import modelos.Consulta;

/**
 * Contrato en comun entre ProcesadorSecuencial y ManagerConcurrente
 */
public interface Procesador {

    void procesar(Consulta consulta, EscritorSincronizado salida, LogErrores log)
            throws IOException, InterruptedException;

    /** Tiempo total de ultima ejecucion */
    long getMilis();

    /** Filas de datos leidas en la ultima ejecucion (sin encabezado) */
    long getFilasLeidas();

    /** Hilos que trabajaron en paralelo (1 en secuencial). Se usa para calculo de eficiencia */
    int getHilos();

    /** Estadisticas de la ultima ejecucion */
    Estadisticas getEstadisticas();

    /** Nombre */
    String nombre();
}
