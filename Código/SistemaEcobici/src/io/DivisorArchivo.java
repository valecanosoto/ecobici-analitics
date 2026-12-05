package io;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Parte el CSV en parte_1.csv, parte_2.csv, ..., cada una con el encabezado. */
public class DivisorArchivo {

    private String encabezado;
    private long filasPorParte;

    /** Divide en bloques seguidos de filas */
    public List<File> dividir(File csv, int partes, File carpetaTemporal) throws IOException {
        // 1) Contar las líneas (la primera es el encabezado).
        long totalLineas = contarLineas(csv);
        if (totalLineas == 0) {
            throw new IOException("El CSV está vacío: " + csv);
        }
        long filas = totalLineas - 1;
        if (filas < partes) {   // CSV chico: menos partes
            partes = (int) Math.max(1, filas);
        }

        // 2) Filas por parte.
        filasPorParte = filas / partes;
        long sobrante = filas % partes;

        // 3) Copiar a cada parte el encabezado y sus filas.
        List<File> archivosPartes = new ArrayList<>();
        try (BufferedReader lector = new BufferedReader(new FileReader(csv))) {
            encabezado = lector.readLine();
            for (int i = 1; i <= partes; i++) {
                long cuantas = filasPorParte;
                if (i == partes) {
                    cuantas = filasPorParte + sobrante;
                }
                File archivoParte = new File(carpetaTemporal, "parte_" + i + ".csv");
                try (BufferedWriter escritor = new BufferedWriter(new FileWriter(archivoParte))) {
                    escritor.write(encabezado);
                    escritor.write("\n");
                    for (long j = 0; j < cuantas; j++) {
                        escritor.write(lector.readLine());
                        escritor.write("\n");
                    }
                }
                archivosPartes.add(archivoParte);
            }
        }
        return archivosPartes;
    }

    public String getEncabezado() {
        return encabezado;
    }

    /** Número en el CSV original de la primera fila de una parte (indice 0 = parte_1). */
    public long getPrimeraFila(int indice) {
        return indice * filasPorParte + 1;
    }

    private long contarLineas(File archivo) throws IOException {
        long lineas = 0;
        try (BufferedReader lector = new BufferedReader(new FileReader(archivo))) {
            while (lector.readLine() != null) {
                lineas++;
            }
        }
        return lineas;
    }
}
