package modelos;

/**
 * Clase abstracta que representa un filtro para los viajes.
 */
public abstract class Filtro {

    protected final String columna;

    /**
     * Constructor de la clase Filtro.
     *
     * @param columna La columna de la base de datos a la que se aplicará el filtro.
     */
    public Filtro(String columna) {
        this.columna = columna;
    }

    /**
     * Método abstracto que determina si un viaje cumple con el filtro.
     *
     * @param viaje El viaje a evaluar.
     * @return true si el viaje cumple con el filtro, false en caso contrario.
     */
    public abstract boolean cumpleFiltro(Viaje viaje);

    public String getColumna() {
        return columna;
    }

}