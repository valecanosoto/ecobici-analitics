package filtros;

import java.time.LocalDate;

import modelos.Filtro;
import modelos.Viaje;
import modelos.Columnas;
import utilidades.Validadores;

/**
 * Filtro para filtrar viajes por fecha.
 */
public class FiltroFecha extends Filtro implements Columnas, Validadores {

    private final LocalDate fechaDesde;
    private final LocalDate fechaHasta;

    /**
     * Constructor para crear un filtro de fecha.
     *
     * @param columna    Nombre de la columna por la que se va a filtrar.
     * @param fechaDesde Fecha desde.
     * @param fechaHasta Fecha hasta.
     */
    public FiltroFecha(String columna, String fechaDesde, String fechaHasta) {
        columna = columna.strip();
        // Validar que la columna sea una de las columnas de fecha del modelo Viaje
        if (!columna.equalsIgnoreCase(colFechaRetiro) && !columna.equalsIgnoreCase(colFechaArribo)) {
            throw new IllegalArgumentException(
                    "Columna no puede ser diferente a " + colFechaRetiro + " o " + colFechaArribo);
        }
        super(columna);
        // Validar que las fechas sean válidas y que fechaDesde sea menor o igual a
        // fechaHasta
        LocalDate fechaDesdeValida = getFechaValida(fechaDesde);
        LocalDate fechaHastaValida = getFechaValida(fechaHasta);
        if (fechaDesdeValida.compareTo(fechaHastaValida) > 0) {
            throw new IllegalArgumentException("Fecha desde no puede ser mayor a fecha hasta");
        }
        this.fechaDesde = fechaDesdeValida;
        this.fechaHasta = fechaHastaValida;
    }

    /**
     * Verifica si un viaje cumple con el filtro de fecha.
     *
     * @param viaje Viaje a verificar.
     * @return true si el viaje cumple con el filtro, false en caso contrario.
     */
    @Override
    public boolean cumpleFiltro(Viaje viaje) {
        // Verificar si la columna es colFechaRetiro o colFechaArribo
        if (this.columna.equalsIgnoreCase(colFechaRetiro)) {
            // Comparar la fecha de retiro del viaje con las fechas del filtro
            if (viaje.getFechaRetiro().compareTo(fechaDesde) >= 0
                    && viaje.getFechaRetiro().compareTo(fechaHasta) <= 0) {
                return true;
            } else {
                return false;
            }
        } else {
            // Comparar la fecha de arribo del viaje con las fechas del filtro
            if (viaje.getFechaArribo().compareTo(fechaDesde) >= 0
                    && viaje.getFechaArribo().compareTo(fechaHasta) <= 0) {
                return true;
            } else {
                return false;
            }
        }
    }

    public LocalDate getFechaDesde() {
        return fechaDesde;
    }

    public LocalDate getFechaHasta() {
        return fechaHasta;
    }

    @Override
    public String toString() {
        return "FiltroFecha [columna=" + columna + ", fechaDesde=" + fechaDesde + ", fechaHasta=" + fechaHasta + "]";
    }
}
