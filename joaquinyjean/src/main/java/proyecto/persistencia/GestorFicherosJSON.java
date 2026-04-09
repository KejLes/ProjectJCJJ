package proyecto.persistencia;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import proyecto.colecciones_soundtrack.SoundtrackVideojuego;

/**
 * Clase para gestionar la persistencia de soundtracks en formato JSON.
 */
public class GestorFicherosJSON {

    private String ruta;

    public GestorFicherosJSON(String ruta) {
        this.ruta = ruta;
    }

    // lee todos los soundtracks del json 
    public List<SoundtrackVideojuego> leerSoundtracks() throws IOException {
        List<SoundtrackVideojuego> lista = new ArrayList<>();

        File archivo = new File(ruta);
        if (!archivo.exists()) {
            return lista;
        }

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(ruta), "UTF-8"))) {

            int id = -1;
            String nombre = null;
            String compositor = null;
            String videojuegoAsociado = null;
            String duracion = null;
            boolean estadoDisponible = false;

            String linea;
            while ((linea = br.readLine()) != null) {
                linea = linea.trim();

                if (linea.equals("{")) {
                    id = -1;
                    nombre = null;
                    compositor = null;
                    videojuegoAsociado = null;
                    duracion = null;
                    estadoDisponible = false;

                } else if (linea.startsWith("\"id\"")) {
                    id = Integer.parseInt(extraerValor(linea));

                } else if (linea.startsWith("\"nombre\"")) {
                    nombre = extraerValor(linea);

                } else if (linea.startsWith("\"compositor\"")) {
                    compositor = extraerValor(linea);

                } else if (linea.startsWith("\"videojuegoAsociado\"")) {
                    videojuegoAsociado = extraerValor(linea);

                } else if (linea.startsWith("\"duracion\"")) {
                    duracion = extraerValor(linea);

                } else if (linea.startsWith("\"estadoDisponible\"")) {
                    estadoDisponible = Boolean.parseBoolean(extraerValor(linea));

                } else if (linea.startsWith("}")) {
                    if (id != -1 && nombre != null) {
                        lista.add(new SoundtrackVideojuego(id, nombre, compositor, videojuegoAsociado, duracion, estadoDisponible));
                    }
                }
            }
        }

        return lista;
    }

    // listar todos los soundtracks
    public void listar() throws IOException {
        List<SoundtrackVideojuego> lista = leerSoundtracks();

        System.out.println("\n Biblioteca de Soundtracks");
        System.out.println("");

        if (lista.isEmpty()) {
            System.out.println("No hay soundtracks registrados.");
            return;
        }

        for (SoundtrackVideojuego s : lista) {
            System.out.println(s.obtenerFormatoDescripcion());
        }

        System.out.println("");
        System.out.println("Total: " + lista.size() + " soundtracks\n");
    }

    // busca por id 
    public void buscarPorId(int id) throws IOException {
        List<SoundtrackVideojuego> lista = leerSoundtracks();

        System.out.println("\n Buscando id " + id + "...");
        boolean encontrado = false;
        for (SoundtrackVideojuego s : lista) {
            if (s.getID() == id) {
                s.mostrarInfo();
                encontrado = true;
                break;
            }
        }

        if (!encontrado) {
            System.out.println("No existe ningún soundtrack con id: " + id + "\n");
        }
    }

    // buscar por nombre (búsqueda parcial) 
    public void buscarPorNombre(String texto) throws IOException {
        List<SoundtrackVideojuego> lista = leerSoundtracks();
        String textoBuscar = texto.toLowerCase();

        System.out.println("\n Resultados para: \"" + texto + "\"");
        System.out.println("");

        boolean hayResultados = false;
        for (SoundtrackVideojuego s : lista) {
            if (s.getNombre().toLowerCase().contains(textoBuscar) ||
                s.getVideojuegoAsociado().toLowerCase().contains(textoBuscar)) {
                System.out.println(s.obtenerFormatoDescripcion());
                hayResultados = true;
            }
        }

        if (!hayResultados) {
            System.out.println(" No hay resultados para: " + texto);
        }
        System.out.println();
    }

    // agregar un soundtrack nuevo
    public void agregar(SoundtrackVideojuego nuevo) throws IOException {
        List<SoundtrackVideojuego> lista = leerSoundtracks();

        if (!nuevo.agregarAlCarrito(nuevo.getDisponible())) {
            System.out.println(" El soundtrack no está disponible.");
            return;
        }
        lista.add(nuevo);
        escribirJSON(lista);
        System.out.println(" Soundtrack agregado: " + nuevo.getNombre() + "\n");
    }

    // escribir la lista entera como json
    private void escribirJSON(List<SoundtrackVideojuego> lista) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(ruta, false), "UTF-8"))) {

            bw.write("[");
            bw.newLine();

            for (int i = 0; i < lista.size(); i++) {
                bw.write(lista.get(i).toJSON());
                if (i < lista.size() - 1) bw.write(",");
                bw.newLine();
            }

            bw.write("]");
            bw.newLine();
        }
    }

    // extraer el valor de una línea json
    private String extraerValor(String linea) {
        if (linea.endsWith(",")) {
            linea = linea.substring(0, linea.length() - 1);
        }

        String[] partes = linea.split(": ", 2);
        if (partes.length < 2) return "";
        String valor = partes[1].trim();

        if (valor.startsWith("\"") && valor.endsWith("\"")) {
            valor = valor.substring(1, valor.length() - 1);
        }

        return valor;
    }
}
