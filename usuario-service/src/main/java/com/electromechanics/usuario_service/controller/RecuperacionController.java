package com.electromechanics.usuario_service.controller;

import com.electromechanics.usuario_service.service.RecuperacionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/usuarios")
public class RecuperacionController {

    private final RecuperacionService recuperacionService;

    public RecuperacionController(RecuperacionService recuperacionService) {
        this.recuperacionService = recuperacionService;
    }

    @PostMapping("/recuperar")
    public ResponseEntity<Map<String, String>> recuperar(@Valid @RequestBody SolicitarRecuperacionRequest request) {
        recuperacionService.solicitarCodigo(request.rut());
        return ResponseEntity.ok(Map.of("mensaje", "Si el RUT existe, se genero un codigo de recuperacion"));
    }

    @PostMapping("/restablecer")
    public ResponseEntity<Map<String, String>> restablecer(@Valid @RequestBody RestablecerPasswordRequest request) {
        recuperacionService.restablecer(request.rut(), request.codigo(), request.nuevaPassword());
        return ResponseEntity.ok(Map.of("mensaje", "Contraseña actualizada."));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> codigoInvalido(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", ex.getMessage()));
    }

    public record SolicitarRecuperacionRequest(@NotBlank String rut) {
    }

    public record RestablecerPasswordRequest(
            @NotBlank String rut,
            @NotBlank String codigo,
            @NotBlank @Size(min = 6) String nuevaPassword
    ) {
    }
}