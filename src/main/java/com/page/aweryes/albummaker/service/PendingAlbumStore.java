package com.page.aweryes.albummaker.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class PendingAlbumStore {

    private final Map<String, PendingAlbum> pending = new ConcurrentHashMap<>();

    public void save(String id, PendingAlbum album) {
        pending.put(id, album);
    }

    public PendingAlbum get(String id) {
        return pending.get(id);
    }

    @Scheduled(fixedRate = 10 * 60 * 1000)
    public void evictOld() {
        Instant cutoff = Instant.now().minusSeconds(30 * 60);
        pending.entrySet().removeIf(e -> e.getValue().getCreatedAt().isBefore(cutoff));
    }
}