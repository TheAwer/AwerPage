package com.page.aweryes.albummaker.service;


import java.time.Instant;
import java.util.List;
public class PendingAlbum {

    public record PendingTrack(int position, String url, String title) {}

    private final String title;
    private final String description;
    private final String creatorName;
    private final byte[] coverImage;
    private final List<PendingTrack> tracks;
    private final Instant createdAt;
    private volatile boolean published;

    public PendingAlbum(String title, String description, String creatorName,
                        byte[] coverImage, List<PendingTrack> tracks) {
        this.title = title;
        this.description = description;
        this.creatorName = creatorName;
        this.coverImage = coverImage;
        this.tracks = tracks;
        this.createdAt = Instant.now();
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getCreatorName() { return creatorName; }
    public byte[] getCoverImage() { return coverImage; }
    public List<PendingTrack> getTracks() { return tracks; }
    public Instant getCreatedAt() { return createdAt; }
    public boolean isPublished() { return published; }
    public void markPublished() { this.published = true; }
}