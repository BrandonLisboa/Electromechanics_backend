package com.electromechanics.usuario_service.service;

import com.electromechanics.usuario_service.model.CodigoRecuperacion;
import com.electromechanics.usuario_service.model.Usuario;
import com.electromechanics.usuario_service.repository.CodigoRecuperacionRepository;
import com.electromechanics.usuario_service.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
public class RecuperacionService {

    private static final Logger log = LoggerFactory.getLogger(RecuperacionService.class);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UsuarioRepository usuarioRepository;
    private final CodigoRecuperacionRepository codigoRepository;
    private final PasswordEncoder passwordEncoder;

    public RecuperacionService(UsuarioRepository usuarioRepository,
                               CodigoRecuperacionRepository codigoRepository,
                               PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.codigoRepository = codigoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void solicitarCodigo(String rut) {
        usuarioRepository.findByRut(rut.trim()).ifPresent(usuario -> {
            String codigo = String.format("%06d", RANDOM.nextInt(1_000_000));
            codigoRepository.deleteByUsuarioId(usuario.getId());
            codigoRepository.save(new CodigoRecuperacion(
                    usuario.getId(),
                    passwordEncoder.encode(codigo),
                    LocalDateTime.now().plusMinutes(15)));
            log.info("Código de recuperación para {}: {}", rut, codigo);
        });
    }

    @Transactional
    public void restablecer(String rut, String codigo, String nuevaPassword) {
        Usuario usuario = usuarioRepository.findByRut(rut.trim())
                .orElseThrow(() -> new IllegalArgumentException("Codigo invalido o vencido"));

        CodigoRecuperacion registro = codigoRepository
                .findFirstByUsuarioIdOrderByExpiracionDesc(usuario.getId())
                .orElseThrow(() -> new IllegalArgumentException("Codigo invalido o vencido"));

        boolean vencido = registro.getExpiracion().isBefore(LocalDateTime.now());
        boolean incorrecto = !passwordEncoder.matches(codigo, registro.getCodigoHash());
        if (vencido || incorrecto) {
            throw new IllegalArgumentException("Codigo invalido o vencido");
        }

        usuario.setPasswordHash(passwordEncoder.encode(nuevaPassword.trim()));
        usuarioRepository.save(usuario);
        codigoRepository.deleteByUsuarioId(usuario.getId());
    }
}