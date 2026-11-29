package modelos;

import java.nio.file.Path;
import java.util.List;

/**
 * Clase que representa una consulta a la base de datos de viajes. Contiene la
 * ruta del archivo CSV de origen y una lista de filtros a aplicar. Un viaje
 * debe cumplir todos los filtros para ser considerado en la consulta.
 */
public class Consulta {

    private final Path ruta;
    private final List<Filtro> filtros;

    /**
     * Constructor de la clase Consulta.
     * 
     * @param ruta    Ruta del archivo CSV de origen.
     * @param filtros Filtros a aplicar.
     */
    public Consulta(Path ruta, List<Filtro> filtros) {
        this.ruta = ruta;
        this.filtros = filtros;
    }

    public Path getRuta() {
        return ruta;
    }

    public List<Filtro> getFiltros() {
        return filtros;
    }

    @Override
    public String toString() {
        return "Consulta [ruta=" + ruta + ", filtros=" + filtros + "]";
    }
}
