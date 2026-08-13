package com.page.aweryes.gallery;


import java.time.Instant;

public record PhotoResponse(Long id, String usuario, String imageUrl, Instant uploadedAt) {
    public static PhotoResponse from(Photo photo) {
        return new PhotoResponse(
                photo.getId(),
                photo.getUsuario(),
                "/gallery/images/" + photo.getStoredFilename(),
                photo.getUploadedAt()
        );
    }
}