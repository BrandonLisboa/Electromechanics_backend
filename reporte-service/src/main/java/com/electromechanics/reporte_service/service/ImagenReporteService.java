package com.electromechanics.reporte_service.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class ImagenReporteService {

    private static final Pattern NOMBRE_VALIDO =
            Pattern.compile("[a-f0-9\\-]{36}\\.(jpg|png)");

    private final Path carpeta;

    public ImagenReporteService(@Value("${reportes.imagenes.dir}") String dir) {
        this.carpeta = Paths.get(dir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.carpeta);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo crear la carpeta de imágenes", e);
        }
    }

    public String guardar(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException("La imagen es obligatoria");
        }
        String tipo = archivo.getContentType();
        if (tipo == null || !tipo.startsWith("image/")) {
            throw new IllegalArgumentException("El archivo debe ser una imagen");
        }

        String extension = tipo.equals("image/png") ? "png" : "jpg";
        String nombre = UUID.randomUUID() + "." + extension;

        try (InputStream entrada = archivo.getInputStream()) {
            Files.copy(entrada, carpeta.resolve(nombre));
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo guardar la imagen", e);
        }
        return nombre;
    }

    public Optional<Resource> cargar(String nombre) {
        if (!NOMBRE_VALIDO.matcher(nombre).matches()) {
            return Optional.empty();
        }
        Path ruta = carpeta.resolve(nombre).normalize();
        if (!ruta.startsWith(carpeta) || !Files.exists(ruta)) {
            return Optional.empty();
        }
        return Optional.of(new FileSystemResource(ruta));
    }
}