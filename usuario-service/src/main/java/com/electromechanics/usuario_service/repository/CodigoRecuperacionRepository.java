package com.electromechanics.usuario_service.repository;

import com.electromechanics.usuario_service.model.CodigoRecuperacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CodigoRecuperacionRepository extends JpaRepository<CodigoRecuperacion, Long> {

    Optional<CodigoRecuperacion> findFirstByUsuarioIdOrderByExpiracionDesc(UUID usuarioId);

    void deleteByUsuarioId(UUID usuarioId);
}