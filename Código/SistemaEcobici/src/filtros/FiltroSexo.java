package filtros;

import modelos.Filtro;
import modelos.Viaje;
import modelos.Columnas;
import utilidades.Validadores;

/**
 * Filtro para filtrar viajes por género.
 */
public class FiltroSexo extends Filtro implements Columnas, Validadores {

    private final String genero;

    /**
     * Constructor para crear un filtro de género.
     *
     * @param genero  Género por el que se va a filtrar.
     */
    public FiltroSexo(String genero) {
        super(colGenero);
        this.genero = validarGenero(genero);
    }

    /**
     * Verifica si un viaje cumple con el filtro de género.
     *
     * @param viaje Viaje a verificar.
     * @return true si el viaje cumple con el filtro, false en caso contrario.
     */
    @Override
    public boolean cumpleFiltro(Viaje viaje) {

        // Comparar el género del viaje con el filtro
        return viaje.getGenero().equals(genero);
    }

    public String getGenero() {
        return genero;
    }

    @Override
    public String toString() {
        return "FiltroSexo [columna=" + columna + ", genero=" + genero + "]";
    }
}
