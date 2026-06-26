package structure.persistence;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import structure.definition.CentroDistribucionADT;
import structure.definition.ContenidoPaqueteADT;
import structure.definition.PaqueteADT;
import structure.implementation.AlimentosTF;
import structure.implementation.ElectronicaTF;
import structure.implementation.FragilesTF;
import structure.implementation.PaqueteTF;

/**
 * Descripcion: Lee inventario.json y carga paquetes en el centro de distribución.
 * Precondición: No tiene (clase solo con métodos estáticos).
 */
public final class InventarioLoader {

    /** Descripcion: Configuración leída del archivo. Precondición: No tiene. */
    public record ConfiguracionInventario(double pesoKgPrioritario, String descripcion) {
    }

    /** Descripcion: Resultado de una carga desde disco. Precondición: No tiene. */
    public record ResultadoCarga(ConfiguracionInventario configuracion, int paquetesCargados, List<String> advertencias) {
    }

    /**
     * Descripcion: Impide instanciar InventarioLoader.
     * Precondición: No tiene.
     */
    private InventarioLoader() {
    }

    /**
     * Descripcion: Parsea inventario.json e ingresa cada paquete válido al centro.
     * Precondición: ruta y centro no nulos; el archivo debe existir y ser JSON válido.
     */
    public static ResultadoCarga cargarDesdeArchivo(
            Path ruta,
            CentroDistribucionADT<ContenidoPaqueteADT> centro) throws IOException {
        if (ruta == null) {
            throw new NullPointerException("ruta");
        }
        if (centro == null) {
            throw new NullPointerException("centro");
        }

        String json = Files.readString(ruta, StandardCharsets.UTF_8);
        Map<String, Object> raiz = JsonParser.parseObject(json);
        List<String> advertencias = new ArrayList<>();

        ConfiguracionInventario configuracion = leerConfiguracion(raiz, advertencias);
        List<Object> listaPaquetes = obtenerListaPaquetes(raiz);

        int cargados = 0;
        for (int i = 0; i < listaPaquetes.size(); i++) {
            Object item = listaPaquetes.get(i);
            if (!(item instanceof Map<?, ?> mapaPaquete)) {
                advertencias.add("Paquete #" + (i + 1) + " ignorado: no es un objeto JSON.");
                continue;
            }
            try {
                PaqueteADT<ContenidoPaqueteADT> paquete = crearPaquete(mapaPaquete);
                centro.ingresar(paquete);
                cargados++;
            } catch (RuntimeException e) {
                advertencias.add("Paquete #" + (i + 1) + " ignorado: " + e.getMessage());
            }
        }

        return new ResultadoCarga(configuracion, cargados, List.copyOf(advertencias));
    }

    /**
     * Descripcion: Extrae la sección configuracion con valores por defecto si falta.
     * Precondición: raiz no nula.
     */
    private static ConfiguracionInventario leerConfiguracion(Map<String, Object> raiz, List<String> advertencias) {
        Object configObj = raiz.get("configuracion");
        if (!(configObj instanceof Map<?, ?> config)) {
            advertencias.add("No se encontró 'configuracion'; se usan valores por defecto.");
            return new ConfiguracionInventario(PaqueteTF.PESO_KG_PRIORITARIO, "");
        }

        double peso = leerDouble(config.get("pesoKgPrioritario"), PaqueteTF.PESO_KG_PRIORITARIO);
        String descripcion = leerString(config.get("descripcion"), "");
        return new ConfiguracionInventario(peso, descripcion);
    }

    /**
     * Descripcion: Obtiene el arreglo paquetes del JSON raíz.
     * Precondición: raiz no nula.
     */
    @SuppressWarnings("unchecked")
    private static List<Object> obtenerListaPaquetes(Map<String, Object> raiz) {
        Object paquetesObj = raiz.get("paquetes");
        if (!(paquetesObj instanceof List<?> lista)) {
            throw new IllegalArgumentException("El archivo debe contener un arreglo 'paquetes'.");
        }
        return (List<Object>) lista;
    }

