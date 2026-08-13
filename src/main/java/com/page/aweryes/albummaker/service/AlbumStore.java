package com.page.aweryes.albummaker.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class AlbumStore {

    public record StoredAlbum(byte[] data, String filename, Instant createdAt) {}

    private final Map<String, StoredAlbum> albums = new ConcurrentHashMap<>();

    public void save(String id, byte[] data, String filename) {
        albums.put(id, new StoredAlbum(data, filename, Instant.now()));
    }

    public StoredAlbum get(String id) {
        return albums.get(id);
    }

    public void remove(String id) {
        albums.remove(id);
    }

    @Scheduled(fixedRate = 10 * 60 * 1000)
    public void evictOld() {
        Instant cutoff = Instant.now().minusSeconds(30 * 60);
        albums.entrySet().removeIf(e -> e.getValue().createdAt().isBefore(cutoff));
    }
}