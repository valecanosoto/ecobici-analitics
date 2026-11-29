package io;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.concurrent.locks.ReentrantLock;

/** Demo para que main compile: la versión final es de Silvia. */
public class EscritorSincronizado {

    private final BufferedWriter escritor;
    private final ReentrantLock candado = new ReentrantLock();

    public EscritorSincronizado(File archivo) throws IOException {
        escritor = new BufferedWriter(new FileWriter(archivo));
    }

    public void escribir(String linea) throws IOException {
        candado.lock();
        try {
            escritor.write(linea);
            escritor.write("\n");
        } finally {
            candado.unlock();
        }
    }

    public void cerrar() throws IOException {
        escritor.close();
    }
}
