package com.page.aweryes.gallery.controller;


import com.page.aweryes.gallery.GalleryService;
import com.page.aweryes.gallery.PhotoResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/gallery")
public class GalleryApiController {

    private final GalleryService galleryService;

    public GalleryApiController(GalleryService galleryService) {
        this.galleryService = galleryService;
    }

    @GetMapping("/photos")
    public List<PhotoResponse> listPhotos() {
        return galleryService.listPhotos();
    }

    @PostMapping(value = "/photos", consumes = "multipart/form-data")
    public ResponseEntity<PhotoResponse> uploadPhoto(
            @RequestParam("file") MultipartFile file,
            @RequestParam("usuario") String usuario
    ) {
        PhotoResponse response = galleryService.uploadPhoto(file, usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}