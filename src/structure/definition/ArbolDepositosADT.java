package structure.definition;

import java.time.LocalDateTime;

// Esta interfaz representa el TDA Árbol binario de búsqueda de depósitos.

/** ABB de depósitos ordenado por ID numérico. */
public interface ArbolDepositosADT {

    /**
     * Descripcion: Inserta un depósito en el ABB según su ID.
     * Precondición: idDeposito no duplicado; fechaUltimaAuditoria no nula.
     */
    void agregar(long idDeposito, LocalDateTime fechaUltimaAuditoria);

    /**
     * Descripcion: Recorre el árbol en post-orden y marca visitado=true solo en depósitos
     * no auditados en los últimos 30 días.
     * Precondición: No tiene.
     */
    void auditar();

    /**
     * Descripcion: Imprime los IDs de depósitos ubicados en el nivel N (raíz = nivel 0).
     * Precondición: nivel mayor o igual a 0.
     */
    void imprimirPorNivel(int nivel);
}
