package interfaz;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

import filtros.FiltroEdad;
import filtros.FiltroFecha;
import filtros.FiltroSexo;
import modelos.Columnas;
import modelos.Consulta;
import modelos.Filtro;

/**
 * Clase que representa el menú de la aplicación. Permite al usuario agregar
 * filtros, cambiar la ruta del CSV y ejecutar la consulta.
 */
public class Menu {

    private final Scanner entrada;
    private Path ruta;
    private final List<Filtro> filtros = new ArrayList<>();

    /**
     * @param entrada     Scanner desde donde se leen las respuestas del usuario.
     * @param rutaInicial Ruta del CSV que se usa mientras el usuario no la cambie.
     */
    public Menu(Scanner entrada, Path rutaInicial) {
        this.entrada = entrada;
        this.ruta = rutaInicial;
    }

    /**
     * Muestra la introducción y el menú hasta que el usuario inicie el
     * procesamiento o salga.
     *
     * @return La consulta armada, o null si el usuario salió.
     */
    public Consulta ejecutar() {
        mostrarIntroduccion();
        try {
            while (true) {
                mostrarMenu();
                int opcion = leerEntero("Opción: ");
                switch (opcion) {
                    case 1:
                        agregarFiltroFecha();
                        break;
                    case 2:
                        agregarFiltroGenero();
                        break;
                    case 3:
                        agregarFiltroEdad();
                        break;
                    case 4:
                        cambiarRuta();
                        break;
                    case 5:
                        mostrarConfiguracion();
                        break;
                    case 6:
                        quitarFiltros();
                        break;
                    case 7:
                        if (Files.isRegularFile(ruta)) {
                            return new Consulta(ruta, new ArrayList<>(filtros));
                        }
                        System.out.println("No se encontró el archivo: " + ruta + ". Cambia la ruta (opción 4).");
                        break;
                    case 0:
                        return null;
                    default:
                        System.out.println("Opción no válida.");
                }
            }
        } catch (NoSuchElementException e) {
            // Se cerró la entrada, salir sin error.
            return null;
        }
    }

    private void mostrarIntroduccion() {
        System.out.println("========================================================================");
        System.out.println("    Análisis exploratorio de los viajes del sistema de bicicletas");
        System.out.println("                    compartidas Ecobici (CDMX)");
        System.out.println("========================================================================");
        System.out.println("Este programa procesa un archivo CSV con millones de viajes,");
        System.out.println("conserva solo los que cumplen los filtros que elijas y");
        System.out.println("genera un archivo de salida con esos viajes y un análisis");
        System.out.println("estadístico de los mismos.");
        System.out.println();
        System.out.println("El archivo CSV de entrada debe tener las siguientes columnas:");
        System.out.println("    - " + Columnas.colGenero);
        System.out.println("    - " + Columnas.colEdad);
        System.out.println("    - " + Columnas.colBici);
        System.out.println("    - " + Columnas.colEstacionRetiro);
        System.out.println("    - " + Columnas.colFechaRetiro);
        System.out.println("    - " + Columnas.colHoraRetiro);
        System.out.println("    - " + Columnas.colEstacionArribo);
        System.out.println("    - " + Columnas.colFechaArribo);
        System.out.println("    - " + Columnas.colHoraArribo);
        System.out.println();
    }

    private void mostrarMenu() {
        System.out.println("========================================================================");
        System.out.println("                    MENÚ");
        System.out.println("========================================================================");
        System.out.println("1. Agregar filtro por fecha");
        System.out.println("2. Agregar filtro por género");
        System.out.println("3. Agregar filtro por edad");
        System.out.println("4. Cambiar la ruta del CSV");
        System.out.println("5. Ver configuración actual");
        System.out.println("6. Quitar todos los filtros");
        System.out.println("7. Iniciar procesamiento");
        System.out.println("0. Salir");
    }

    private void agregarFiltroFecha() {
        System.out.println("1. " + Columnas.colFechaRetiro);
        System.out.println("2. " + Columnas.colFechaArribo);
        String columna;
        switch (leerEntero("¿Sobre qué columna? ")) {
            case 1:
                columna = Columnas.colFechaRetiro;
                break;
            case 2:
                columna = Columnas.colFechaArribo;
                break;
            default:
                System.out.println("Opción no válida.");
                return;
        }
        String desde = leerTexto("Fecha desde (AAAA-MM-DD): ");
        String hasta = leerTexto("Fecha hasta (AAAA-MM-DD): ");
        try {
            agregar(new FiltroFecha(columna, desde, hasta));
        } catch (IllegalArgumentException e) {
            System.out.println("No se agregó el filtro: " + e.getMessage());
        }
    }

    private void agregarFiltroGenero() {
        String genero = leerTexto("Género (M o F): ");
        try {
            agregar(new FiltroSexo(genero));
        } catch (IllegalArgumentException e) {
            System.out.println("No se agregó el filtro: " + e.getMessage());
        }
    }

    private void agregarFiltroEdad() {
        int desde = leerEntero("Edad desde: ");
        int hasta = leerEntero("Edad hasta: ");
        try {
            agregar(new FiltroEdad(desde, hasta));
        } catch (IllegalArgumentException e) {
            System.out.println("No se agregó el filtro: " + e.getMessage());
        }
    }

    private void agregar(Filtro filtro) {
        filtros.add(filtro);
        System.out.println("Filtro agregado: " + filtro);
    }

    private void quitarFiltros() {
        filtros.clear();
        System.out.println("Se quitaron todos los filtros.");
    }

    private void cambiarRuta() {
        String texto = leerTexto("Ruta del archivo CSV: ");
        try {
            Path nueva = Path.of(texto);
            if (!Files.isRegularFile(nueva)) {
                System.out.println("No se cambió la ruta: el archivo no existe.");
                return;
            }
            ruta = nueva;
            System.out.println("Ruta actualizada: " + ruta);
        } catch (IllegalArgumentException e) {
            System.out.println("No se cambió la ruta: " + e.getMessage());
        }
    }

    private void mostrarConfiguracion() {
        System.out.println("Archivo: " + ruta + (Files.isRegularFile(ruta) ? "" : "  (NO ENCONTRADO)"));
        if (filtros.isEmpty()) {
            System.out.println("Filtros: ninguno (se conservan todos los viajes)");
        } else {
            System.out.println("Filtros:");
            for (Filtro filtro : filtros) {
                System.out.println("  - " + filtro);
            }
        }
    }

    /** Lee una línea y le quita los espacios de los extremos. */
    private String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return entrada.nextLine().strip();
    }

    /** Pide un entero y repite la pregunta hasta que el usuario escriba uno. */
    private int leerEntero(String mensaje) {
        while (true) {
            String texto = leerTexto(mensaje);
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.println("Escribe un número entero.");
            }
        }
    }
}
