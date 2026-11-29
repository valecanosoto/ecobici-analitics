package utilidades;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

public interface Validadores {

    public default String validarGenero(String genero) {
        genero = genero.strip().toUpperCase();
        if (!genero.equals("M") && !genero.equals("F")) {
            throw new IllegalArgumentException("Genero no puede ser diferente a M o F");
        }
        return genero;
    }

    public default int validarEdad(int edad) {
        if (edad < 0) {
            throw new IllegalArgumentException("La edad no puede ser negativa");
        }
        return edad;
    }
    
    public default LocalDate validarFecha(String fecha) {
        try {
            return LocalDate.parse(fecha.strip());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Fecha no válida (se espera AAAA-MM-DD): " + fecha, e);
        }
    }

    public default LocalTime validarHora(String hora) {
        try {
            return LocalTime.parse(hora.strip());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Hora no válida (se espera HH:MM:SS): " + hora, e);
        }
    }
}
