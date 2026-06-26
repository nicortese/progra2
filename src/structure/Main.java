package structure;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Scanner;

import structure.definition.CamionADT;
import structure.definition.CentroDistribucionADT;
import structure.definition.ContenidoPaqueteADT;
import structure.definition.PaqueteADT;
import structure.definition.ArbolDepositosADT;
import structure.definition.GrafoRutasADT;
import structure.implementation.AlimentosTF;
import structure.implementation.ArbolDepositosTF;
import structure.implementation.CamionTF;
import structure.implementation.CentroDistribucionTF;
import structure.implementation.ElectronicaTF;
import structure.implementation.FragilesTF;
import structure.implementation.GrafoRutasTF;
import structure.implementation.PaqueteTF;
import structure.persistence.InventarioLoader;
import structure.persistence.InventarioLoader.ResultadoCarga;

// Programa principal (menú de consola); no es TDA ni TF.

/**
 * Descripcion: Punto de entrada: menú para operar el centro de distribución y el camión.
 * Precondición: No tiene (clase solo con métodos estáticos).
 */
public class Main {

    /**
     * Descripcion: Impide instanciar Main (solo uso de métodos estáticos).
     * Precondición: No tiene.
     */
    private Main() {
    }

    /**
     * Descripcion: Crea centro y camión, muestra el menú en bucle hasta Salir; cierra el Scanner al terminar.
     * Precondición: No tiene (argumentos no usados).
     */
    public static void main(String[] args) {
        try (Scanner in = new Scanner(System.in)) {
            CentroDistribucionADT<ContenidoPaqueteADT> centro = new CentroDistribucionTF<>();
            CamionADT<ContenidoPaqueteADT> camion = new CamionTF<>();
            ArbolDepositosADT arbolDepositos = new ArbolDepositosTF();
            GrafoRutasADT grafoRutas = new GrafoRutasTF();
            PaqueteADT<ContenidoPaqueteADT> listoParaCamion = null;

            System.out.println("--- Logística: centro de distribución y camión ---");
            cargarInventarioInicial(args, centro);
            cargarRedLogisticaEjemplo(arbolDepositos, grafoRutas);

            boolean salir = false;
            while (!salir) {
                System.out.println();
                System.out.println("1) Ingresar paquete al centro");
                System.out.println("2) Procesar siguiente del centro (prioridad + FIFO)");
                System.out.println("3) Cargar al camión el último paquete procesado");
                System.out.println("4) Descargar del camión (LIFO)");
                System.out.println("5) Deshacer última carga del camión");
                System.out.println("6) Ver estado");
                System.out.println("7) Auditar depósitos (post-orden)");
                System.out.println("8) Reporte de depósitos por nivel");
                System.out.println("9) Distancia mínima entre depósitos (km)");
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
                        case 7 -> auditarDepositos(arbolDepositos);
                        case 8 -> reportePorNivel(in, arbolDepositos);
                        case 9 -> distanciaMinimaDepositos(in, grafoRutas);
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

    /**
     * Descripcion: Carga un árbol y un grafo de ejemplo para probar las opciones 7 a 9 del menú.
     * Precondición: arbolDepositos y grafoRutas no nulos.
     */
    private static void cargarRedLogisticaEjemplo(ArbolDepositosADT arbolDepositos, GrafoRutasADT grafoRutas) {
        LocalDateTime ahora = LocalDateTime.now();

        arbolDepositos.agregar(500, ahora.minusDays(40));
        arbolDepositos.agregar(200, ahora.minusDays(5));
        arbolDepositos.agregar(800, ahora.minusDays(60));
        arbolDepositos.agregar(350, ahora.minusDays(35));
        arbolDepositos.agregar(650, ahora.minusDays(10));

        grafoRutas.agregarRuta(500, 200, 120.0);
        grafoRutas.agregarRuta(200, 350, 45.0);
        grafoRutas.agregarRuta(500, 800, 200.0);
        grafoRutas.agregarRuta(800, 650, 90.0);

        System.out.println("Red logística de ejemplo cargada (depósitos 200, 350, 500, 650, 800).");
    }

    /**
     * Descripcion: Carga paquetes desde inventario.json al iniciar; avisa si falta el archivo o hay errores parciales.
     * Precondición: centro no nulo; args puede indicar otra ruta como primer argumento.
     */
    private static void cargarInventarioInicial(String[] args, CentroDistribucionADT<ContenidoPaqueteADT> centro) {
        Path ruta = resolverRutaInventario(args);
        if (!Files.isRegularFile(ruta)) {
            System.out.println("No se encontró " + ruta + ". Podés cargar paquetes manualmente (opción 1).");
            return;
        }

        try {
            ResultadoCarga resultado = InventarioLoader.cargarDesdeArchivo(ruta, centro);
            System.out.println("Inventario cargado desde " + ruta + ": " + resultado.paquetesCargados() + " paquete(s).");
            if (!resultado.configuracion().descripcion().isBlank()) {
                System.out.println("Configuración: " + resultado.configuracion().descripcion());
            }
            for (String advertencia : resultado.advertencias()) {
                System.out.println("Advertencia inventario: " + advertencia);
            }
        } catch (IOException e) {
            System.out.println("Error al leer " + ruta + ": " + e.getMessage());
            System.out.println("Podés cargar paquetes manualmente (opción 1).");
        } catch (RuntimeException e) {
            System.out.println("Error al procesar " + ruta + ": " + e.getMessage());
            System.out.println("Podés cargar paquetes manualmente (opción 1).");
        }
    }

    /**
     * Descripcion: Usa el primer argumento como ruta o inventario.json en el directorio de trabajo.
     * Precondición: No tiene.
     */
    private static Path resolverRutaInventario(String[] args) {
        if (args != null && args.length > 0 && args[0] != null && !args[0].isBlank()) {
            return Path.of(args[0].trim());
        }
        return Path.of("inventario.json");
    }

    /**
     * Descripcion: Lee datos por teclado, crea un PaqueteTF y lo ingresa al centro.
     * Precondición: Scanner abierto; centro no nulo; devuelve el mismo listoParaCamion salvo que otra opción lo cambie.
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
     * Descripcion: Pide tipo de contenido (1 electrónica, 2 alimentos, 3 frágiles) y los datos; devuelve la instancia TF.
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
     * Descripcion: Retira el siguiente paquete del centro y lo deja listo para el camión; avisa si ya había uno listo.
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
     * Descripcion: Carga en el camión el paquete que quedó listo tras procesar; vacía la bandeja (devuelve nulo).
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
     * Descripcion: Descarga un paquete del camión (LIFO) y muestra el resultado.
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
     * Descripcion: Quita la última carga del camión (misma operación de pila que descargar en esta implementación).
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
     * Descripcion: Muestra pendientes en centro, próximo sin sacar, estado del camión y paquete listo para cargar.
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

    /**
     * Descripcion: Ejecuta la auditoría post-orden sobre el árbol de depósitos.
     * Precondición: arbolDepositos no nulo.
     */
    private static void auditarDepositos(ArbolDepositosADT arbolDepositos) {
        arbolDepositos.auditar();
        System.out.println("Auditoría completada.");
    }

    /**
     * Descripcion: Pide el nivel N e imprime los depósitos de ese nivel del árbol.
     * Precondición: Scanner abierto; arbolDepositos no nulo.
     */
    private static void reportePorNivel(Scanner in, ArbolDepositosADT arbolDepositos) {
        try {
            System.out.print("Nivel N: ");
            int nivel = Integer.parseInt(in.nextLine().trim());
            arbolDepositos.imprimirPorNivel(nivel);
        } catch (NumberFormatException e) {
            System.out.println("Ingresá un número entero para el nivel.");
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Descripcion: Pide dos IDs de depósito y muestra la distancia mínima en km.
     * Precondición: Scanner abierto; grafoRutas no nulo.
     */
    private static void distanciaMinimaDepositos(Scanner in, GrafoRutasADT grafoRutas) {
        try {
            System.out.print("ID depósito origen: ");
            long origen = Long.parseLong(in.nextLine().trim());
            System.out.print("ID depósito destino: ");
            long destino = Long.parseLong(in.nextLine().trim());
            double distancia = grafoRutas.distanciaMinima(origen, destino);
            if (distancia < 0) {
                System.out.println("No hay camino entre los depósitos indicados.");
            } else {
                System.out.println("Distancia mínima: " + distancia + " km");
            }
        } catch (NumberFormatException e) {
            System.out.println("Ingresá IDs numéricos válidos.");
        }
    }

    /**
     * Descripcion: Interpreta sí/no para preguntas (s, si, sí, y, yes en minúsculas).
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