    /**
     * Descripcion: Arma un PaqueteTF a partir de un objeto del JSON.
     * Precondición: mapaPaquete con peso, destino y contenido válidos.
     */
    @SuppressWarnings("unchecked")
    private static PaqueteADT<ContenidoPaqueteADT> crearPaquete(Map<?, ?> mapaPaquete) {
        double peso = leerDouble(mapaPaquete.get("peso"), -1);
        if (peso <= 0) {
            throw new IllegalArgumentException("peso inválido (debe ser mayor que 0).");
        }

        String destino = leerString(mapaPaquete.get("destino"), null);
        if (destino == null || destino.isBlank()) {
            throw new IllegalArgumentException("destino vacío o ausente.");
        }

        boolean urgente = leerBoolean(mapaPaquete.get("urgente"), false);

        Object contenidoObj = mapaPaquete.get("contenido");
        if (!(contenidoObj instanceof Map<?, ?> mapaContenido)) {
            throw new IllegalArgumentException("contenido ausente o inválido.");
        }

        ContenidoPaqueteADT contenido = crearContenido((Map<String, Object>) mapaContenido);
        return new PaqueteTF<>(peso, destino, contenido, urgente);
    }

    /**
     * Descripcion: Instancia el tipo de contenido según el campo tipo.
     * Precondición: mapaContenido con tipo reconocido y campos requeridos.
     */
    private static ContenidoPaqueteADT crearContenido(Map<String, Object> mapaContenido) {
        String tipo = leerString(mapaContenido.get("tipo"), null);
        if (tipo == null || tipo.isBlank()) {
            throw new IllegalArgumentException("contenido.tipo ausente.");
        }

        return switch (tipo.trim().toLowerCase(Locale.ROOT)) {
            case "electronica" -> new ElectronicaTF(
                    requerirString(mapaContenido.get("descripcion"), "descripcion"),
                    leerDouble(mapaContenido.get("valorAsegurado"), 0));
            case "alimentos" -> new AlimentosTF(
                    requerirString(mapaContenido.get("nombre"), "nombre"),
                    leerBoolean(mapaContenido.get("requiereFrio"), false));
            case "fragiles" -> new FragilesTF(
                    requerirString(mapaContenido.get("descripcion"), "descripcion"),
                    leerEntero(mapaContenido.get("nivelCuidado"), 0));
            default -> throw new IllegalArgumentException("contenido.tipo desconocido: " + tipo);
        };
    }

    /**
     * Descripcion: Lee un string obligatorio del mapa.
     * Precondición: valor no nulo ni vacío.
     */
    private static String requerirString(Object valor, String nombreCampo) {
        String s = leerString(valor, null);
        if (s == null || s.isBlank()) {
            throw new IllegalArgumentException("contenido." + nombreCampo + " ausente o vacío.");
        }
        return s;
    }

    /**
     * Descripcion: Convierte un valor JSON a String.
     * Precondición: No tiene.
     */
    private static String leerString(Object valor, String porDefecto) {
        if (valor == null) {
            return porDefecto;
        }
        if (valor instanceof String s) {
            return s;
        }
        return String.valueOf(valor);
    }

    /**
     * Descripcion: Convierte un valor JSON a double.
     * Precondición: No tiene.
     */
    private static double leerDouble(Object valor, double porDefecto) {
        if (valor == null) {
            return porDefecto;
        }
        if (valor instanceof Number n) {
            return n.doubleValue();
        }
        return Double.parseDouble(String.valueOf(valor));
    }

    /**
     * Descripcion: Convierte un valor JSON a int.
     * Precondición: No tiene.
     */
    private static int leerEntero(Object valor, int porDefecto) {
        if (valor == null) {
            return porDefecto;
        }
        if (valor instanceof Number n) {
            return n.intValue();
        }
        return Integer.parseInt(String.valueOf(valor));
    }

