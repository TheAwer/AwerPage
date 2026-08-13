package com.page.aweryes.albummaker.controller;


import com.page.aweryes.albummaker.config.LowPolyColorResolver;
import com.page.aweryes.albummaker.dto.AlbumRequest;
import com.page.aweryes.albummaker.dto.AlbumResult;
import com.page.aweryes.albummaker.service.AlbumService;
import com.page.aweryes.albummaker.service.AlbumStore;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Controller
public class AlbumController {

    private final AlbumService albumService;
    private final AlbumStore albumStore;
    private final LowPolyColorResolver lowPolyColorResolver;
    private static final Logger log = LoggerFactory.getLogger(AlbumController.class);

    public AlbumController(AlbumService albumService,
                           AlbumStore albumStore,
                           LowPolyColorResolver lowPolyColorResolver) {
        this.albumService = albumService;
        this.albumStore = albumStore;
        this.lowPolyColorResolver = lowPolyColorResolver;
    }

    /** Entrada a la sección: ahora muestra el listado, no el formulario. */
    @GetMapping("/album")
    public String albumList(Model model) {
        model.addAttribute("lowpolyColors", lowPolyColorResolver.resolveSection("album"));
        model.addAttribute("albums", albumService.listAlbums());
        return "albums";
    }

    /** El formulario generador que antes vivía en /album. */
    @GetMapping("/album/new")
    public String albumForm(Model model) {
        model.addAttribute("lowpolyColors", lowPolyColorResolver.resolveSection("album"));
        return "album";
    }

    @PostMapping(value = "/albums", consumes = "multipart/form-data")
    public String generate(@Valid @ModelAttribute AlbumRequest request,
                           BindingResult bindingResult,
                           Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("error", "Revisa los campos: título y links de YouTube son obligatorios.");
            return "fragments/error :: error";
        }

        try {
            AlbumResult result = albumService.generate(request);
            model.addAttribute("album", result);
            return "fragments/result :: result";
        } catch (Exception e) {
            model.addAttribute("error", "No se pudo generar el álbum: " + e.getMessage());
            return "fragments/error :: error";
        }
    }

    @GetMapping("/albums/{id}/download")
    @ResponseBody
    public ResponseEntity<?> download(@PathVariable String id) {
        try {
            var stored = albumService.getOrRegenerateZip(id);
            ByteArrayResource resource = new ByteArrayResource(stored.data());

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            ContentDisposition.attachment().filename(stored.filename()).build().toString())
                    .contentLength(stored.data().length)
                    .body(resource);
        } catch (IllegalArgumentException e) {
            log.warn("Descarga no encontrada para id={}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            log.error("Error preparando la descarga del álbum id={}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("No se pudo preparar la descarga: " + e.getMessage());
        }
    }

    @PostMapping("/albums/{id}/publish")
    public String publish(@PathVariable String id, Model model) {
        try {
            var published = albumService.publish(id);
            model.addAttribute("published", published);
            return "fragments/publish-result :: publishResult";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "fragments/error :: error";
        }
    }

    @GetMapping("/albums/{id}/cover")
    @ResponseBody
    public ResponseEntity<byte[]> cover(@PathVariable UUID id) {
        return albumService.getCoverImage(id)
                .map(bytes -> ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(bytes))
                .orElse(ResponseEntity.notFound().build());
    }
}