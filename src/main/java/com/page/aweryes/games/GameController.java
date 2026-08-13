package com.page.aweryes.games.controller;

import com.page.aweryes.albummaker.config.LowPolyColorResolver;
import com.page.aweryes.games.dto.DownloadableFile;
import com.page.aweryes.games.service.GameService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.nio.charset.StandardCharsets;
import java.net.URLEncoder;

@Controller
@RequestMapping("/proyect")
public class GameController {

    private final GameService gameService;
    private final LowPolyColorResolver lowPolyColorResolver;

    public GameController(GameService gameService, LowPolyColorResolver lowPolyColorResolver) {
        this.gameService = gameService;
        this.lowPolyColorResolver = lowPolyColorResolver;
    }

    @GetMapping
    public String listado(Model model) {
        model.addAttribute("lowpolyColors", lowPolyColorResolver.resolveSection("games"));
        model.addAttribute("games", gameService.listGames());
        return "games";
    }

    @GetMapping("/{slug}")
    public String detalle(@PathVariable String slug, Model model) {
        model.addAttribute("lowpolyColors", lowPolyColorResolver.resolveSection("games"));
        model.addAttribute("game", gameService.getBySlug(slug));
        return "game";
    }

    @GetMapping("/{slug}/files/{fileId}")
    public ResponseEntity<Resource> download(@PathVariable String slug, @PathVariable Long fileId) {
        DownloadableFile file = gameService.loadFileForDownload(fileId);
        Resource resource = new FileSystemResource(file.path());

        String encodedName = URLEncoder.encode(file.originalFilename(), StandardCharsets.UTF_8)
                .replace("+", "%20");

        MediaType mediaType = file.contentType() != null
                ? MediaType.parseMediaType(file.contentType())
                : MediaType.APPLICATION_OCTET_STREAM;

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + file.originalFilename() + "\"; filename*=UTF-8''" + encodedName)
                .body(resource);
    }
}
