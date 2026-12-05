package io;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.concurrent.locks.ReentrantLock;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class EscritorSincronizado implements AutoCloseable {

    private final BufferedWriter escritor;
    private final ReentrantLock candado = new ReentrantLock();
    private long lineasEscritas = 0;
    private boolean cerrado = false;

    public EscritorSincronizado(File archivo) throws IOException {
        Path ruta = archivo.toPath();
        // Si la carpeta destino no existe, se crea
        Path carpeta = ruta.toAbsolutePath().getParent();
        if (carpeta != null) {
            Files.createDirectories(carpeta);
        }
        // Files.newBufferedWriter para mismo resultado en Windows y
        // Linux)
        escritor = Files.newBufferedWriter(ruta, StandardCharsets.UTF_8);
    }

    public void escribir(String linea) throws IOException {
        candado.lock();
        try {
            if (cerrado) {
                throw new IOException("Se intentó escribir en un archivo de salida ya cerrado");
            }
            escritor.write(linea);
            escritor.newLine();   // separador de linea, segun SO (\r\n en Windows, \n en Linux)
            lineasEscritas++;
        } finally {
            candado.unlock();     // en finally el candado siempre se libera, aun con excepcion
        }
    }

    /** Numero de lineas escritas, contando el encabezado */
    public long getLineasEscritas() {
        candado.lock();
        try {
            return lineasEscritas;
        } finally {
            candado.unlock();
        }
    }

    /**
     * Vacia el buffer y cierra el archivo. La llama App al terminar.
     */
    public void cerrar() throws IOException {
        candado.lock();
        try {
            if (!cerrado) {
                cerrado = true;
                escritor.close();   // close() hace flush() antes de cerrar
            }
        } finally {
            candado.unlock();
        }
    }

    @Override
    public void close() throws IOException {
        cerrar();
    }
}
