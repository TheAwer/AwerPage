package com.page.aweryes.gallery;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class GalleryService {

    private static final String SUBDIRECTORY = "gallery";

    private final PhotoRepository photoRepository;
    private final FileStorageService fileStorageService;

    public GalleryService(PhotoRepository photoRepository, FileStorageService fileStorageService) {
        this.photoRepository = photoRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional
    public PhotoResponse uploadPhoto(MultipartFile file, String usuario) {
        if (usuario == null || usuario.isBlank()) {
            throw new IllegalArgumentException("El campo 'usuario' es obligatorio");
        }
        StoredFile stored = fileStorageService.store(SUBDIRECTORY, file);
        Photo photo = new Photo(
                stored.storedFilename(),
                stored.originalFilename(),
                stored.contentType(),
                stored.sizeBytes(),
                usuario.trim()
        );
        return PhotoResponse.from(photoRepository.save(photo));
    }

    @Transactional(readOnly = true)
    public List<PhotoResponse> listPhotos() {
        return photoRepository.findAllByOrderByUploadedAtDesc()
                .stream()
                .map(PhotoResponse::from)
                .toList();
    }

    /**
     * Agrupa las fotos por usuario, preservando el orden de "más reciente
     * primero" tanto entre grupos como dentro de cada grupo.
     */
    @Transactional(readOnly = true)
    public List<GalleryGroup> listPhotosGrouped() {
        Map<String, List<PhotoResponse>> grouped = new LinkedHashMap<>();
        for (PhotoResponse photo : listPhotos()) {
            grouped.computeIfAbsent(photo.usuario(), k -> new ArrayList<>()).add(photo);
        }
        return grouped.entrySet().stream()
                .map(e -> new GalleryGroup(e.getKey(), e.getValue()))
                .toList();
    }
}