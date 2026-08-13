package com.page.aweryes.gallery;

public record StoredFile(String storedFilename, String originalFilename, String contentType, long sizeBytes) {}