package modelos;

public abstract class Filtro {

    protected final String columna;

    public Filtro(String columna) {
        this.columna = columna;
    }

    public abstract boolean cumpleFiltro(Viaje viaje);

    public String getColumna() {
        return columna;
    }

}