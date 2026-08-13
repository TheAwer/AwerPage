package com.page.aweryes.games.dto;

import com.page.aweryes.games.Game;
import com.page.aweryes.games.GameType;

import java.util.List;

public record GameResponse(
        Long id,
        String slug,
        String title,
        String description,
        GameType type,
        String coverUrl,
        String playUrl,
        List<GameFileResponse> files
) {
    public static GameResponse from(Game game) {
        String coverUrl = game.getCoverStoredFilename() != null
                ? "/games-assets/covers/" + game.getCoverStoredFilename()
                : null;

        String playUrl = null;
        if (game.getType() == GameType.HTML5 && game.getHtml5EntryFile() != null) {
            playUrl = "/play/" + game.getSlug() + "/" + game.getHtml5EntryFile();
        }

        List<GameFileResponse> files = game.getFiles().stream()
                .map(GameFileResponse::from)
                .toList();

        return new GameResponse(
                game.getId(),
                game.getSlug(),
                game.getTitle(),
                game.getDescription(),
                game.getType(),
                coverUrl,
                playUrl,
                files
        );
    }
}
