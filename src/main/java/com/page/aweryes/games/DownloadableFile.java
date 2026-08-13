package com.page.aweryes.games.dto;

import java.nio.file.Path;

public record DownloadableFile(
        Path path,
        String originalFilename,
        String contentType
) {
}
