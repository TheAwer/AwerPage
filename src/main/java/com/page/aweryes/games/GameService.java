package com.page.aweryes.games.service;

import com.page.aweryes.games.*;
import com.page.aweryes.games.dto.DownloadableFile;
import com.page.aweryes.games.dto.GameFileResponse;
import com.page.aweryes.games.dto.GameResponse;
import com.page.aweryes.games.dto.GameSummary;
import com.page.aweryes.gallery.FileStorageService;
import com.page.aweryes.gallery.StoredFile;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Service
public class GameService {

    private static final String COVERS_DIR = "games-covers";
    private static final String FILES_DIR = "games-files";
    private static final String HTML5_DIR = "games-html5";
    private static final String DEFAULT_HTML5_ENTRY = "index.html";

    private final GameRepository gameRepository;
    private final GameFileRepository gameFileRepository;
    private final FileStorageService fileStorageService;
    private final Path basePath;

    public GameService(GameRepository gameRepository,
                       GameFileRepository gameFileRepository,
                       FileStorageService fileStorageService,
                       @Value("${storage.base-path}") String basePath) {
        this.gameRepository = gameRepository;
        this.gameFileRepository = gameFileRepository;
        this.fileStorageService = fileStorageService;
        this.basePath = Paths.get(basePath).toAbsolutePath().normalize();
    }

