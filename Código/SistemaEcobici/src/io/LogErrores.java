package io;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/** Demo para que main compile: la versión final es de Silvia. */
public class LogErrores {

    private final BufferedWriter escritor;

    public LogErrores(File archivo) throws IOException {
        escritor = new BufferedWriter(new FileWriter(archivo));
    }

    public synchronized void registrar(long numLinea, String linea, Exception e) throws IOException {
        escritor.write("fila " + numLinea + ": " + linea + " | " + e.getClass().getSimpleName()
                + ": " + e.getMessage());
        escritor.write("\n");
    }

    public synchronized void cerrar() throws IOException {
        escritor.close();
    }
}
