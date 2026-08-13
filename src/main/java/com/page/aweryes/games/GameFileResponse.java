package com.page.aweryes.games.dto;

import com.page.aweryes.games.GameFile;
import com.page.aweryes.games.GamePlatform;

public record GameFileResponse(
        Long id,
        GamePlatform platform,
        String originalFilename,
        long sizeBytes,
        String downloadUrl
) {
    public static GameFileResponse from(GameFile file) {
        String downloadUrl = "/proyect/" + file.getGame().getSlug() + "/files/" + file.getId();
        return new GameFileResponse(
                file.getId(),
                file.getPlatform(),
                file.getOriginalFilename(),
                file.getSizeBytes(),
                downloadUrl
        );
    }
}