    @Transactional
    public GameResponse createGame(String title, String description, GameType type, MultipartFile cover) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("El título es obligatorio");
        }
        Game game = new Game(buildUniqueSlug(title), title.trim(), description, type);

        if (cover != null && !cover.isEmpty()) {
            StoredFile stored = fileStorageService.store(COVERS_DIR, cover);
            game.setCoverStoredFilename(stored.storedFilename());
            game.setCoverOriginalFilename(stored.originalFilename());
            game.setCoverContentType(stored.contentType());
        }

        return GameResponse.from(gameRepository.save(game));
    }

    @Transactional
    public GameResponse updateCover(Long gameId, MultipartFile cover) {
        Game game = requireGame(gameId);
        if (cover == null || cover.isEmpty()) {
            throw new IllegalArgumentException("El archivo de portada está vacío");
        }
        StoredFile stored = fileStorageService.store(COVERS_DIR, cover);
        game.setCoverStoredFilename(stored.storedFilename());
        game.setCoverOriginalFilename(stored.originalFilename());
        game.setCoverContentType(stored.contentType());
        return GameResponse.from(game);
    }

    @Transactional
    public GameFileResponse addFile(Long gameId, GamePlatform platform, MultipartFile file) {
        Game game = requireGame(gameId);
        if (game.getType() != GameType.APK) {
            throw new IllegalArgumentException("Solo se pueden adjuntar archivos descargables a juegos de tipo APK");
        }
        StoredFile stored = fileStorageService.store(FILES_DIR, file);
        GameFile gameFile = new GameFile(
                game, platform, stored.storedFilename(), stored.originalFilename(),
                stored.contentType(), stored.sizeBytes()
        );
        game.getFiles().add(gameFile);
        return GameFileResponse.from(gameFileRepository.save(gameFile));
    }

    /**
     * Recibe un .zip con el build HTML5 (ej. export de Unity/Godot/Construct)
     * y lo descomprime en storage/games-html5/{slug}/, protegiendo contra
     * path traversal ("zip slip").
     */
    @Transactional
    public void uploadHtml5Build(Long gameId, MultipartFile zip, String entryFile) {
        Game game = requireGame(gameId);
        if (game.getType() != GameType.HTML5) {
            throw new IllegalArgumentException("Este juego no es de tipo HTML5");
        }
        if (zip == null || zip.isEmpty()) {
            throw new IllegalArgumentException("El archivo .zip está vacío");
        }

        Path targetDir = basePath.resolve(HTML5_DIR).resolve(game.getSlug()).normalize();
        if (!targetDir.startsWith(basePath)) {
            throw new SecurityException("Ruta de destino inválida");
        }

        try {
            Files.createDirectories(targetDir);
            extractZip(zip, targetDir);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo procesar el build HTML5", e);
        }

        game.setHtml5EntryFile(
                entryFile != null && !entryFile.isBlank() ? entryFile.trim() : DEFAULT_HTML5_ENTRY
        );
    }

    private void extractZip(MultipartFile zip, Path targetDir) throws IOException {
        try (ZipInputStream zis = new ZipInputStream(zip.getInputStream())) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                Path entryPath = targetDir.resolve(entry.getName()).normalize();
                if (!entryPath.startsWith(targetDir)) {
                    throw new SecurityException("Entrada de zip inválida (posible path traversal): " + entry.getName());
                }
                if (entry.isDirectory()) {
                    Files.createDirectories(entryPath);
                } else {
                    if (entryPath.getParent() != null) {
                        Files.createDirectories(entryPath.getParent());
                    }
                    Files.copy(zis, entryPath, StandardCopyOption.REPLACE_EXISTING);
                }
                zis.closeEntry();
            }
        }
    }

    @Transactional(readOnly = true)
    public List<GameSummary> listGames() {
        return gameRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(GameSummary::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public GameResponse getBySlug(String slug) {
        Game game = gameRepository.findBySlug(slug)
                .orElseThrow(() -> new IllegalArgumentException("Juego no encontrado: " + slug));
        return GameResponse.from(game);
    }

    @Transactional(readOnly = true)
    public DownloadableFile loadFileForDownload(Long fileId) {
        GameFile file = gameFileRepository.findById(fileId)
                .orElseThrow(() -> new IllegalArgumentException("Archivo no encontrado: " + fileId));
        Path path = basePath.resolve(FILES_DIR).resolve(file.getStoredFilename()).normalize();
        if (!path.startsWith(basePath) || !Files.exists(path)) {
            throw new IllegalArgumentException("El archivo ya no está disponible");
        }
        return new DownloadableFile(path, file.getOriginalFilename(), file.getContentType());
    }

    @Transactional
    public void deleteGame(Long gameId) {
        Game game = requireGame(gameId);

        if (game.getCoverStoredFilename() != null) {
            fileStorageService.delete(COVERS_DIR, game.getCoverStoredFilename());
        }

        for (GameFile file : game.getFiles()) {
            fileStorageService.delete(FILES_DIR, file.getStoredFilename());
        }

        if (game.getType() == GameType.HTML5) {
            Path html5Dir = basePath.resolve(HTML5_DIR).resolve(game.getSlug()).normalize();
            if (html5Dir.startsWith(basePath)) {
                deleteRecursively(html5Dir);
            }
        }

        gameRepository.delete(game);
    }

    private void deleteRecursively(Path dir) {
        if (!Files.exists(dir)) {
            return;
        }
        try (var walk = Files.walk(dir)) {
            walk.sorted(java.util.Comparator.reverseOrder())
                    .forEach(p -> {
                        try {
                            Files.deleteIfExists(p);
                        } catch (IOException e) {
                            throw new UncheckedIOException("No se pudo borrar " + p, e);
                        }
                    });
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo limpiar el directorio " + dir, e);
        }
    }

    private Game requireGame(Long gameId) {
        return gameRepository.findById(gameId)
                .orElseThrow(() -> new IllegalArgumentException("Juego no encontrado: " + gameId));
    }

    private String buildUniqueSlug(String title) {
        String base = title.toLowerCase()
                .trim()
                .replaceAll("[áàä]", "a")
                .replaceAll("[éèë]", "e")
                .replaceAll("[íìï]", "i")
                .replaceAll("[óòö]", "o")
                .replaceAll("[úùü]", "u")
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-{2,}", "-");
        if (base.isBlank()) {
            base = "juego";
        }
        String slug = base;
        int suffix = 2;
        while (gameRepository.existsBySlug(slug)) {
            slug = base + "-" + suffix++;
        }
        return slug;
    }
}