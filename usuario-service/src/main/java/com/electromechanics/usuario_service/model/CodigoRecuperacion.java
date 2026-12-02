package com.electromechanics.usuario_service.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "codigos_recuperacion")
public class CodigoRecuperacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false)
    private UUID usuarioId;

    @Column(name = "codigo_hash", nullable = false)
    private String codigoHash;

    @Column(nullable = false)
    private LocalDateTime expiracion;

    public CodigoRecuperacion() {
    }

    public CodigoRecuperacion(UUID usuarioId, String codigoHash, LocalDateTime expiracion) {
        this.usuarioId = usuarioId;
        this.codigoHash = codigoHash;
        this.expiracion = expiracion;
    }

    public UUID getUsuarioId() { return usuarioId; }
    public String getCodigoHash() { return codigoHash; }
    public LocalDateTime getExpiracion() { return expiracion; }
}