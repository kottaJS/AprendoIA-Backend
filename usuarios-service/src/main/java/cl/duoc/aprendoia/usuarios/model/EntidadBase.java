package cl.duoc.aprendoia.usuarios.model;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;

import java.time.LocalDateTime;

/**
 * Superclase base JPA para compartir trazabilidad y demostrar
 * herencia y polimorfismo en las entidades del dominio.
 */
@MappedSuperclass
public abstract class EntidadBase {

    @Column(name = "fecha_registro", updatable = false)
    private LocalDateTime fechaRegistro = LocalDateTime.now();

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public abstract String obtenerResumen();
}
