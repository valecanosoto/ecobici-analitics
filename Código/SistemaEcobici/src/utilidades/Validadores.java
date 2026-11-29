package utilidades;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

/**
 * Interfaz que contiene métodos de validación para los datos de los viajes.
 */
public interface Validadores {

    /**
     * Valida el género del usuario.
     *
     * @param genero El género a validar.
     * @return El género validado normalizado.
     * @throws IllegalArgumentException Si el género no es "M" o "F".
     */
    public default String validarGenero(String genero) {
        genero = genero.strip().toUpperCase();
        if (!genero.equals("M") && !genero.equals("F")) {
            throw new IllegalArgumentException("Genero no puede ser diferente a M o F");
        }
        return genero;
    }

    /**
     * Valida la edad del usuario.
     *
     * @param edad La edad a validar.
     * @return La edad validada.
     * @throws IllegalArgumentException Si la edad es negativa.
     */
    public default int validarEdad(int edad) {
        if (edad < 0) {
            throw new IllegalArgumentException("La edad no puede ser negativa");
        }
        return edad;
    }
    
    /**
     * Valida la fecha en formato AAAA-MM-DD.
     *
     * @param fecha La fecha a validar.
     * @return La fecha validada como LocalDate.
     * @throws IllegalArgumentException Si la fecha no tiene el formato correcto.
     */
    public default LocalDate validarFecha(String fecha) {
        try {
            return LocalDate.parse(fecha.strip());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Fecha no válida (se espera AAAA-MM-DD): " + fecha, e);
        }
    }

    /**
     * Valida la hora en formato HH:MM:SS.
     *
     * @param hora La hora a validar.
     * @return La hora validada como LocalTime.
     * @throws IllegalArgumentException Si la hora no tiene el formato correcto.
     */
    public default LocalTime validarHora(String hora) {
        try {
            return LocalTime.parse(hora.strip());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Hora no válida (se espera HH:MM:SS): " + hora, e);
        }
    }
}
