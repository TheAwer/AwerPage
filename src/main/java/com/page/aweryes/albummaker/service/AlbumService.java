package com.page.aweryes.albummaker.service;

import com.page.aweryes.albummaker.dto.AlbumRequest;
import com.page.aweryes.albummaker.dto.AlbumResult;
import com.page.aweryes.albummaker.dto.AlbumSummary;
import com.page.aweryes.albummaker.dto.PublishResult;
import com.page.aweryes.albummaker.entity.Album;
import com.page.aweryes.albummaker.entity.AlbumTrack;
import com.page.aweryes.albummaker.repository.AlbumRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AlbumService {

    private static final int MAX_TRACKS = 99;

    private final YoutubeDownloadService youtubeDownloadService;
    private final CoverImageService coverImageService;
    private final AudioTaggingService audioTaggingService;
    private final PackagingService packagingService;
    private final AlbumStore albumStore;
    private final PendingAlbumStore pendingAlbumStore;
    private final AlbumRepository albumRepository;
    private final ConcurrentHashMap<String, Object> regenerationLocks = new ConcurrentHashMap<>();

    public AlbumService(YoutubeDownloadService youtubeDownloadService,
                        CoverImageService coverImageService,
                        AudioTaggingService audioTaggingService,
                        PackagingService packagingService,
                        AlbumStore albumStore,
                        PendingAlbumStore pendingAlbumStore,
                        AlbumRepository albumRepository) {
        this.youtubeDownloadService = youtubeDownloadService;
        this.coverImageService = coverImageService;
        this.audioTaggingService = audioTaggingService;
        this.packagingService = packagingService;
        this.albumStore = albumStore;
        this.pendingAlbumStore = pendingAlbumStore;
        this.albumRepository = albumRepository;
    }

    /** Genera el zip. NO toca la base de datos. */
    public AlbumResult generate(AlbumRequest request) throws Exception {
        List<String> urls = request.getTrackUrls();
        List<String> editedTitles = request.getTrackTitles();

        if (urls.size() > MAX_TRACKS) {
            throw new IllegalArgumentException("Máximo " + MAX_TRACKS + " pistas por álbum");
        }
        if (editedTitles != null && editedTitles.size() != urls.size()) {
            throw new IllegalArgumentException("La cantidad de títulos no coincide con la cantidad de links");
        }

        Path workDir = Files.createTempDirectory("album-");
        try {
            byte[] cover = coverImageService.resolveCover(request.getCoverImage());

            List<Path> tracks = new ArrayList<>();
            List<PendingAlbum.PendingTrack> pendingTracks = new ArrayList<>();

            for (int i = 0; i < urls.size(); i++) {
                int order = i + 1;
                String trackTitle = resolveTrackTitle(editedTitles, i, "Pista " + order);

                Path downloaded = youtubeDownloadService.downloadSingleAsMp3(urls.get(i), order, workDir);

                // FIX: renombramos el archivo físico al título editado ANTES de tagear/zippear
                Path renamed = renameToTrackTitle(downloaded, order, trackTitle);

                audioTaggingService.applyMetadata(
                        renamed, cover, request.getTitle(), trackTitle, request.getDescription());

                tracks.add(renamed);
                pendingTracks.add(new PendingAlbum.PendingTrack(order, urls.get(i), trackTitle));
            }

            byte[] zipBytes = packagingService.createZip(tracks, cover, request.getTitle(), request.getDescription());

            String id = UUID.randomUUID().toString();
            String filename = sanitizeFilename(request.getTitle()) + ".zip";

            albumStore.save(id, zipBytes, filename);

            PendingAlbum pending = new PendingAlbum(
                    request.getTitle(), request.getDescription(),
                    blankToNull(request.getCreatorName()), cover, pendingTracks);
            pendingAlbumStore.save(id, pending);

            return new AlbumResult(id, request.getTitle(), tracks.size(), zipBytes.length);
        } finally {
            deleteRecursively(workDir);
        }
    }

    /** Acá SÍ se escribe en awerbase — solo cuando el usuario hace clic en Publicar. */
    @Transactional
    public PublishResult publish(String id) {
        PendingAlbum pending = pendingAlbumStore.get(id);
        if (pending == null) {
            throw new IllegalStateException("El álbum ya no está disponible para publicar (expiró o no existe)");
        }
        if (pending.isPublished()) {
            throw new IllegalStateException("Este álbum ya fue publicado antes");
        }

        Album album = new Album();
        album.setTitle(pending.getTitle());
        album.setDescription(pending.getDescription());
        album.setCreatorName(pending.getCreatorName());
        album.setCoverImage(pending.getCoverImage());

        for (PendingAlbum.PendingTrack pt : pending.getTracks()) {
            AlbumTrack track = new AlbumTrack();
            track.setPosition(pt.position());
            track.setYoutubeUrl(pt.url());
            track.setTitle(pt.title());
            album.addTrack(track);
        }

        album = albumRepository.save(album);
        pending.markPublished();

        return new PublishResult(album.getId().toString(), album.getTitle(), album.getCreatorName());
    }

    @Transactional(readOnly = true)
    public List<AlbumSummary> listAlbums() {
        return albumRepository.findAllWithTracksOrderByCreatedAtDesc().stream()
                .map(this::toSummary)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<byte[]> getCoverImage(UUID id) {
        return albumRepository.findById(id).map(Album::getCoverImage);
    }

    /**
     * READ / descarga: si el zip sigue en memoria lo sirve directo.
     * Si no, lo regenera desde las URLs y TÍTULOS guardados en Postgres,
     * manteniendo los nombres editados por el usuario.
     */
    @Transactional(readOnly = true)
    public AlbumStore.StoredAlbum getOrRegenerateZip(String id) throws Exception {
        var cached = albumStore.get(id);
        if (cached != null) {
            return cached;
        }

        UUID albumId;
        try {
            albumId = UUID.fromString(id);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Álbum no encontrado");
        }

        Object lock = regenerationLocks.computeIfAbsent(id, k -> new Object());
        synchronized (lock) {
            try {
                // Puede que otra petición ya lo haya regenerado mientras esperábamos el lock
                cached = albumStore.get(id);
                if (cached != null) {
                    return cached;
                }
                return regenerateZip(id, albumId);
            } finally {
                regenerationLocks.remove(id, lock);
            }
        }
    }

    private AlbumStore.StoredAlbum regenerateZip(String id, UUID albumId) throws Exception {
        Album album = albumRepository.findByIdWithTracks(albumId)
                .orElseThrow(() -> new IllegalArgumentException("Álbum no encontrado"));

        List<AlbumTrack> orderedTracks = album.getTracks().stream()
                .sorted(Comparator.comparingInt(AlbumTrack::getPosition))
                .toList();

        Path workDir = Files.createTempDirectory("album-redownload-");
        try {
            List<Path> mp3Files = new ArrayList<>();
            for (AlbumTrack track : orderedTracks) {
                Path downloaded = youtubeDownloadService.downloadSingleAsMp3(
                        track.getYoutubeUrl(), track.getPosition(), workDir);

                Path renamed = renameToTrackTitle(downloaded, track.getPosition(), track.getTitle());

                audioTaggingService.applyMetadata(
                        renamed, album.getCoverImage(), album.getTitle(), track.getTitle(), album.getDescription());

                mp3Files.add(renamed);
            }

            byte[] zipBytes = packagingService.createZip(
                    mp3Files, album.getCoverImage(), album.getTitle(), album.getDescription());
            String filename = sanitizeFilename(album.getTitle()) + ".zip";

            albumStore.save(id, zipBytes, filename);
            return albumStore.get(id);
        } finally {
            deleteRecursively(workDir);
        }
    }

    /** Renombra el mp3 recién descargado al título editado por el usuario, conservando el prefijo de orden. */
    private Path renameToTrackTitle(Path downloadedMp3, int order, String trackTitle) throws IOException {
        String prefix = String.format("%02d", order);
        String safeTitle = sanitizeFilename(trackTitle);
        if (safeTitle.isBlank()) {
            safeTitle = "Pista_" + prefix;
        }

        Path target = downloadedMp3.resolveSibling(prefix + " - " + safeTitle + ".mp3");

        if (target.equals(downloadedMp3)) {
            return downloadedMp3;
        }

        return Files.move(downloadedMp3, target, StandardCopyOption.REPLACE_EXISTING);
    }

    private AlbumSummary toSummary(Album album) {
        List<String> preview = album.getTracks().stream()
                .sorted(Comparator.comparingInt(AlbumTrack::getPosition))
                .limit(3)
                .map(AlbumTrack::getTitle)
                .toList();

        return new AlbumSummary(
                album.getId(),
                album.getTitle(),
                album.getDescription(),
                album.getCreatorName(),
                preview,
                album.getTracks().size()
        );
    }

    private String resolveTrackTitle(List<String> editedTitles, int index, String fallback) {
        if (editedTitles == null) return fallback;
        String value = editedTitles.get(index);
        return (value == null || value.isBlank()) ? fallback : value.trim();
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private String sanitizeFilename(String title) {
        return title.replaceAll("[^a-zA-Z0-9\\-_ ]", "").trim().replace(" ", "_");
    }

    private void deleteRecursively(Path dir) throws IOException {
        try (var stream = Files.walk(dir)) {
            stream.sorted(Comparator.reverseOrder()).forEach(p -> {
                try { Files.delete(p); } catch (IOException ignored) {}
            });
        }
    }
}