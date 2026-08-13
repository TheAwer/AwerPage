package com.page.aweryes.albummaker.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class CoverImageService {

    private static final int SIZE = 500;


    public byte[] resolveCover(MultipartFile uploaded) throws IOException {
        if (uploaded != null && !uploaded.isEmpty()) {
            return uploaded.getBytes();
        }
        return generateRandomColorCover();
    }

    private byte[] generateRandomColorCover() throws IOException {
        var rnd = ThreadLocalRandom.current();
        Color color = new Color(rnd.nextInt(256), rnd.nextInt(256), rnd.nextInt(256));

        BufferedImage image = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setColor(color);
        g.fillRect(0, 0, SIZE, SIZE);
        g.dispose();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, "png", baos);
        return baos.toByteArray();
    }
}