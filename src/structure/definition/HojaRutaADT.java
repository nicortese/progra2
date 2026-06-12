package structure.definition;

import java.util.List;

// Esta interfaz representa el TDA Hoja de Ruta (Grafo no dirigido de depósitos).

/**
 * Grafo no dirigido con lista de adyacencia manual.
 * agregarDeposito/agregarConexion: O(n) por búsqueda del vértice.
 * distanciaMinima/caminoMinimo: O(V + E) BFS.
 */
public interface HojaRutaADT {

    /** Descripcion: Registra un depósito como vértice del grafo. Precondición: No tiene (duplicados ignorados). */
    void agregarDeposito(int id);

    /**
     * Descripcion: Agrega una arista bidireccional entre dos depósitos.
     * Precondición: ambos depósitos deben estar registrados.
     */
    void agregarConexion(int idOrigen, int idDestino);

    /**
     * Descripcion: Distancia mínima en saltos entre dos depósitos (BFS); -1 si no hay ruta.
     * Precondición: No tiene.
     */
    int distanciaMinima(int idOrigen, int idDestino);

    /** Descripcion: Si existe al menos una ruta entre los dos depósitos. Precondición: No tiene. */
    boolean existeRuta(int idOrigen, int idDestino);

    /**
     * Descripcion: Lista de IDs que forman el camino mínimo (BFS); vacía si no hay ruta.
     * Precondición: No tiene.
     */
    List<Integer> caminoMinimo(int idOrigen, int idDestino);
}
