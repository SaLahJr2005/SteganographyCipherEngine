package com.salah.steganography.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class SteganographyControllerTest {

    private SteganographyController controller;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        controller = new SteganographyController();
    }

    private File createSampleImage(String filename, int width, int height) throws IOException {
        File file = tempDir.resolve(filename).toFile();
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        ImageIO.write(img, "png", file);
        return file;
    }

    @Test
    void testEncodeAndDecodeEndToEndFileIO() throws IOException {
        File inputFile = createSampleImage("cover.png", 100, 100);
        File outputFile = tempDir.resolve("stego.png").toFile();

        String secretMessage = "End-to-end file I/O test message!";
        String password = "mySecurePassword99";

        controller.encode(inputFile, outputFile, secretMessage, password);
        assertTrue(outputFile.exists());

        String decoded = controller.decode(outputFile, password);
        assertEquals(secretMessage, decoded);
    }

    @Test
    void testDecodeWithWrongPasswordThrowsException() throws IOException {
        File inputFile = createSampleImage("cover.png", 100, 100);
        File outputFile = tempDir.resolve("stego.png").toFile();

        controller.encode(inputFile, outputFile, "Secret", "correctPass");

        assertThrows(IllegalArgumentException.class, () -> {
            controller.decode(outputFile, "wrongPass");
        });
    }

    @Test
    void testGetImageCapacity() throws IOException {
        // 20 x 20 = 400 pixels -> 400 / 8 = 50 bytes -> 50 - 4 header bytes = 46 bytes
        File inputFile = createSampleImage("small.png", 20, 20);
        assertEquals(46, controller.getImageCapacity(inputFile));
    }

    @Test
    void testLoadNonExistentFileThrowsIOException() {
        File missingFile = tempDir.resolve("does_not_exist.png").toFile();
        assertThrows(IOException.class, () -> {
            controller.getImageCapacity(missingFile);
        });
    }
}