import java.nio.file.Path;
import java.util.Scanner;

import interfaz.Menu;
import modelos.Consulta;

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
            // TODO: aquí se conecta la división del CSV en archivos temporales y los workers.
            System.out.println("Consulta lista para procesar: " + consulta);
        }
    }
}