    /**
     * Descripcion: Convierte un valor JSON a boolean.
     * Precondición: No tiene.
     */
    private static boolean leerBoolean(Object valor, boolean porDefecto) {
        if (valor == null) {
            return porDefecto;
        }
        if (valor instanceof Boolean b) {
            return b;
        }
        return Boolean.parseBoolean(String.valueOf(valor));
    }

    /**
     * Descripcion: Parser JSON mínimo para el esquema de inventario (sin dependencias externas).
     * Precondición: No tiene.
     */
    private static final class JsonParser {

        private final String json;
        private int pos;

        /**
         * Descripcion: Parsea un objeto JSON desde texto.
         * Precondición: json no nulo y bien formado.
         */
        static Map<String, Object> parseObject(String json) {
            JsonParser parser = new JsonParser(json);
            Object value = parser.parseValue();
            parser.skipWhitespace();
            if (parser.pos < parser.json.length()) {
                throw new IllegalArgumentException("JSON con contenido extra al final.");
            }
            if (!(value instanceof Map<?, ?> map)) {
                throw new IllegalArgumentException("Se esperaba un objeto JSON en la raíz.");
            }
            @SuppressWarnings("unchecked")
            Map<String, Object> result = (Map<String, Object>) map;
            return result;
        }

        /**
         * Descripcion: Crea el parser posicionado al inicio.
         * Precondición: json no nulo.
         */
        private JsonParser(String json) {
            this.json = json;
            this.pos = 0;
        }

        /**
         * Descripcion: Salta espacios en blanco.
         * Precondición: No tiene.
         */
        private void skipWhitespace() {
            while (pos < json.length() && Character.isWhitespace(json.charAt(pos))) {
                pos++;
            }
        }

        /**
         * Descripcion: Mira el carácter actual sin avanzar.
         * Precondición: No tiene.
         */
        private char peek() {
            skipWhitespace();
            if (pos >= json.length()) {
                return '\0';
            }
            return json.charAt(pos);
        }

        /**
         * Descripcion: Lee el siguiente valor JSON.
         * Precondición: json bien formado en la posición actual.
         */
        private Object parseValue() {
            skipWhitespace();
            if (pos >= json.length()) {
                throw new IllegalArgumentException("JSON incompleto.");
            }

            char c = json.charAt(pos);
            return switch (c) {
                case '{' -> parseObjectInternal();
                case '[' -> parseArrayInternal();
                case '"' -> parseStringInternal();
                case 't', 'f' -> parseBooleanInternal();
                case 'n' -> parseNullInternal();
                default -> parseNumberInternal();
            };
        }

        /**
         * Descripcion: Parsea un objeto { clave: valor, ... }.
         * Precondición: posición sobre '{'.
         */
        private Map<String, Object> parseObjectInternal() {
            expect('{');
            Map<String, Object> map = new LinkedHashMap<>();
            skipWhitespace();
            if (peek() == '}') {
                pos++;
                return map;
            }

            while (true) {
                String key = parseStringInternal();
                expect(':');
                Object value = parseValue();
                map.put(key, value);
                skipWhitespace();
                char next = json.charAt(pos);
                if (next == '}') {
                    pos++;
                    return map;
                }
                if (next != ',') {
                    throw new IllegalArgumentException("Se esperaba ',' o '}' en objeto JSON.");
                }
                pos++;
            }
        }

        /**
         * Descripcion: Parsea un arreglo [ valor, ... ].
         * Precondición: posición sobre '['.
         */
        private List<Object> parseArrayInternal() {
            expect('[');
            List<Object> list = new ArrayList<>();
            skipWhitespace();
            if (peek() == ']') {
                pos++;
                return list;
            }

            while (true) {
                list.add(parseValue());
                skipWhitespace();
                char next = json.charAt(pos);
                if (next == ']') {
                    pos++;
                    return list;
                }
                if (next != ',') {
                    throw new IllegalArgumentException("Se esperaba ',' o ']' en arreglo JSON.");
                }
                pos++;
            }
        }

