package com.page.aweryes.albummaker.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public class AlbumRequest {

    @NotBlank(message = "El título es obligatorio")
    private String title;

    private String description; // opcional

    private String creatorName; // opcional — nombre de quien arma el álbum

    @NotEmpty(message = "Debes agregar al menos un video")
    @Size(max = 99, message = "El álbum no puede tener más de 99 pistas")
    private List<String> trackUrls; // orden final = orden de reproducción

    private List<String> trackTitles; // mismo orden que trackUrls, editable por el usuario

    private MultipartFile coverImage; // opcional, ya recortada en el navegador

    // getters y setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCreatorName() { return creatorName; }
    public void setCreatorName(String creatorName) { this.creatorName = creatorName; }

    public List<String> getTrackUrls() { return trackUrls; }
    public void setTrackUrls(List<String> trackUrls) { this.trackUrls = trackUrls; }

    public List<String> getTrackTitles() { return trackTitles; }
    public void setTrackTitles(List<String> trackTitles) { this.trackTitles = trackTitles; }

    public MultipartFile getCoverImage() { return coverImage; }
    public void setCoverImage(MultipartFile coverImage) { this.coverImage = coverImage; }
}