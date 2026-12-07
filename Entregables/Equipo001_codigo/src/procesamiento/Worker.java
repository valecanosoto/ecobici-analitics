package procesamiento;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.List;

import io.EscritorSincronizado;
import io.LogErrores;
import metricas.Estadisticas;
import modelos.Columnas;
import modelos.Filtro;
import modelos.Viaje;

/** Procesa una parte: las filas que cumplen los filtros van a la salida; las mal formadas, al log. */
public class Worker implements Runnable {

    private final File archivo;
    private final long primeraFila;   // en el CSV original
    private final List<Filtro> filtros;
    private final EscritorSincronizado salida;
    private final LogErrores log;

    // Posición de cada columna en el encabezado.
    private int numColumnas;
    private int pGenero, pEdad, pBici, pEstacionRetiro, pFechaRetiro, pHoraRetiro;
    private int pEstacionArribo, pFechaArribo, pHoraArribo;

    private final Estadisticas estadisticas = new Estadisticas();   // propias de este Worker
    private long leidas;
    private Exception error;

    public Worker(File archivo, long primeraFila, List<Filtro> filtros,
            EscritorSincronizado salida, LogErrores log) {
        this.archivo = archivo;
        this.primeraFila = primeraFila;
        this.filtros = filtros;
        this.salida = salida;
        this.log = log;
    }

    @Override
    public void run() {
        try (BufferedReader lector = new BufferedReader(new FileReader(archivo))) {
            leerEncabezado(lector.readLine());

            String linea;
            while ((linea = lector.readLine()) != null) {
                long fila = primeraFila + leidas;   // fila en el CSV original
                leidas++;
                try {
                    Viaje viaje = crearViaje(linea);
                    if (viaje.cumpleFiltros(filtros)) {
                        salida.escribir(linea);
                        estadisticas.agregar(viaje);
                    }
                } catch (IllegalArgumentException e) {   // también atrapa NumberFormatException
                    log.registrar(fila, linea, e);
                }
            }
        } catch (Exception e) {   // run() no puede lanzar checked; el Manager revisa getError()
            error = e;
        }
    }

    private void leerEncabezado(String encabezado) {
        String[] nombres = encabezado.split(",");
        numColumnas = nombres.length;
        pGenero = posicion(nombres, Columnas.colGenero);
        pEdad = posicion(nombres, Columnas.colEdad);
        pBici = posicion(nombres, Columnas.colBici);
        pEstacionRetiro = posicion(nombres, Columnas.colEstacionRetiro);
        pFechaRetiro = posicion(nombres, Columnas.colFechaRetiro);
        pHoraRetiro = posicion(nombres, Columnas.colHoraRetiro);
        pEstacionArribo = posicion(nombres, Columnas.colEstacionArribo);
        pFechaArribo = posicion(nombres, Columnas.colFechaArribo);
        pHoraArribo = posicion(nombres, Columnas.colHoraArribo);
    }

    private int posicion(String[] nombres, String columna) {
        for (int i = 0; i < nombres.length; i++) {
            if (nombres[i].equals(columna)) {
                return i;
            }
        }
        throw new IllegalArgumentException("El CSV no tiene la columna " + columna);
    }

    /** Lanza IllegalArgumentException si la fila no es un viaje válido. */
    private Viaje crearViaje(String linea) {
        String[] campos = linea.split(",");
        if (campos.length != numColumnas) {   // sin esto, una fila corta lanzaría ArrayIndexOutOfBoundsException
            throw new IllegalArgumentException("La fila tiene " + campos.length
                    + " columnas y el encabezado " + numColumnas);
        }
        return new Viaje(
                campos[pGenero],
                Integer.parseInt(campos[pEdad]),
                Integer.parseInt(campos[pBici]),
                campos[pEstacionRetiro],
                campos[pFechaRetiro],
                campos[pHoraRetiro],
                campos[pEstacionArribo],
                campos[pFechaArribo],
                campos[pHoraArribo]);
    }

    public Estadisticas getEstadisticas() {
        return estadisticas;
    }

    public long getLeidas() {
        return leidas;
    }

    public Exception getError() {
        return error;
    }
}
