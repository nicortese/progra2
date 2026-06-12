package structure;

import java.util.List;
import java.util.Scanner;

import structure.definition.CamionADT;
import structure.definition.CentroDistribucionADT;
import structure.definition.ContenidoPaqueteADT;
import structure.definition.DepositoADT;
import structure.definition.HojaRutaADT;
import structure.definition.PaqueteADT;
import structure.definition.RedDepositosADT;
import structure.implementation.AlimentosTF;
import structure.implementation.CamionTF;
import structure.implementation.CargadorDepositosTF;
import structure.implementation.CentroDistribucionTF;
import structure.implementation.DepositoTF;
import structure.implementation.ElectronicaTF;
import structure.implementation.FragilesTF;
import structure.implementation.HojaRutaTF;
import structure.implementation.PaqueteTF;
import structure.implementation.RedDepositosTF;

// Programa principal (menú de consola); no es TDA ni TF.

/**
 * Descripcion: Punto de entrada: menú para operar el centro de distribución, el camión,
 * la red de depósitos (ABB) y la hoja de ruta (grafo).
 * Precondición: No tiene (clase solo con métodos estáticos).
 */
public class Main {

    private static final String RUTA_JSON = "depositos.json";

    /**
     * Descripcion: Impide instanciar Main (solo uso de métodos estáticos).
     * Precondición: No tiene.
     */
    private Main() {
    }

