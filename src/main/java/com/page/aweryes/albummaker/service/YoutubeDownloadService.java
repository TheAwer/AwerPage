package com.page.aweryes.albummaker.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.page.aweryes.albummaker.dto.VideoMetadata;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class YoutubeDownloadService {

    private static final int MAX_TRACKS = 99;
    private static final int METADATA_TIMEOUT_SECONDS = 30;
    private static final int DOWNLOAD_TIMEOUT_SECONDS = 180; // 3 min por video, ajusta si hace falta

    @Value("${app.ytdlp.path}")
    private String ytdlpPath;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<VideoMetadata> resolveMetadata(String url) throws IOException, InterruptedException {
        ProcessBuilder pb = new ProcessBuilder(
                ytdlpPath,
                "--flat-playlist",
                "--dump-single-json",
                "--no-warnings",
                url
        );
        pb.redirectErrorStream(false);
        Process process = pb.start();

        byte[] output = process.getInputStream().readAllBytes();
        process.getErrorStream().readAllBytes();

        boolean finished = process.waitFor(METADATA_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        if (!finished) {
            process.destroyForcibly();
            throw new IOException("yt-dlp tardó demasiado leyendo información de: " + url);
        }
        if (process.exitValue() != 0) {
            throw new IOException("No se pudo leer información de: " + url);
        }

        JsonNode root = objectMapper.readTree(output);
        List<VideoMetadata> results = new ArrayList<>();

        JsonNode entries = root.get("entries");
        if (entries != null && entries.isArray()) {
            for (JsonNode entry : entries) {
                if (results.size() >= MAX_TRACKS) break;
                results.add(toMetadata(entry));
            }
        } else {
            results.add(toMetadata(root));
        }

        return results;
    }

    private VideoMetadata toMetadata(JsonNode node) {
        String id = node.path("id").asText();
        String title = node.path("title").asText(id);
        String videoUrl = "https://www.youtube.com/watch?v=" + id;
        String thumbnail = "https://i.ytimg.com/vi/" + id + "/mqdefault.jpg";
        return new VideoMetadata(id, title, videoUrl, thumbnail);
    }

    public Path downloadSingleAsMp3(String url, int order, Path workDir) throws IOException, InterruptedException {
        String prefix = String.format("%02d", order);
        String outputTemplate = workDir.resolve(prefix + " - %(title)s.%(ext)s").toString();

        ProcessBuilder pb = new ProcessBuilder(
                ytdlpPath,
                "-x", "--audio-format", "mp3",
                "--no-playlist",
                "-o", outputTemplate,
                url
        );
        pb.redirectErrorStream(true);
        Process process = pb.start();
        process.getInputStream().readAllBytes();

        boolean finished = process.waitFor(DOWNLOAD_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        if (!finished) {
            process.destroyForcibly();
            throw new IOException("yt-dlp tardó demasiado descargando " + url + " (más de "
                    + DOWNLOAD_TIMEOUT_SECONDS + "s). Puede que YouTube esté limitando las peticiones.");
        }
        if (process.exitValue() != 0) {
            throw new IOException("yt-dlp falló para " + url +". Prueba en otro momento...");
        }

        try (var stream = Files.list(workDir)) {
            return stream
                    .filter(p -> p.getFileName().toString().startsWith(prefix + " - ")
                            && p.getFileName().toString().endsWith(".mp3"))
                    .findFirst()
                    .orElseThrow(() -> new IOException("No se encontró el mp3 generado para " + url));
        }
    }
}