package com.page.aweryes.gallery;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path basePath;

    public FileStorageService(@Value("${storage.base-path}") String basePath) {
        this.basePath = Paths.get(basePath).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.basePath);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo crear el directorio de almacenamiento: " + this.basePath, e);
        }
    }

    /**
     * Guarda un archivo dentro de una subcarpeta (ej: "gallery", "apks", "games")
     * generando un nombre único para evitar colisiones y path traversal.
     */
    public StoredFile store(String subdirectory, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("El archivo está vacío");
        }
        Path targetDir = basePath.resolve(subdirectory).normalize();
        if (!targetDir.startsWith(basePath)) {
            throw new SecurityException("Subcarpeta inválida");
        }
        try {
            Files.createDirectories(targetDir);

            String originalName = StringUtils.cleanPath(
                    file.getOriginalFilename() != null ? file.getOriginalFilename() : "archivo");
            String extension = "";
            int dotIndex = originalName.lastIndexOf('.');
            if (dotIndex >= 0) {
                extension = originalName.substring(dotIndex);
            }
            String storedFilename = UUID.randomUUID() + extension;
            Path targetPath = targetDir.resolve(storedFilename).normalize();
            if (!targetPath.startsWith(targetDir)) {
                throw new SecurityException("Ruta de destino inválida");
            }

            file.transferTo(targetPath);
            return new StoredFile(storedFilename, originalName, file.getContentType(), file.getSize());
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo guardar el archivo", e);
        }
    }

    public void delete(String subdirectory, String storedFilename) {
        Path target = basePath.resolve(subdirectory).resolve(storedFilename).normalize();
        try {
            Files.deleteIfExists(target);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo borrar el archivo", e);
        }
    }
}