import java.io.File;
import java.nio.file.Path;
import java.util.Scanner;

import interfaz.Menu;
import io.EscritorSincronizado;
import io.LogErrores;
import modelos.Consulta;
import procesamiento.ManagerConcurrente;

public class App {

    /** CSV que se usa por defecto. Se ejecuta desde la raíz del repositorio. */
    private static final Path RUTA_POR_DEFECTO = Path.of("Datos", "muestra.csv");

    public static void main(String[] args) {
        Scanner entrada = new Scanner(System.in);
        Consulta consulta = new Menu(entrada, RUTA_POR_DEFECTO).ejecutar();
        entrada.close();

        if (consulta == null) {
            System.out.println("Hasta luego.");
        } else {
            // La salida y el log quedan junto al CSV (con la ruta por defecto, en
            // Datos/, que Git ignora).
            File carpeta = consulta.getRuta().toFile().getParentFile();
            File archivoSalida = new File(carpeta, "salida.csv");
            File archivoLog = new File(carpeta, "errores.log");
            try {
                EscritorSincronizado salida = new EscritorSincronizado(archivoSalida);
                LogErrores log = new LogErrores(archivoLog);
                try {
                    new ManagerConcurrente().procesar(consulta, salida, log);
                } finally {
                    salida.cerrar();
                    log.cerrar();
                }
                System.out.println("Resultados en " + archivoSalida.getAbsolutePath()
                        + " y " + archivoLog.getAbsolutePath());
            } catch (Exception e) {
                System.out.println("No se pudo procesar el CSV: " + e.getMessage());
            }
        }
    }
}
