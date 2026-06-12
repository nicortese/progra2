package structure.definition;

import java.util.List;

// Esta interfaz representa el TDA Red de Depósitos (ABB manual).

/**
 * ABB de depósitos ordenado por ID.
 * Insertar/buscar: O(log n) promedio, O(n) peor caso.
 * Auditoría post-orden y reporte por nivel: O(n).
 */
public interface RedDepositosADT {

    /** Descripcion: Inserta un depósito en el ABB según su ID. Precondición: parámetro deposito no nulo. */
    void insertar(DepositoADT deposito);

    /** Descripcion: Busca un depósito por ID; nulo si no existe. Precondición: No tiene. */
    DepositoADT buscar(int id);

    /**
     * Descripcion: Recorre el árbol en post-orden y marca como visitados los depósitos
     * cuya fechaUltimaAuditoria es nula o anterior a los últimos 30 días. Precondición: No tiene.
     */
    void auditoria();

    /**
     * Descripcion: Devuelve la lista de depósitos que están en el nivel indicado (raíz = nivel 0).
     * Precondición: nivel mayor o igual a cero.
     */
    List<DepositoADT> depositosPorNivel(int nivel);

    /** Descripcion: Si el árbol no tiene depósitos. Precondición: No tiene. */
    boolean estaVacio();
}
