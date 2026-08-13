package com.page.aweryes.albummaker.controller;


import com.page.aweryes.albummaker.dto.VideoMetadata;
import com.page.aweryes.albummaker.service.YoutubeDownloadService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class LinkController {

    private final YoutubeDownloadService youtubeDownloadService;

    public LinkController(YoutubeDownloadService youtubeDownloadService) {
        this.youtubeDownloadService = youtubeDownloadService;
    }

    @PostMapping("/links/resolve")
    public String resolve(@RequestParam String url, Model model) {
        try {
            List<VideoMetadata> videos = youtubeDownloadService.resolveMetadata(url.trim());
            model.addAttribute("videos", videos);
            return "fragments/track-entries :: entries";
        } catch (Exception e) {
            model.addAttribute("error", "No se pudo leer ese link: " + e.getMessage());
            return "fragments/link-error :: linkError";
        }
    }
}