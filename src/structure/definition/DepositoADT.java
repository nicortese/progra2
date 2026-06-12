package structure.definition;

import java.time.LocalDateTime;

// Esta interfaz representa el TDA Depósito (nodo del ABB de la red regional).

/** Depósito regional con ID numérico, auditoría y estado de visita. */
public interface DepositoADT {

    /** Descripcion: ID numérico único del depósito (clave del ABB). Precondición: No tiene. */
    int getId();

    /** Descripcion: Nombre del depósito. Precondición: No tiene. */
    String getNombre();

    /** Descripcion: Si fue marcado como visitado en la última auditoría. Precondición: No tiene. */
    boolean isVisitado();

    /** Descripcion: Marca o desmarca el depósito como visitado. Precondición: No tiene. */
    void setVisitado(boolean visitado);

    /** Descripcion: Fecha y hora de la última auditoría; nulo si nunca fue auditado. Precondición: No tiene. */
    LocalDateTime getFechaUltimaAuditoria();

    /** Descripcion: Actualiza la fecha de auditoría. Precondición: No tiene. */
    void setFechaUltimaAuditoria(LocalDateTime fecha);
}