        /**
         * Descripcion: Parsea un string entre comillas dobles.
         * Precondición: posición sobre '"'.
         */
        private String parseStringInternal() {
            expect('"');
            StringBuilder sb = new StringBuilder();
            while (pos < json.length()) {
                char c = json.charAt(pos++);
                if (c == '"') {
                    return sb.toString();
                }
                if (c == '\\') {
                    if (pos >= json.length()) {
                        throw new IllegalArgumentException("Secuencia de escape incompleta.");
                    }
                    char esc = json.charAt(pos++);
                    sb.append(switch (esc) {
                        case '"', '\\', '/' -> esc;
                        case 'b' -> '\b';
                        case 'f' -> '\f';
                        case 'n' -> '\n';
                        case 'r' -> '\r';
                        case 't' -> '\t';
                        case 'u' -> parseUnicode();
                        default -> throw new IllegalArgumentException("Escape JSON inválido: \\" + esc);
                    });
                } else {
                    sb.append(c);
                }
            }
            throw new IllegalArgumentException("String JSON sin cerrar.");
        }

        /**
         * Descripcion: Lee un carácter unicode \\uXXXX.
         * Precondición: posición tras 'u' del escape.
         */
        private char parseUnicode() {
            if (pos + 4 > json.length()) {
                throw new IllegalArgumentException("Unicode \\uXXXX incompleto.");
            }
            int code = Integer.parseInt(json.substring(pos, pos + 4), 16);
            pos += 4;
            return (char) code;
        }

        /**
         * Descripcion: Parsea true o false.
         * Precondición: posición sobre 't' o 'f'.
         */
        private Boolean parseBooleanInternal() {
            if (json.startsWith("true", pos)) {
                pos += 4;
                return true;
            }
            if (json.startsWith("false", pos)) {
                pos += 5;
                return false;
            }
            throw new IllegalArgumentException("Boolean JSON inválido.");
        }

        /**
         * Descripcion: Parsea null.
         * Precondición: posición sobre 'n'.
         */
        private Object parseNullInternal() {
            if (json.startsWith("null", pos)) {
                pos += 4;
                return null;
            }
            throw new IllegalArgumentException("null JSON inválido.");
        }

        /**
         * Descripcion: Parsea un número JSON.
         * Precondición: posición sobre dígito o signo.
         */
        private Number parseNumberInternal() {
            int start = pos;
            if (json.charAt(pos) == '-') {
                pos++;
            }
            while (pos < json.length() && Character.isDigit(json.charAt(pos))) {
                pos++;
            }
            if (pos < json.length() && json.charAt(pos) == '.') {
                pos++;
                while (pos < json.length() && Character.isDigit(json.charAt(pos))) {
                    pos++;
                }
            }
            if (pos < json.length() && (json.charAt(pos) == 'e' || json.charAt(pos) == 'E')) {
                pos++;
                if (pos < json.length() && (json.charAt(pos) == '+' || json.charAt(pos) == '-')) {
                    pos++;
                }
                while (pos < json.length() && Character.isDigit(json.charAt(pos))) {
                    pos++;
                }
            }

            String number = json.substring(start, pos);
            if (number.contains(".") || number.contains("e") || number.contains("E")) {
                return Double.parseDouble(number);
            }
            long longValue = Long.parseLong(number);
            if (longValue >= Integer.MIN_VALUE && longValue <= Integer.MAX_VALUE) {
                return (int) longValue;
            }
            return longValue;
        }

        /**
         * Descripcion: Verifica que el carácter esperado esté en la posición actual.
         * Precondición: json bien formado.
         */
        private void expect(char expected) {
            skipWhitespace();
            if (pos >= json.length() || json.charAt(pos) != expected) {
                throw new IllegalArgumentException("Se esperaba '" + expected + "' en JSON.");
            }
            pos++;
        }
    }
}
