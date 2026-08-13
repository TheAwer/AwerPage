package com.page.aweryes.albummaker.service;


import org.jaudiotagger.audio.AudioFile;
import org.jaudiotagger.audio.AudioFileIO;
import org.jaudiotagger.tag.FieldKey;
import org.jaudiotagger.tag.Tag;
import org.jaudiotagger.tag.images.Artwork;
import org.jaudiotagger.tag.images.ArtworkFactory;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Path;

@Service
public class AudioTaggingService {

    public void applyMetadata(Path mp3File, byte[] coverBytes, String albumTitle,
                              String trackTitle, String description) throws Exception {
        AudioFile audioFile = AudioFileIO.read(mp3File.toFile());
        Tag tag = audioFile.getTagOrCreateAndSetDefault();

        tag.deleteArtworkField();
        Artwork artwork = ArtworkFactory.createArtworkFromFile(writeTempCover(coverBytes));
        tag.setField(artwork);

        tag.setField(FieldKey.ALBUM, albumTitle);
        tag.setField(FieldKey.TITLE, trackTitle);
        if (description != null && !description.isBlank()) {
            tag.setField(FieldKey.COMMENT, description);
        }

        audioFile.commit();
    }

    private File writeTempCover(byte[] coverBytes) throws Exception {
        File temp = File.createTempFile("cover", ".png");
        temp.deleteOnExit();
        try (var out = new java.io.FileOutputStream(temp)) {
            out.write(coverBytes);
        }
        return temp;
    }
}