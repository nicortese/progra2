package structure.implementation;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import structure.definition.ArbolDepositosADT;

// Esta clase implementa el TDA Árbol de depósitos (TF).

/** ABB implementado desde cero; nodos con visitado y fechaUltimaAuditoria. */
public class ArbolDepositosTF implements ArbolDepositosADT {

    private static final int DIAS_SIN_AUDITORIA = 30;

    /** Nodo del ABB de depósitos. */
    private static class Nodo {
        final long idDeposito;
        boolean visitado;
        LocalDateTime fechaUltimaAuditoria;
        Nodo izquierdo;
        Nodo derecho;

        Nodo(long idDeposito, LocalDateTime fechaUltimaAuditoria) {
            this.idDeposito = idDeposito;
            this.visitado = false;
            this.fechaUltimaAuditoria = fechaUltimaAuditoria;
        }
    }

    private Nodo raiz;

    /** Descripcion: Árbol vacío. Precondición: No tiene. */
    public ArbolDepositosTF() {
        this.raiz = null;
    }

    /**
     * Descripcion: Inserta un depósito en el ABB según su ID.
     * Precondición: idDeposito no duplicado; fechaUltimaAuditoria no nula.
     */
    @Override
    public void agregar(long idDeposito, LocalDateTime fechaUltimaAuditoria) {
        if (fechaUltimaAuditoria == null) {
            throw new NullPointerException("fechaUltimaAuditoria");
        }
        if (raiz == null) {
            raiz = new Nodo(idDeposito, fechaUltimaAuditoria);
            return;
        }
        insertarRec(raiz, idDeposito, fechaUltimaAuditoria);
    }

    /**
     * Descripcion: Inserta recursivamente respetando la propiedad del ABB.
     * Precondición: nodo no nulo; idDeposito no duplicado en el árbol.
     */
    private void insertarRec(Nodo nodo, long idDeposito, LocalDateTime fechaUltimaAuditoria) {
        if (idDeposito == nodo.idDeposito) {
            throw new IllegalArgumentException("ID de depósito duplicado: " + idDeposito);
        }
        if (idDeposito < nodo.idDeposito) {
            if (nodo.izquierdo == null) {
                nodo.izquierdo = new Nodo(idDeposito, fechaUltimaAuditoria);
            } else {
                insertarRec(nodo.izquierdo, idDeposito, fechaUltimaAuditoria);
            }
        } else {
            if (nodo.derecho == null) {
                nodo.derecho = new Nodo(idDeposito, fechaUltimaAuditoria);
            } else {
                insertarRec(nodo.derecho, idDeposito, fechaUltimaAuditoria);
            }
        }
    }

    /**
     * Descripcion: Recorre el árbol en post-orden y marca visitado=true solo en depósitos
     * no auditados en los últimos 30 días.
     * Precondición: No tiene.
     */
    @Override
    public void auditar() {
        auditarRec(raiz);
    }

    /**
     * Descripcion: Post-orden (izq, der, raíz) aplicando la regla de auditoría.
     * Precondición: No tiene.
     */
    private void auditarRec(Nodo nodo) {
        if (nodo == null) {
            return;
        }
        auditarRec(nodo.izquierdo);
        auditarRec(nodo.derecho);
        LocalDateTime limite = LocalDateTime.now().minusDays(DIAS_SIN_AUDITORIA);
        if (nodo.fechaUltimaAuditoria.isBefore(limite)) {
            nodo.visitado = true;
        }
    }

    /**
     * Descripcion: Imprime los IDs de depósitos ubicados en el nivel N (raíz = nivel 0).
     * Precondición: nivel mayor o igual a 0.
     */
    @Override
    public void imprimirPorNivel(int nivel) {
        if (nivel < 0) {
            throw new IllegalArgumentException("El nivel debe ser mayor o igual a 0.");
        }
        List<Long> ids = new ArrayList<>();
        recolectarPorNivel(raiz, 0, nivel, ids);
        if (ids.isEmpty()) {
            System.out.println("Nivel " + nivel + ": (ningún depósito)");
        } else {
            System.out.println("Nivel " + nivel + ": " + ids);
        }
    }

    /**
     * Descripcion: Acumula los IDs del nivel pedido durante el recorrido.
     * Precondición: ids no nulo.
     */
    private void recolectarPorNivel(Nodo nodo, int nivelActual, int nivelBuscado, List<Long> ids) {
        if (nodo == null) {
            return;
        }
        if (nivelActual == nivelBuscado) {
            ids.add(nodo.idDeposito);
            return;
        }
        recolectarPorNivel(nodo.izquierdo, nivelActual + 1, nivelBuscado, ids);
        recolectarPorNivel(nodo.derecho, nivelActual + 1, nivelBuscado, ids);
    }
}
