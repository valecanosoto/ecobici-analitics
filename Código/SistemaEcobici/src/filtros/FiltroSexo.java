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
     * @param columna Nombre de la columna por la que se va a filtrar.
     * @param genero  Género por el que se va a filtrar.
     */
    public FiltroSexo(String columna, String genero) {
        super(columna.strip());
        this.genero = getGeneroValido(genero);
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
        if (viaje.getGenero().equals(genero)) {
            return true;
        } else {
            return false;
        }
    }
}
