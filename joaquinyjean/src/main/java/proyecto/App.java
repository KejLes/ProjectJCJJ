package proyecto;

import java.util.TreeMap;
import java.util.List;
import java.util.Scanner;
import java.io.IOException;

import proyecto.colecciones_videojuego.Videojuego;
import proyecto.colecciones_soundtrack.SoundtrackVideojuego;
import proyecto.persistencia.GestorFicherosCSV;
import proyecto.persistencia.GestorFicherosJSON;

/**
 * Clase principal que ensambla todo el proyecto.
 * Gestiona videojuegos (CSV) y soundtracks (JSON).
 */
public class App {
    private static final String RUTA_CSV = "src/main/resources/biblioteca_juegos.csv";
    private static final String RUTA_JSON = "src/main/resources/soundtracks.json";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        GestorFicherosJSON gestorJSON = new GestorFicherosJSON(RUTA_JSON);
        
        // El GestorFicherosCSV es estático según su definición actual
        // TreeMap<Integer, Videojuego> videojuegos = GestorFicherosCSV.leerCSV(RUTA_CSV);

        int opcion = -1;
        while (opcion != 0) {
            System.out.println("----- BIBLIOTECA MULTIMEDIA -----");
            System.out.println("1. Listar Videojuegos (CSV)");
            System.out.println("2. Listar Soundtracks (JSON)");
            System.out.println("3. Buscar Soundtrack por ID");
            System.out.println("4. Buscar Soundtrack por Nombre");
            System.out.println("0. Salir");
            System.out.print("Seleccione una opción: ");

            try {
                opcion = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Por favor, ingrese un número válido.");
                continue;
            }

            try {
                switch (opcion) {
                    case 1:
                        System.out.println("\n--- LISTA DE VIDEOJUEGOS ---");
                        // Asumiendo que RUTA_CSV existe y es válida
                        TreeMap<Integer, Videojuego> videojuegos = GestorFicherosCSV.leerCSV(RUTA_CSV);
                        if (videojuegos.isEmpty()) {
                            System.out.println("No se encontraron videojuegos o el archivo está vacío.");
                        } else {
                            for (Videojuego v : videojuegos.values()) {
                                v.mostrarInfo();
                            }
                        }
                        break;
                    case 2:
                        gestorJSON.listar();
                        break;
                    case 3:
                        System.out.print("Ingrese ID del soundtrack: ");
                        int id = Integer.parseInt(scanner.nextLine());
                        gestorJSON.buscarPorId(id);
                        break;
                    case 4:
                        System.out.print("Ingrese nombre o parte del nombre: ");
                        String nombre = scanner.nextLine();
                        gestorJSON.buscarPorNombre(nombre);
                        break;
                    case 0:
                        System.out.println("Saliendo...");
                        break;
                    default:
                        System.out.println("Opción no válida.");
                }
            } catch (IOException e) {
                System.out.println("Error al procesar archivos: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Ocurrió un error: " + e.getMessage());
            }
            System.out.println();
        }
        scanner.close();
    }
}
