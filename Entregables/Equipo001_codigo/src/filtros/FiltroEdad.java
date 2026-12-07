package filtros;

import modelos.Filtro;
import modelos.Viaje;
import modelos.Columnas;
import utilidades.Validadores;

/**
 * Filtro para filtrar viajes por edad.
 */
public class FiltroEdad extends Filtro implements Columnas, Validadores {

    private final int edadDesde;
    private final int edadHasta;

    /**
     * Constructor para crear un filtro de edad.
     *
     * @param edadDesde Edad desde.
     * @param edadHasta Edad hasta.
     */
    public FiltroEdad(int edadDesde, int edadHasta) {
        super(colEdad);
        int edadDesdeValida = validarEdad(edadDesde);
        int edadHastaValida = validarEdad(edadHasta);
        if (edadDesdeValida > edadHastaValida) {
            throw new IllegalArgumentException("Edad desde no puede ser mayor a edad hasta");
        }
        this.edadDesde = edadDesdeValida;
        this.edadHasta = edadHastaValida;
    }

    /**
     * Verifica si un viaje cumple con el filtro de edad.
     *
     * @param viaje Viaje a verificar.
     * @return true si el viaje cumple con el filtro, false en caso contrario.
     */
    @Override
    public boolean cumpleFiltro(Viaje viaje) {
        return viaje.getEdad() >= edadDesde && viaje.getEdad() <= edadHasta;
    }

    public int getEdadDesde() {
        return edadDesde;
    }

    public int getEdadHasta() {
        return edadHasta;
    }

    @Override
    public String toString() {
        return "FiltroEdad [columna=" + columna + ", edadDesde=" + edadDesde + ", edadHasta=" + edadHasta + "]";
    }
}
