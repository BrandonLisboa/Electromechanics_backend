package com.electromechanics.reporte_service.controller;

import com.electromechanics.reporte_service.service.ImagenReporteService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/reportes/imagenes")
public class ImagenReporteController {

    private final ImagenReporteService imagenService;

    public ImagenReporteController(ImagenReporteService imagenService) {
        this.imagenService = imagenService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, String>> subir(@RequestParam("imagen") MultipartFile imagen) {
        String nombre = imagenService.guardar(imagen);
        String url = "/api/v1/reportes/imagenes/" + nombre;
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("imagenUrl", url));
    }

    @GetMapping("/{nombre:.+}")
    public ResponseEntity<Resource> ver(@PathVariable String nombre) {
        return imagenService.cargar(nombre)
                .map(recurso -> ResponseEntity.ok()
                        .contentType(MediaTypeFactory.getMediaType(nombre)
                                .orElse(MediaType.APPLICATION_OCTET_STREAM))
                        .body(recurso))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}