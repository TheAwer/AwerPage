package com.page.aweryes.gallery.controller;

import com.page.aweryes.albummaker.config.LowPolyColorResolver;
import com.page.aweryes.gallery.GalleryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class GalleryController {

    private final GalleryService galleryService;
    private final LowPolyColorResolver lowPolyColorResolver;

    public GalleryController(GalleryService galleryService,
                             LowPolyColorResolver lowPolyColorResolver) {
        this.galleryService = galleryService;
        this.lowPolyColorResolver = lowPolyColorResolver;
    }

    @GetMapping("/gallery")
    public String galeria(Model model) {
        model.addAttribute("lowpolyColors", lowPolyColorResolver.resolveSection("gallery"));
        model.addAttribute("groups", galleryService.listPhotosGrouped());
        return "gallery";
    }
}