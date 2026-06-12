package structure.implementation;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import structure.definition.HojaRutaADT;

// Esta clase implementa el TDA Hoja de Ruta como grafo no dirigido (TF).

/**
 * Grafo no dirigido implementado con lista de adyacencia manual (nodos enlazados).
 * Los vértices son IDs de depósitos; las aristas representan rutas entre ellos.
 * Distancia mínima calculada con BFS (número de saltos).
 */
public class HojaRutaTF implements HojaRutaADT {

    /** Nodo de la lista de adyacencia (vecinos de un vértice). */
    private static class NodoAdyacencia {
        int idDestino;
        NodoAdyacencia siguiente;

        NodoAdyacencia(int idDestino) {
            this.idDestino = idDestino;
        }
    }

    /** Vértice del grafo (depósito) con su lista de vecinos. */
    private static class NodoVertice {
        int id;
        NodoAdyacencia adyacentes;
        NodoVertice siguiente;

        NodoVertice(int id) {
            this.id = id;
        }
    }

    private NodoVertice cabeza;
    private int cantidadVertices;

    /** Descripcion: Grafo vacío. Precondición: No tiene. */
    public HojaRutaTF() {
        cabeza = null;
        cantidadVertices = 0;
    }

    /**
     * Descripcion: Registra un depósito como vértice; ignora duplicados.
     * Complejidad: O(n).
     * Precondición: No tiene.
     */
    @Override
    public void agregarDeposito(int id) {
        if (buscarVertice(id) == null) {
            NodoVertice nuevo = new NodoVertice(id);
            nuevo.siguiente = cabeza;
            cabeza = nuevo;
            cantidadVertices++;
        }
    }

    /**
     * Descripcion: Agrega arista bidireccional entre dos depósitos; ignora aristas duplicadas.
     * Complejidad: O(n + grado del vértice).
     * Precondición: ambos depósitos deben estar registrados.
     */
    @Override
    public void agregarConexion(int idOrigen, int idDestino) {
        NodoVertice origen = buscarVertice(idOrigen);
        NodoVertice destino = buscarVertice(idDestino);
        if (origen == null) {
            throw new IllegalArgumentException("Deposito no registrado: " + idOrigen);
        }
        if (destino == null) {
            throw new IllegalArgumentException("Deposito no registrado: " + idDestino);
        }
        agregarAdyacencia(origen, idDestino);
        agregarAdyacencia(destino, idOrigen);
    }

    private NodoVertice buscarVertice(int id) {
        NodoVertice actual = cabeza;
        while (actual != null) {
            if (actual.id == id) {
                return actual;
            }
            actual = actual.siguiente;
        }
        return null;
    }

    private void agregarAdyacencia(NodoVertice vertice, int idDestino) {
        NodoAdyacencia actual = vertice.adyacentes;
        while (actual != null) {
            if (actual.idDestino == idDestino) {
                return;
            }
            actual = actual.siguiente;
        }
        NodoAdyacencia nuevo = new NodoAdyacencia(idDestino);
        nuevo.siguiente = vertice.adyacentes;
        vertice.adyacentes = nuevo;
    }

    /**
     * Descripcion: Distancia mínima en saltos entre dos depósitos (BFS); -1 si no hay ruta.
     * Complejidad: O(V + E).
     * Precondición: No tiene.
     */
    @Override
    public int distanciaMinima(int idOrigen, int idDestino) {
        List<Integer> camino = caminoMinimo(idOrigen, idDestino);
        if (camino.isEmpty()) {
            return -1;
        }
        return camino.size() - 1;
    }

    /** Descripcion: Si existe al menos una ruta entre los dos depósitos. Precondición: No tiene. */
    @Override
    public boolean existeRuta(int idOrigen, int idDestino) {
        return !caminoMinimo(idOrigen, idDestino).isEmpty();
    }

    /**
     * Descripcion: Camino mínimo por BFS entre dos depósitos; lista vacía si no hay ruta.
     * Complejidad: O(V + E).
     * Precondición: No tiene.
     */
    @Override
    public List<Integer> caminoMinimo(int idOrigen, int idDestino) {
        if (buscarVertice(idOrigen) == null || buscarVertice(idDestino) == null) {
            return new ArrayList<>();
        }
        if (idOrigen == idDestino) {
            List<Integer> camino = new ArrayList<>();
            camino.add(idOrigen);
            return camino;
        }

        /*
         * BFS con dos arreglos paralelos:
         *   visitadosId[i]  -> ID del nodo visitado en la posición i
         *   predecesorDe[i] -> ID del nodo desde el que se llegó a visitadosId[i]
         *                      (-1 para el nodo origen, que no tiene predecesor)
         */
        int[] visitadosId = new int[cantidadVertices];
        int[] predecesorDe = new int[cantidadVertices];
        int count = 0;

        visitadosId[count] = idOrigen;
        predecesorDe[count] = -1;
        count++;

        Deque<Integer> cola = new ArrayDeque<>();
        cola.add(idOrigen);

        boolean encontrado = false;

        externo:
        while (!cola.isEmpty()) {
            int actual = cola.poll();
            NodoVertice vertice = buscarVertice(actual);
            NodoAdyacencia ady = vertice.adyacentes;
            while (ady != null) {
                if (!estaVisitado(visitadosId, count, ady.idDestino)) {
                    visitadosId[count] = ady.idDestino;
                    predecesorDe[count] = actual;
                    count++;
                    cola.add(ady.idDestino);
                    if (ady.idDestino == idDestino) {
                        encontrado = true;
                        break externo;
                    }
                }
                ady = ady.siguiente;
            }
        }

        if (!encontrado) {
            return new ArrayList<>();
        }

        List<Integer> camino = new ArrayList<>();
        int actual = idDestino;
        while (actual != idOrigen) {
            camino.add(0, actual);
            int idx = indiceDe(visitadosId, count, actual);
            actual = predecesorDe[idx];
        }
        camino.add(0, idOrigen);
        return camino;
    }

    private boolean estaVisitado(int[] visitados, int count, int id) {
        for (int i = 0; i < count; i++) {
            if (visitados[i] == id) {
                return true;
            }
        }
        return false;
    }

    private int indiceDe(int[] arr, int count, int id) {
        for (int i = 0; i < count; i++) {
            if (arr[i] == id) {
                return i;
            }
        }
        return -1;
    }
}
