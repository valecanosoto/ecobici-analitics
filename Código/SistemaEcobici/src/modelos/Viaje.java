package modelos;

import java.time.LocalDate;

import utilidades.Validadores;

public class Viaje implements Validadores {
    private String genero;
    private int edad;
    private int bici;
    private int estacionRetiro;
    private LocalDate fechaRetiro;
    private String horaRetiro;
    private int estacionArribo;
    private LocalDate fechaArribo;
    private String horaArribo;

    public Viaje(String genero, int edad, int bici, int estacionRetiro, String fechaRetiro, String horaRetiro,
            int estacionArribo, String fechaArribo, String horaArribo) {
        this.genero = getGeneroValido(genero);
        this.edad = edad;
        this.bici = bici;
        this.estacionRetiro = estacionRetiro;
        this.fechaRetiro = getFechaValida(fechaRetiro);
        this.horaRetiro = horaRetiro;
        this.estacionArribo = estacionArribo;
        this.fechaArribo = getFechaValida(fechaArribo);
        this.horaArribo = horaArribo;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = getGeneroValido(genero);
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        this.edad = edad;
    }

    public int getBici() {
        return bici;
    }

    public void setBici(int bici) {
        this.bici = bici;
    }

    public int getEstacionRetiro() {
        return estacionRetiro;
    }

    public void setEstacionRetiro(int estacionRetiro) {
        this.estacionRetiro = estacionRetiro;
    }

    public LocalDate getFechaRetiro() {
        return fechaRetiro;
    }

    public void setFechaRetiro(String fechaRetiro) {
        this.fechaRetiro = getFechaValida(fechaRetiro);
    }

    public String getHoraRetiro() {
        return horaRetiro;
    }

    public void setHoraRetiro(String horaRetiro) {
        this.horaRetiro = horaRetiro;
    }

    public int getEstacionArribo() {
        return estacionArribo;
    }

    public void setEstacionArribo(int estacionArribo) {
        this.estacionArribo = estacionArribo;
    }

    public LocalDate getFechaArribo() {
        return fechaArribo;
    }

    public void setFechaArribo(String fechaArribo) {
        this.fechaArribo = getFechaValida(fechaArribo);
    }

    public String getHoraArribo() {
        return horaArribo;
    }

    public void setHoraArribo(String horaArribo) {
        this.horaArribo = horaArribo;
    }

}
