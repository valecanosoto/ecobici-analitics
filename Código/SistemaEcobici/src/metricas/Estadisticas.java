package metricas;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import modelos.Viaje;

/**
 * Conteos de los viajes que cumplen los filtros. Cada Worker tiene su propio
 * objeto (por eso no usa candados) y al final se juntan con combinar().
 */
public class Estadisticas {

    private long total;
    private long hombres;
    private long mujeres;
    private long otros;           // genero "O"
    private long sinDato;         // cualquier otro valor: "?", vacio, etc.
    private long conDuracion;     // viajes usados en el promedio
    private long duracionNegativa; // arribo anterior al retiro, no se promedian
    private long sumaSegundos;
    private final long[] retirosPorHora = new long[24];
    private final Map<String, Long> retiros = new HashMap<>();
    private final Map<String, Long> arribos = new HashMap<>();

    /** Cuenta un viaje. */
    public void agregar(Viaje viaje) {
        total++;
        switch (viaje.getGenero()) {
            case "M" -> hombres++;
            case "F" -> mujeres++;
            case "O" -> otros++;
            default -> sinDato++;
        }
        long segundos = Duration.between(
                LocalDateTime.of(viaje.getFechaRetiro(), viaje.getHoraRetiro()),
                LocalDateTime.of(viaje.getFechaArribo(), viaje.getHoraArribo())).getSeconds();
        if (segundos >= 0) {
            conDuracion++;
            sumaSegundos += segundos;
        } else {
            duracionNegativa++;
        }
        retirosPorHora[viaje.getHoraRetiro().getHour()]++;
        retiros.merge(viaje.getEstacionRetiro(), 1L, Long::sum);
        arribos.merge(viaje.getEstacionArribo(), 1L, Long::sum);
    }

    /** Suma a este objeto los conteos de otro. */
    public void combinar(Estadisticas otra) {
        total += otra.total;
        hombres += otra.hombres;
        mujeres += otra.mujeres;
        otros += otra.otros;
        sinDato += otra.sinDato;
        conDuracion += otra.conDuracion;
        duracionNegativa += otra.duracionNegativa;
        sumaSegundos += otra.sumaSegundos;
        for (int h = 0; h < 24; h++) {
            retirosPorHora[h] += otra.retirosPorHora[h];
        }
        otra.retiros.forEach((estacion, n) -> retiros.merge(estacion, n, Long::sum));
        otra.arribos.forEach((estacion, n) -> arribos.merge(estacion, n, Long::sum));
    }

    /** Escribe el resumen con un dato por fila: categoria,clave,valor. */
    public void escribirCsv(Path archivo) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
            fila(w, "categoria", "clave", "valor");
            fila(w, "general", "total_viajes", total);
            fila(w, "genero", "total_viajes_H", hombres);
            fila(w, "genero", "porcentaje_H", porcentaje(hombres));
            fila(w, "genero", "total_viajes_M", mujeres);
            fila(w, "genero", "porcentaje_M", porcentaje(mujeres));
            fila(w, "genero", "total_viajes_Otros", otros);
            fila(w, "genero", "porcentaje_Otros", porcentaje(otros));
            fila(w, "genero", "total_viajes_SinDato", sinDato);
            fila(w, "genero", "porcentaje_SinDato", porcentaje(sinDato));
            double minutos = conDuracion == 0 ? 0 : sumaSegundos / 60.0 / conDuracion;
            fila(w, "duracion", "promedio_minutos", String.format(Locale.ROOT, "%.2f", minutos));
            fila(w, "duracion", "viajes_con_duracion_negativa", duracionNegativa);
            for (int h = 0; h < 24; h++) {
                fila(w, "retiros_por_hora", String.format("%02d", h), retirosPorHora[h]);
            }
            escribirEstaciones(w, "retiros_por_estacion", retiros);
            escribirEstaciones(w, "arribos_por_estacion", arribos);
        }
    }

    /** Estaciones de la mas usada a la menos usada. */
    private void escribirEstaciones(BufferedWriter w, String categoria, Map<String, Long> mapa)
            throws IOException {
        var ordenadas = mapa.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .toList();
        for (var e : ordenadas) {
            fila(w, categoria, e.getKey(), e.getValue());
        }
    }

    private String porcentaje(long parte) {
        double p = total == 0 ? 0 : 100.0 * parte / total;
        return String.format(Locale.ROOT, "%.2f", p);
    }

    private void fila(BufferedWriter w, String categoria, String clave, Object valor) throws IOException {
        w.write(categoria + "," + clave + "," + valor);
        w.newLine();
    }
}
