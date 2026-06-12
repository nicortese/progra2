package structure.implementation;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import structure.definition.DepositoADT;
import structure.definition.RedDepositosADT;

// Esta clase implementa el TDA Red de Depósitos como ABB manual (TF).

/**
 * Árbol Binario de Búsqueda implementado desde cero.
 * Clave de ordenamiento: ID numérico del depósito.
 */
public class RedDepositosTF implements RedDepositosADT {

    /** Nodo interno del ABB. */
    private static class NodoABB {
        DepositoADT deposito;
        NodoABB izquierdo;
        NodoABB derecho;

        NodoABB(DepositoADT deposito) {
            this.deposito = deposito;
        }
    }

    private NodoABB raiz;

    /** Descripcion: ABB vacío. Precondición: No tiene. */
    public RedDepositosTF() {
        raiz = null;
    }

    /**
     * Descripcion: Inserta un depósito en el ABB según su ID.
     * Si el ID ya existe, no hace nada.
     * Complejidad: O(log n) promedio, O(n) peor caso.
     * Precondición: parámetro deposito no nulo.
     */
    @Override
    public void insertar(DepositoADT deposito) {
        if (deposito == null) {
            throw new NullPointerException("deposito");
        }
        raiz = insertarRec(raiz, deposito);
    }

    private NodoABB insertarRec(NodoABB nodo, DepositoADT deposito) {
        if (nodo == null) {
            return new NodoABB(deposito);
        }
        if (deposito.getId() < nodo.deposito.getId()) {
            nodo.izquierdo = insertarRec(nodo.izquierdo, deposito);
        } else if (deposito.getId() > nodo.deposito.getId()) {
            nodo.derecho = insertarRec(nodo.derecho, deposito);
        }
        return nodo;
    }

    /**
     * Descripcion: Busca un depósito por ID; nulo si no existe.
     * Complejidad: O(log n) promedio, O(n) peor caso.
     * Precondición: No tiene.
     */
    @Override
    public DepositoADT buscar(int id) {
        return buscarRec(raiz, id);
    }

    private DepositoADT buscarRec(NodoABB nodo, int id) {
        if (nodo == null) {
            return null;
        }
        if (id == nodo.deposito.getId()) {
            return nodo.deposito;
        }
        if (id < nodo.deposito.getId()) {
            return buscarRec(nodo.izquierdo, id);
        }
        return buscarRec(nodo.derecho, id);
    }

    /**
     * Descripcion: Recorre el árbol en post-orden y marca como visitados los depósitos
     * cuya fechaUltimaAuditoria es nula o anterior a los últimos 30 días.
     * Complejidad: O(n).
     * Precondición: No tiene.
     */
    @Override
    public void auditoria() {
        System.out.println("--- Auditoría (post-orden) ---");
        auditoriaRec(raiz);
        System.out.println("--- Fin auditoría ---");
    }

    private void auditoriaRec(NodoABB nodo) {
        if (nodo == null) {
            return;
        }
        auditoriaRec(nodo.izquierdo);
        auditoriaRec(nodo.derecho);

        LocalDateTime limite = LocalDateTime.now().minusDays(30);
        LocalDateTime ultima = nodo.deposito.getFechaUltimaAuditoria();
        if (ultima == null || ultima.isBefore(limite)) {
            nodo.deposito.setVisitado(true);
            System.out.println("  Marcado para auditar: " + nodo.deposito);
        }
    }

    /**
     * Descripcion: Devuelve los depósitos en el nivel indicado (raíz = nivel 0).
     * Complejidad: O(n).
     * Precondición: nivel mayor o igual a cero.
     */
    @Override
    public List<DepositoADT> depositosPorNivel(int nivel) {
        if (nivel < 0) {
            throw new IllegalArgumentException("El nivel no puede ser negativo");
        }
        List<DepositoADT> resultado = new ArrayList<>();
        depositosPorNivelRec(raiz, nivel, 0, resultado);
        return resultado;
    }

    private void depositosPorNivelRec(NodoABB nodo, int nivelBuscado, int nivelActual, List<DepositoADT> resultado) {
        if (nodo == null) {
            return;
        }
        if (nivelActual == nivelBuscado) {
            resultado.add(nodo.deposito);
            return;
        }
        depositosPorNivelRec(nodo.izquierdo, nivelBuscado, nivelActual + 1, resultado);
        depositosPorNivelRec(nodo.derecho, nivelBuscado, nivelActual + 1, resultado);
    }

    /** Descripcion: Si el ABB no tiene depósitos. Precondición: No tiene. */
    @Override
    public boolean estaVacio() {
        return raiz == null;
    }
}
