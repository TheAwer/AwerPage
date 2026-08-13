package com.page.aweryes.albummaker.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
public record AlbumResult(
        String id,
        String title,
        int trackCount,
        long sizeBytes
) {}