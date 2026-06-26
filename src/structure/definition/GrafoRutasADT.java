package structure.definition;

// Esta interfaz representa el TDA Grafo de rutas entre depósitos.

/** Grafo de depósitos conectados por rutas con distancia en km. */
public interface GrafoRutasADT {

    /**
     * Descripcion: Agrega una ruta entre dos depósitos con la distancia indicada.
     * Precondición: distanciaKm mayor a 0.
     */
    void agregarRuta(long origen, long destino, double distanciaKm);

    /**
     * Descripcion: Distancia mínima en km entre dos depósitos; -1 si no hay camino.
     * Precondición: No tiene.
     */
    double distanciaMinima(long origen, long destino);
}
