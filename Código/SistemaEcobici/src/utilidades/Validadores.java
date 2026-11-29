package utilidades;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public interface Validadores {

    public default LocalDate getFechaValida(String fecha) {
        try {
            return LocalDate.parse(fecha.strip());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Fecha no válida (se espera AAAA-MM-DD): " + fecha, e);
        }
    }

    public default String getGeneroValido(String genero) {
        genero = genero.strip().toUpperCase();
        if (!genero.equals("M") && !genero.equals("F")) {
            throw new IllegalArgumentException("Genero no puede ser diferente a M o F");
        }
        return genero;
    }
}
