package modelos;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import utilidades.Validadores;

/**
 * Clase que representa un viaje en el sistema.
 */
public class Viaje implements Validadores {
    private String genero;
    private int edad;
    private int bici;
    private String estacionRetiro;
    private LocalDate fechaRetiro;
    private LocalTime horaRetiro;
    private String estacionArribo;
    private LocalDate fechaArribo;
    private LocalTime horaArribo;

    /**
     * Constructor de la clase Viaje.
     * @param genero El género del usuario.
     * @param edad La edad del usuario.
     * @param bici El número de la bicicleta utilizada.
     * @param estacionRetiro La estación de retiro.
     * @param fechaRetiro La fecha de retiro.
     * @param horaRetiro La hora de retiro.
     * @param estacionArribo La estación de arribo.
     * @param fechaArribo La fecha de arribo.
     * @param horaArribo La hora de arribo.
     */
    public Viaje(String genero, int edad, int bici, String estacionRetiro, String fechaRetiro, String horaRetiro,
            String estacionArribo, String fechaArribo, String horaArribo) {
        this.genero         = genero.strip().toUpperCase();
        this.edad           = validarEdad(edad);
        this.bici           = bici;
        this.estacionRetiro = estacionRetiro;
        this.fechaRetiro    = validarFecha(fechaRetiro);
        this.horaRetiro     = validarHora(horaRetiro);
        this.estacionArribo = estacionArribo;
        this.fechaArribo    = validarFecha(fechaArribo);
        this.horaArribo     = validarHora(horaArribo);
    }

    /**
     * Indica si el viaje cumple todos los filtros (Y lógico).
     * Con la lista vacía devuelve true.
     * 
     * @param filtros Lista de filtros a aplicar.
     * @return true si el viaje cumple todos los filtros, false en caso contrario.
     */
    public boolean cumpleFiltros(List<Filtro> filtros) {
        for (Filtro filtro : filtros) {
            if (!filtro.cumpleFiltro(this)) {
                return false;
            }
        }
        return true;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero.strip().toUpperCase();
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        this.edad = validarEdad(edad);
    }

    public int getBici() {
        return bici;
    }

    public void setBici(int bici) {
        this.bici = bici;
    }

    public String getEstacionRetiro() {
        return estacionRetiro;
    }

    public void setEstacionRetiro(String estacionRetiro) {
        this.estacionRetiro = estacionRetiro;
    }

    public LocalDate getFechaRetiro() {
        return fechaRetiro;
    }

    public void setFechaRetiro(String fechaRetiro) {
        this.fechaRetiro = validarFecha(fechaRetiro);
    }

    public LocalTime getHoraRetiro() {
        return horaRetiro;
    }

    public void setHoraRetiro(String horaRetiro) {
        this.horaRetiro = validarHora(horaRetiro);
    }

    public String getEstacionArribo() {
        return estacionArribo;
    }

    public void setEstacionArribo(String estacionArribo) {
        this.estacionArribo = estacionArribo;
    }

    public LocalDate getFechaArribo() {
        return fechaArribo;
    }

    public void setFechaArribo(String fechaArribo) {
        this.fechaArribo = validarFecha(fechaArribo);
    }

    public LocalTime getHoraArribo() {
        return horaArribo;
    }

    public void setHoraArribo(String horaArribo) {
        this.horaArribo = validarHora(horaArribo);
    }

    @Override
    public String toString() {
        return "Viaje [genero=" + genero + ", edad=" + edad + ", bici=" + bici + ", estacionRetiro=" + estacionRetiro
                + ", fechaRetiro=" + fechaRetiro + ", horaRetiro=" + horaRetiro + ", estacionArribo=" + estacionArribo
                + ", fechaArribo=" + fechaArribo + ", horaArribo=" + horaArribo + "]";
    }
}