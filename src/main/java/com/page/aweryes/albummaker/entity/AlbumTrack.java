package com.page.aweryes.albummaker.entity;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "album_tracks")
public class AlbumTrack {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "album_id", nullable = false)
    private Album album;

    @Column(nullable = false)
    private int position; // 1..99, orden del drag & drop

    @Column(nullable = false, length = 1000)
    private String youtubeUrl;

    @Column(nullable = false)
    private String title; // título editado por el usuario (o el original si no lo tocó)

    // getters y setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public Album getAlbum() { return album; }
    public void setAlbum(Album album) { this.album = album; }

    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }

    public String getYoutubeUrl() { return youtubeUrl; }
    public void setYoutubeUrl(String youtubeUrl) { this.youtubeUrl = youtubeUrl; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
}