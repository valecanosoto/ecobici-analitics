package io;

import java.io.File;
import java.io.IOException;

/** Crea la carpeta temporal de las partes y la borra al final. */
public class GestorTemporal {

    private final File carpeta;

    public GestorTemporal() throws IOException {
        File temporalDelSistema = new File(System.getProperty("java.io.tmpdir"));
        // La hora en el nombre evita que dos corridas usen la misma carpeta.
        carpeta = new File(temporalDelSistema, "partes_" + System.currentTimeMillis());
        if (!carpeta.mkdir()) {
            throw new IOException("No se pudo crear la carpeta temporal: " + carpeta);
        }
    }

    public File getCarpeta() {
        return carpeta;
    }

    /** Borra las partes y luego la carpeta, que solo se puede borrar vacía. */
    public void borrar() throws IOException {
        for (File archivo : carpeta.listFiles()) {
            archivo.delete();
        }
        if (!carpeta.delete()) {   // si quedó alguna parte, la carpeta no se borra
            throw new IOException("No se pudo borrar la carpeta temporal: " + carpeta);
        }
    }
}
