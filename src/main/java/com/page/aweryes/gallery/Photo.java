package com.page.aweryes.gallery;


import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "gallery_photo")
public class Photo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 255)
    private String storedFilename;

    @Column(length = 255)
    private String originalFilename;

    @Column(length = 100)
    private String contentType;

    private long sizeBytes;

    @Column(nullable = false, length = 120)
    private String usuario;

    @Column(nullable = false)
    private Instant uploadedAt;

    protected Photo() {
        // JPA
    }

    public Photo(String storedFilename, String originalFilename, String contentType, long sizeBytes, String usuario) {
        this.storedFilename = storedFilename;
        this.originalFilename = originalFilename;
        this.contentType = contentType;
        this.sizeBytes = sizeBytes;
        this.usuario = usuario;
        this.uploadedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getStoredFilename() { return storedFilename; }
    public String getOriginalFilename() { return originalFilename; }
    public String getContentType() { return contentType; }
    public long getSizeBytes() { return sizeBytes; }
    public String getUsuario() { return usuario; }
    public Instant getUploadedAt() { return uploadedAt; }
}