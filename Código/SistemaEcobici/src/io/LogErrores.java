package io;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

public class LogErrores implements AutoCloseable {

    private final BufferedWriter escritor;
    private long registros = 0;      // filas registradas (protegido por synchronized)
    private boolean cerrado = false;

    /**
     * Abre o reemplaza el archivo log y escribe una cabecera con la fecha
     */
    public LogErrores(File archivo) throws IOException {
        Path ruta = archivo.toPath();
        Path carpeta = ruta.toAbsolutePath().getParent();
        if (carpeta != null) {
            Files.createDirectories(carpeta);
        }
        escritor = Files.newBufferedWriter(ruta, StandardCharsets.UTF_8);
        escritor.write("# Log de errores generado el " + LocalDateTime.now());
        escritor.newLine();
        escritor.write("# fila (en el CSV original) | contenido de la fila | excepcion");
        escritor.newLine();
    }

    /**
     * Guarda una fila que no se pudo procesar. synchronized: solo un Worker a la
     * vez puede estar dentro, así que las líneas del log no se mezclan.
     *
     * @param fila  num de la fila en el CSV original (1 = primera fila de datos)
     * @param linea texto como venía en el CSV
     * @param e  excepcion que explica el problema
     * @throws IOException si el log ya esta cerrado
     */
    public synchronized void registrar(long fila, String linea, Exception e) throws IOException {
        if (cerrado) {
            throw new IOException("Se intento registrar en un log ya cerrado");
        }
        StringBuilder sb = new StringBuilder();
        sb.append("fila ").append(fila)
                .append(" | ").append(linea)
                .append(" | ").append(describir(e));
        // Si la excepción envuelve a otra (p. ej. LineaInvalidaException con causa
        // NumberFormatException), también se anota la causa original.
        if (e.getCause() != null) {
            sb.append(" | causa: ").append(describir(e.getCause()));
        }
        escritor.write(sb.toString());
        escritor.newLine();
        registros++;
    }

    /** Con mensaje o sin el, si getMessage() es null */
    private static String describir(Throwable t) {
        String mensaje = t.getMessage() == null ? "sin mensaje" : t.getMessage();
        return t.getClass().getSimpleName() + ": " + mensaje;
    }

    /** Num filas mandadas al log */
    public synchronized long getRegistros() {
        return registros;
    }

    /** Vacia y cierra el log */
    public synchronized void cerrar() throws IOException {
        if (!cerrado) {
            cerrado = true;
            escritor.close();
        }
    }

    @Override
    public void close() throws IOException {
        cerrar();
    }
}