package com.salah.steganography.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

public class SteganographyEngineTest {

    private SteganographyEngine stegoEngine;
    private CipherEngine cipherEngine;

    @BeforeEach
    void setUp() {
        stegoEngine = new SteganographyEngine();
        cipherEngine = new CipherEngine();
    }

    @Test
    void testCalculateMaxCapacity() {
        // 10 x 10 = 100 pixels -> 100 / 8 = 12 bytes -> 12 - 4 header bytes = 8 bytes
        BufferedImage image = new BufferedImage(10, 10, BufferedImage.TYPE_INT_ARGB);
        assertEquals(8, stegoEngine.calculateMaxCapacity(image));
    }

    @Test
    void testEmbedAndExtractRawBytes() {
        BufferedImage coverImage = new BufferedImage(100, 100, BufferedImage.TYPE_INT_ARGB);
        byte[] secretData = "Hidden payload 123".getBytes(StandardCharsets.UTF_8);

        BufferedImage stegoImage = stegoEngine.embed(coverImage, secretData);
        byte[] extractedData = stegoEngine.extract(stegoImage);

        assertArrayEquals(secretData, extractedData);
    }

    @Test
    void testFullPipelineWithCipherEngine() {
        BufferedImage coverImage = new BufferedImage(100, 100, BufferedImage.TYPE_INT_ARGB);
        String originalMessage = "Top secret message hidden in pixels!";
        String password = "strongPassword!@#";

        // Encrypt -> Embed -> Extract -> Decrypt
        byte[] encrypted = cipherEngine.encrypt(originalMessage, password);
        BufferedImage stegoImage = stegoEngine.embed(coverImage, encrypted);
        byte[] extracted = stegoEngine.extract(stegoImage);
        String decrypted = cipherEngine.decrypt(extracted, password);

        assertEquals(originalMessage, decrypted);
    }

    @Test
    void testMessageTooLargeThrowsException() {
        // 10 x 10 image holds at most 8 bytes
        BufferedImage tinyImage = new BufferedImage(10, 10, BufferedImage.TYPE_INT_ARGB);
        byte[] tooBigData = new byte[9];

        assertThrows(IllegalArgumentException.class, () -> {
            stegoEngine.embed(tinyImage, tooBigData);
        });
    }

    @Test
    void testExtractFromBlankImageThrowsException() {
        // Blank image has all-zero pixels -> length header reads as 0 -> rejected
        BufferedImage blankImage = new BufferedImage(50, 50, BufferedImage.TYPE_INT_ARGB);

        assertThrows(IllegalArgumentException.class, () -> {
            stegoEngine.extract(blankImage);
        });
    }
}