package structure.implementation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

import structure.definition.GrafoRutasADT;

// Esta clase implementa el TDA Grafo de rutas (TF).

/** Grafo con lista de adyacencia; distancia mínima con Dijkstra. */
public class GrafoRutasTF implements GrafoRutasADT {

    /** Arista hacia un depósito vecino con su distancia. */
    private static class Arista {
        final long destino;
        final double distanciaKm;

        Arista(long destino, double distanciaKm) {
            this.destino = destino;
            this.distanciaKm = distanciaKm;
        }
    }

    /** Par depósito-distancia para la cola de Dijkstra. */
    private static class NodoDistancia implements Comparable<NodoDistancia> {
        final long id;
        final double distancia;

        NodoDistancia(long id, double distancia) {
            this.id = id;
            this.distancia = distancia;
        }

        @Override
        public int compareTo(NodoDistancia otro) {
            return Double.compare(this.distancia, otro.distancia);
        }
    }

    private final Map<Long, List<Arista>> adyacencias;

    /** Descripcion: Grafo sin rutas. Precondición: No tiene. */
    public GrafoRutasTF() {
        this.adyacencias = new HashMap<>();
    }

    /**
     * Descripcion: Agrega una ruta entre dos depósitos con la distancia indicada.
     * Precondición: distanciaKm mayor a 0.
     */
    @Override
    public void agregarRuta(long origen, long destino, double distanciaKm) {
        if (distanciaKm <= 0) {
            throw new IllegalArgumentException("La distancia debe ser positiva.");
        }
        adyacencias.computeIfAbsent(origen, k -> new ArrayList<>()).add(new Arista(destino, distanciaKm));
        adyacencias.computeIfAbsent(destino, k -> new ArrayList<>()).add(new Arista(origen, distanciaKm));
    }

    /**
     * Descripcion: Distancia mínima en km entre dos depósitos; -1 si no hay camino.
     * Precondición: No tiene.
     */
    @Override
    public double distanciaMinima(long origen, long destino) {
        if (origen == destino) {
            return 0;
        }
        if (!adyacencias.containsKey(origen) || !adyacencias.containsKey(destino)) {
            return -1;
        }

        Map<Long, Double> mejorDistancia = new HashMap<>();
        PriorityQueue<NodoDistancia> heap = new PriorityQueue<>();

        mejorDistancia.put(origen, 0.0);
        heap.add(new NodoDistancia(origen, 0.0));

        while (!heap.isEmpty()) {
            NodoDistancia actual = heap.poll();
            if (actual.distancia > mejorDistancia.getOrDefault(actual.id, Double.POSITIVE_INFINITY)) {
                continue;
            }
            if (actual.id == destino) {
                return actual.distancia;
            }

            List<Arista> vecinos = adyacencias.get(actual.id);
            if (vecinos == null) {
                continue;
            }
            for (Arista arista : vecinos) {
                double nueva = actual.distancia + arista.distanciaKm;
                if (nueva < mejorDistancia.getOrDefault(arista.destino, Double.POSITIVE_INFINITY)) {
                    mejorDistancia.put(arista.destino, nueva);
                    heap.add(new NodoDistancia(arista.destino, nueva));
                }
            }
        }
        return -1;
    }
}
