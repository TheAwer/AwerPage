package com.page.aweryes.games;

import com.page.aweryes.games.GamePlatform;
import com.page.aweryes.games.GameType;
import com.page.aweryes.games.dto.GameFileResponse;
import com.page.aweryes.games.dto.GameResponse;
import com.page.aweryes.games.dto.GameSummary;
import com.page.aweryes.games.service.GameService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/games")
public class GameApiController {

    private final GameService gameService;

    public GameApiController(GameService gameService) {
        this.gameService = gameService;
    }

    @GetMapping
    public List<GameSummary> listGames() {
        return gameService.listGames();
    }

    @GetMapping("/{slug}")
    public GameResponse getGame(@PathVariable String slug) {
        return gameService.getBySlug(slug);
    }

    /**
     * Alta de un juego nuevo. type = APK | HTML5.
     * La portada es opcional en este paso.
     */
    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<GameResponse> createGame(
            @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam GameType type,
            @RequestParam(required = false) MultipartFile cover
    ) {
        GameResponse response = gameService.createGame(title, description, type, cover);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{gameId}")
    public ResponseEntity<Void> deleteGame(@PathVariable Long gameId) {
        gameService.deleteGame(gameId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Agrega o reemplaza la portada de un juego ya creado.
     */
    @PatchMapping(value = "/{gameId}/cover", consumes = "multipart/form-data")
    public GameResponse updateCover(
            @PathVariable Long gameId,
            @RequestParam("cover") MultipartFile cover
    ) {
        return gameService.updateCover(gameId, cover);
    }

    /**
     * Adjunta un archivo descargable (apk/exe/zip de build, etc.) a un juego tipo APK.
     * Se puede llamar varias veces para distintas plataformas.
     */
    @PostMapping(value = "/{gameId}/files", consumes = "multipart/form-data")
    public ResponseEntity<GameFileResponse> addFile(
            @PathVariable Long gameId,
            @RequestParam GamePlatform platform,
            @RequestParam("file") MultipartFile file
    ) {
        GameFileResponse response = gameService.addFile(gameId, platform, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Sube el build HTML5 como .zip (ej. export de Unity WebGL/Godot/Construct)
     * para un juego tipo HTML5. entryFile es opcional (default "index.html").
     */
    @PostMapping(value = "/{gameId}/html5-build", consumes = "multipart/form-data")
    public ResponseEntity<Void> uploadHtml5Build(
            @PathVariable Long gameId,
            @RequestParam("zip") MultipartFile zip,
            @RequestParam(required = false) String entryFile
    ) {
        gameService.uploadHtml5Build(gameId, zip, entryFile);
        return ResponseEntity.noContent().build();
    }
}