    /**
     * Descripcion: Crea las estructuras, carga el JSON, muestra el menú en bucle hasta Salir.
     * Precondición: No tiene (argumentos no usados).
     */
    public static void main(String[] args) {
        try (Scanner in = new Scanner(System.in)) {
            CentroDistribucionADT<ContenidoPaqueteADT> centro = new CentroDistribucionTF<>();
            CamionADT<ContenidoPaqueteADT> camion = new CamionTF<>();
            PaqueteADT<ContenidoPaqueteADT> listoParaCamion = null;

            RedDepositosADT red = new RedDepositosTF();
            HojaRutaADT hojaRuta = new HojaRutaTF();
            CargadorDepositosTF.cargar(RUTA_JSON, red, hojaRuta);

            System.out.println("--- Logística: centro de distribución, camión y red de depósitos ---");

            boolean salir = false;
            while (!salir) {
                System.out.println();
                System.out.println("-- Iteración 1 --");
                System.out.println("1) Ingresar paquete al centro");
                System.out.println("2) Procesar siguiente del centro (prioridad + FIFO)");
                System.out.println("3) Cargar al camión el último paquete procesado");
                System.out.println("4) Descargar del camión (LIFO)");
                System.out.println("5) Deshacer última carga del camión");
                System.out.println("6) Ver estado (centro y camión)");
                System.out.println("-- Iteración 2 --");
                System.out.println("7) Gestionar red de depósitos (ABB)");
                System.out.println("8) Calcular ruta mínima entre dos depósitos");
                System.out.println("0) Salir");
                System.out.print("Opción: ");

                String linea = in.nextLine().trim();
                try {
                    int op = Integer.parseInt(linea);
                    switch (op) {
                        case 1 -> listoParaCamion = ingresarPaqueteCentro(in, centro, listoParaCamion);
                        case 2 -> listoParaCamion = procesarSiguiente(centro, listoParaCamion);
                        case 3 -> listoParaCamion = cargarCamion(camion, listoParaCamion);
                        case 4 -> descargarCamion(camion);
                        case 5 -> deshacerCamion(camion);
                        case 6 -> mostrarEstado(centro, camion, listoParaCamion);
                        case 7 -> gestionarDepositos(in, red);
                        case 8 -> calcularRuta(in, red, hojaRuta);
                        case 0 -> salir = true;
                        default -> System.out.println("Opción no válida.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Ingresá un número de opción.");
                }
            }
            System.out.println("Fin.");
        }
    }

    // -------------------------------------------------------------------------
    // Iteración 1
    // -------------------------------------------------------------------------

    /**
     * Descripcion: Lee datos por teclado, crea un PaqueteTF y lo ingresa al centro.
     * Precondición: Scanner abierto; centro no nulo.
     */
    private static PaqueteADT<ContenidoPaqueteADT> ingresarPaqueteCentro(
            Scanner in,
            CentroDistribucionADT<ContenidoPaqueteADT> centro,
            PaqueteADT<ContenidoPaqueteADT> listoParaCamion) {
        try {
            System.out.print("Peso (kg): ");
            double peso = Double.parseDouble(in.nextLine().trim());
            System.out.print("Destino: ");
            String destino = in.nextLine();
            System.out.print("¿Urgente? (s/n): ");
            boolean urgente = esSi(in.nextLine());

            ContenidoPaqueteADT contenido = leerContenidoSegunTipo(in);
            PaqueteTF<ContenidoPaqueteADT> p = new PaqueteTF<>(peso, destino, contenido, urgente);
            centro.ingresar(p);
            System.out.println("Ingresado al centro: " + p);
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return listoParaCamion;
    }

    /**
     * Descripcion: Pide tipo de contenido (1 electrónica, 2 alimentos, 3 frágiles) y los datos.
     * Precondición: Scanner abierto; entrada numérica válida donde corresponde.
     */
    private static ContenidoPaqueteADT leerContenidoSegunTipo(Scanner in) {
        System.out.println("Tipo de contenido del paquete:");
        System.out.println("  1) Electrónica");
        System.out.println("  2) Alimentos");
        System.out.println("  3) Frágiles");
        System.out.print("Elegir (1-3): ");
        int tipo = Integer.parseInt(in.nextLine().trim());
        switch (tipo) {
            case 1:
                System.out.print("Descripción: ");
                String descE = in.nextLine();
                System.out.print("Valor asegurado: ");
                double valor = Double.parseDouble(in.nextLine().trim());
                return new ElectronicaTF(descE, valor);
            case 2:
                System.out.print("Nombre del producto: ");
                String nombre = in.nextLine();
                System.out.print("¿Requiere frío? (s/n): ");
                boolean frio = esSi(in.nextLine());
                return new AlimentosTF(nombre, frio);
            case 3:
                System.out.print("Descripción: ");
                String descF = in.nextLine();
                System.out.print("Nivel de cuidado (entero): ");
                int nivel = Integer.parseInt(in.nextLine().trim());
                return new FragilesTF(descF, nivel);
            default:
                throw new IllegalArgumentException("Tipo inválido: elegí 1, 2 o 3.");
        }
    }

    /**
     * Descripcion: Retira el siguiente paquete del centro y lo deja listo para el camión.
     * Precondición: centro no nulo.
     */
    private static PaqueteADT<ContenidoPaqueteADT> procesarSiguiente(
            CentroDistribucionADT<ContenidoPaqueteADT> centro,
            PaqueteADT<ContenidoPaqueteADT> listoParaCamion) {
        if (listoParaCamion != null) {
            System.out.println("Ya hay un paquete procesado esperando. Cargalo al camión (3) o dejalo así.");
            return listoParaCamion;
        }
        PaqueteADT<ContenidoPaqueteADT> p = centro.retirarSiguienteParaProcesar();
        if (p == null) {
            System.out.println("No hay paquetes pendientes en el centro.");
            return null;
        }
        System.out.println("Procesado: " + p);
        return p;
    }

    /**
     * Descripcion: Carga en el camión el paquete que quedó listo tras procesar.
     * Precondición: camion no nulo.
     */
    private static PaqueteADT<ContenidoPaqueteADT> cargarCamion(
            CamionADT<ContenidoPaqueteADT> camion,
            PaqueteADT<ContenidoPaqueteADT> listoParaCamion) {
        if (listoParaCamion == null) {
            System.out.println("No hay paquete procesado listo. Usá la opción 2 primero.");
            return null;
        }
        camion.cargar(listoParaCamion);
        System.out.println("Cargado al camión: " + listoParaCamion);
        return null;
    }

    /**
     * Descripcion: Descarga un paquete del camión (LIFO).
     * Precondición: camion no nulo.
     */
    private static void descargarCamion(CamionADT<ContenidoPaqueteADT> camion) {
        PaqueteADT<ContenidoPaqueteADT> p = camion.descargar();
        if (p != null) {
            System.out.println("Descargado: " + p);
        } else {
            System.out.println("El camión está vacío.");
        }
    }

    /**
     * Descripcion: Quita la última carga del camión.
     * Precondición: camion no nulo.
     */
    private static void deshacerCamion(CamionADT<ContenidoPaqueteADT> camion) {
        PaqueteADT<ContenidoPaqueteADT> p = camion.deshacerUltimaCarga();
        if (p != null) {
            System.out.println("Se quitó la última carga: " + p);
        } else {
            System.out.println("No hay nada que deshacer en el camión.");
        }
    }

    /**
     * Descripcion: Muestra pendientes en centro, próximo sin sacar, estado del camión.
     * Precondición: centro y camion no nulos.
     */
    private static void mostrarEstado(
            CentroDistribucionADT<ContenidoPaqueteADT> centro,
            CamionADT<ContenidoPaqueteADT> camion,
            PaqueteADT<ContenidoPaqueteADT> listoParaCamion) {
        System.out.println("--- Estado ---");
        System.out.println("Pendientes en centro: " + centro.cantidadPendiente());
        PaqueteADT<ContenidoPaqueteADT> proxCentro = centro.verSiguienteParaProcesar();
        if (proxCentro != null) {
            System.out.println("Próximo en centro (sin sacar): " + proxCentro);
        } else {
            System.out.println("Próximo en centro: (ninguno)");
        }
        System.out.println("Paquetes en camión: " + camion.cantidadCargada());
        PaqueteADT<ContenidoPaqueteADT> tope = camion.verProximoADescargar();
        if (tope != null) {
            System.out.println("Tope del camión (sale primero): " + tope);
        } else {
            System.out.println("Camión vacío.");
        }
        if (listoParaCamion != null) {
            System.out.println("Listo para cargar al camión: " + listoParaCamion);
        } else {
            System.out.println("Listo para camión: (ninguno)");
        }
    }

    // -------------------------------------------------------------------------
    // Iteración 2
    // -------------------------------------------------------------------------

    /**
     * Descripcion: Submenú para gestionar la red de depósitos (ABB): agregar, buscar,
     * auditoría y reporte por nivel.
     * Precondición: red no nula.
     */
    private static void gestionarDepositos(Scanner in, RedDepositosADT red) {
        boolean volver = false;
        while (!volver) {
            System.out.println();
            System.out.println("-- Red de depósitos (ABB) --");
            System.out.println("a) Agregar depósito manualmente");
            System.out.println("b) Buscar depósito por ID");
            System.out.println("c) Ejecutar auditoría (post-orden, últimos 30 días)");
            System.out.println("d) Ver depósitos por nivel");
            System.out.println("v) Volver");
            System.out.print("Opción: ");
            String op = in.nextLine().trim().toLowerCase();
            switch (op) {
                case "a" -> agregarDeposito(in, red);
                case "b" -> buscarDeposito(in, red);
                case "c" -> red.auditoria();
                case "d" -> verDepositosPorNivel(in, red);
                case "v" -> volver = true;
                default -> System.out.println("Opción no válida.");
            }
        }
    }

    /**
     * Descripcion: Lee datos de un depósito por teclado y lo inserta en el ABB.
     * Precondición: red no nula.
     */
    private static void agregarDeposito(Scanner in, RedDepositosADT red) {
        try {
            System.out.print("ID numérico del depósito: ");
            int id = Integer.parseInt(in.nextLine().trim());
            System.out.print("Nombre: ");
            String nombre = in.nextLine();
            System.out.print("¿Auditado recientemente? (s/n): ");
            boolean auditado = esSi(in.nextLine());
            DepositoADT deposito = new DepositoTF(id, nombre, auditado, auditado ? java.time.LocalDateTime.now() : null);
            red.insertar(deposito);
            System.out.println("Depósito insertado en el ABB: " + deposito);
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Descripcion: Pide un ID y muestra el depósito si existe en el ABB.
     * Precondición: red no nula.
     */
    private static void buscarDeposito(Scanner in, RedDepositosADT red) {
        try {
            System.out.print("ID a buscar: ");
            int id = Integer.parseInt(in.nextLine().trim());
            DepositoADT d = red.buscar(id);
            if (d != null) {
                System.out.println("Encontrado: " + d);
            } else {
                System.out.println("No existe depósito con ID " + id + ".");
            }
        } catch (NumberFormatException e) {
            System.out.println("ID inválido.");
        }
    }

    /**
     * Descripcion: Pide un nivel y lista los depósitos que están en ese nivel del ABB.
     * Precondición: red no nula.
     */
    private static void verDepositosPorNivel(Scanner in, RedDepositosADT red) {
        try {
            System.out.print("Nivel (0 = raíz): ");
            int nivel = Integer.parseInt(in.nextLine().trim());
            List<DepositoADT> depositos = red.depositosPorNivel(nivel);
            if (depositos.isEmpty()) {
                System.out.println("No hay depósitos en el nivel " + nivel + ".");
            } else {
                System.out.println("Depósitos en nivel " + nivel + ":");
                for (DepositoADT d : depositos) {
                    System.out.println("  " + d);
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Nivel inválido.");
        }
    }

    /**
     * Descripcion: Pide dos IDs de depósito y calcula el camino mínimo (BFS) entre ellos.
     * Precondición: red y hojaRuta no nulos.
     */
    private static void calcularRuta(Scanner in, RedDepositosADT red, HojaRutaADT hojaRuta) {
        try {
            System.out.print("ID depósito origen: ");
            int origen = Integer.parseInt(in.nextLine().trim());
            System.out.print("ID depósito destino: ");
            int destino = Integer.parseInt(in.nextLine().trim());

            if (red.buscar(origen) == null) {
                System.out.println("No existe depósito con ID " + origen + ".");
                return;
            }
            if (red.buscar(destino) == null) {
                System.out.println("No existe depósito con ID " + destino + ".");
                return;
            }

            List<Integer> camino = hojaRuta.caminoMinimo(origen, destino);
            if (camino.isEmpty()) {
                System.out.println("No hay ruta entre " + origen + " y " + destino + ".");
            } else {
                int saltos = hojaRuta.distanciaMinima(origen, destino);
                System.out.println("Camino mínimo (" + saltos + " salto/s): " + camino);
            }
        } catch (NumberFormatException e) {
            System.out.println("ID inválido.");
        }
    }

    // -------------------------------------------------------------------------
    // Utilidades
    // -------------------------------------------------------------------------

    /**
     * Descripcion: Interpreta sí/no (s, si, sí, y, yes en minúsculas).
     * Precondición: No tiene (línea nula se trata como no).
     */
    private static boolean esSi(String linea) {
        if (linea == null) {
            return false;
        }
        String s = linea.trim().toLowerCase();
        return s.equals("s") || s.equals("si") || s.equals("sí") || s.equals("y") || s.equals("yes");
    }
}
