package com.page.aweryes.games.dto;

import com.page.aweryes.games.Game;
import com.page.aweryes.games.GameType;

public record GameSummary(
        Long id,
        String slug,
        String title,
        String description,
        GameType type,
        String coverUrl
) {
    public static GameSummary from(Game game) {
        String coverUrl = game.getCoverStoredFilename() != null
                ? "/games-assets/covers/" + game.getCoverStoredFilename()
                : null;
        return new GameSummary(
                game.getId(),
                game.getSlug(),
                game.getTitle(),
                game.getDescription(),
                game.getType(),
                coverUrl
        );
    }
}
