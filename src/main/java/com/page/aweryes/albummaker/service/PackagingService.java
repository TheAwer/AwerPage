package com.page.aweryes.albummaker.service;

import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
public class PackagingService {

    public byte[] createZip(List<Path> trackFiles, byte[] coverBytes, String title, String description) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        try (ZipOutputStream zos = new ZipOutputStream(baos)) {
            for (Path track : trackFiles) {
                zos.putNextEntry(new ZipEntry(track.getFileName().toString()));
                Files.copy(track, zos);
                zos.closeEntry();
            }

            if (coverBytes != null) {
                zos.putNextEntry(new ZipEntry("cover.png"));
                zos.write(coverBytes);
                zos.closeEntry();
            }

            String info = "Título: " + title + "\n" +
                    (description != null && !description.isBlank() ? "Descripción: " + description : "");
            zos.putNextEntry(new ZipEntry("info.txt"));
            zos.write(info.getBytes());
            zos.closeEntry();
        }

        return baos.toByteArray();
    }
}