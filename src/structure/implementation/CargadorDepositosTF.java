package structure.implementation;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import structure.definition.DepositoADT;
import structure.definition.HojaRutaADT;
import structure.definition.RedDepositosADT;

// Esta clase carga depósitos desde un archivo JSON hacia el ABB y el grafo.

/**
 * Parser minimalista para el formato depositos.json del TPO.
 * No usa librerías externas; trabaja carácter a carácter sobre el texto del archivo.
 */
public class CargadorDepositosTF {

    /**
     * Descripcion: Lee depositos.json, inserta cada depósito en la red (ABB) y sus
     * conexiones en la hoja de ruta (grafo). Imprime cuántos depósitos cargó.
     * Precondición: red y hojaRuta no nulos; el archivo debe existir y seguir el formato del TPO.
     */
    public static void cargar(String rutaArchivo, RedDepositosADT red, HojaRutaADT hojaRuta) {
        String contenido = leerArchivo(rutaArchivo);
        if (contenido == null) {
            System.out.println("No se pudo leer " + rutaArchivo + " — continuando sin datos iniciales.");
            return;
        }

        List<String> objetos = extraerObjetos(contenido);
        int cargados = 0;

        for (String obj : objetos) {
            try {
                int id = parseInt(obj, "id");
                String nombre = parseString(obj, "nombre");
                boolean auditado = parseBoolean(obj, "auditado");
                LocalDateTime fecha = parseFecha(obj, "fechaUltimaAuditoria");

                DepositoADT deposito = new DepositoTF(id, nombre, auditado, fecha);
                red.insertar(deposito);
                hojaRuta.agregarDeposito(id);
                cargados++;
            } catch (RuntimeException e) {
                System.out.println("Error al parsear depósito: " + e.getMessage());
            }
        }

        // Segunda pasada: conexiones (todos los vértices ya están registrados)
        for (String obj : objetos) {
            try {
                int idOrigen = parseInt(obj, "id");
                List<Integer> conexiones = parseArrayInts(obj, "conexiones");
                for (int idDestino : conexiones) {
                    try {
                        hojaRuta.agregarConexion(idOrigen, idDestino);
                    } catch (RuntimeException ignored) {
                        // destino no registrado en este archivo; se ignora
                    }
                }
            } catch (RuntimeException e) {
                System.out.println("Error al cargar conexiones: " + e.getMessage());
            }
        }

        System.out.println("Depósitos cargados desde JSON: " + cargados);
    }

    private static String leerArchivo(String ruta) {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(ruta))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                sb.append(linea);
            }
        } catch (IOException e) {
            return null;
        }
        return sb.toString();
    }

    /** Extrae cada bloque {...} de profundidad 2 (objetos dentro del array de depósitos). */
    private static List<String> extraerObjetos(String json) {
        List<String> objetos = new ArrayList<>();
        int profundidad = 0;
        int inicio = -1;
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '{') {
                profundidad++;
                if (profundidad == 2) {
                    inicio = i;
                }
            } else if (c == '}') {
                if (profundidad == 2 && inicio != -1) {
                    objetos.add(json.substring(inicio, i + 1));
                    inicio = -1;
                }
                profundidad--;
            }
        }
        return objetos;
    }

    private static int parseInt(String obj, String clave) {
        String patron = "\"" + clave + "\"";
        int idx = obj.indexOf(patron);
        if (idx == -1) throw new IllegalArgumentException("Clave no encontrada: " + clave);
        int dos = obj.indexOf(':', idx) + 1;
        int fin = dos;
        while (fin < obj.length() && (Character.isDigit(obj.charAt(fin)) || obj.charAt(fin) == '-' || obj.charAt(fin) == ' ')) {
            fin++;
        }
        return Integer.parseInt(obj.substring(dos, fin).trim());
    }

    private static String parseString(String obj, String clave) {
        String patron = "\"" + clave + "\"";
        int idx = obj.indexOf(patron);
        if (idx == -1) throw new IllegalArgumentException("Clave no encontrada: " + clave);
        int abre = obj.indexOf('"', obj.indexOf(':', idx) + 1) + 1;
        int cierra = obj.indexOf('"', abre);
        return obj.substring(abre, cierra);
    }

    private static boolean parseBoolean(String obj, String clave) {
        String patron = "\"" + clave + "\"";
        int idx = obj.indexOf(patron);
        if (idx == -1) throw new IllegalArgumentException("Clave no encontrada: " + clave);
        int dos = obj.indexOf(':', idx) + 1;
        String resto = obj.substring(dos).trim();
        return resto.startsWith("true");
    }

    private static LocalDateTime parseFecha(String obj, String clave) {
        String patron = "\"" + clave + "\"";
        int idx = obj.indexOf(patron);
        if (idx == -1) return null;
        try {
            String valor = parseString(obj.substring(idx), clave);
            return LocalDateTime.parse(valor);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private static List<Integer> parseArrayInts(String obj, String clave) {
        List<Integer> lista = new ArrayList<>();
        String patron = "\"" + clave + "\"";
        int idx = obj.indexOf(patron);
        if (idx == -1) return lista;
        int abre = obj.indexOf('[', idx);
        int cierra = obj.indexOf(']', abre);
        if (abre == -1 || cierra == -1) return lista;
        String[] partes = obj.substring(abre + 1, cierra).split(",");
        for (String parte : partes) {
            String s = parte.trim();
            if (!s.isEmpty()) {
                lista.add(Integer.parseInt(s));
            }
        }
        return lista;
    }
}
