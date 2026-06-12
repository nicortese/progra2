package structure.implementation;

import java.time.LocalDateTime;

import structure.definition.DepositoADT;

// Esta clase implementa el TDA Depósito (TF).

/** Depósito regional con ID, nombre, estado de visita y fecha de auditoría. */
public class DepositoTF implements DepositoADT {

    private final int id;
    private final String nombre;
    private boolean visitado;
    private LocalDateTime fechaUltimaAuditoria;

    /**
     * Descripcion: Crea un depósito con todos sus datos.
     * Precondición: nombre no nulo ni vacío.
     */
    public DepositoTF(int id, String nombre, boolean visitado, LocalDateTime fechaUltimaAuditoria) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede ser nulo ni vacío");
        }
        this.id = id;
        this.nombre = nombre;
        this.visitado = visitado;
        this.fechaUltimaAuditoria = fechaUltimaAuditoria;
    }

    /** Descripcion: ID numérico del depósito. Precondición: No tiene. */
    @Override
    public int getId() {
        return id;
    }

    /** Descripcion: Nombre del depósito. Precondición: No tiene. */
    @Override
    public String getNombre() {
        return nombre;
    }

    /** Descripcion: Estado de visita. Precondición: No tiene. */
    @Override
    public boolean isVisitado() {
        return visitado;
    }

    /** Descripcion: Actualiza el estado de visita. Precondición: No tiene. */
    @Override
    public void setVisitado(boolean visitado) {
        this.visitado = visitado;
    }

    /** Descripcion: Fecha de última auditoría. Precondición: No tiene. */
    @Override
    public LocalDateTime getFechaUltimaAuditoria() {
        return fechaUltimaAuditoria;
    }

    /** Descripcion: Actualiza la fecha de auditoría. Precondición: No tiene. */
    @Override
    public void setFechaUltimaAuditoria(LocalDateTime fecha) {
        this.fechaUltimaAuditoria = fecha;
    }

    /** Descripcion: Igualdad por ID. Precondición: No tiene. */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        DepositoTF that = (DepositoTF) o;
        return id == that.id;
    }

    /** Descripcion: Hash por ID. Precondición: No tiene. */
    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    /** Descripcion: Representación texto del depósito. Precondición: No tiene. */
    @Override
    public String toString() {
        return "Deposito{id=" + id + ", nombre='" + nombre + "', visitado=" + visitado
                + ", ultimaAuditoria=" + (fechaUltimaAuditoria != null ? fechaUltimaAuditoria : "nunca") + "}";
    }
}
