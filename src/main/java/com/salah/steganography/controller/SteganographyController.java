package com.salah.steganography.controller;

import com.salah.steganography.model.CipherEngine;
import com.salah.steganography.model.SteganographyEngine;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class SteganographyController {

    private final CipherEngine cipherEngine;
    private final SteganographyEngine stegoEngine;

    public SteganographyController() {
        this.cipherEngine = new CipherEngine();
        this.stegoEngine = new SteganographyEngine();
    }

    /**
     * Loads an image, encrypts the message, embeds it, and saves the result as a PNG.
     */
    public void encode(File inputFile, File outputFile, String message, String password) throws IOException {
        BufferedImage sourceImage = loadImage(inputFile);
        byte[] encryptedData = cipherEngine.encrypt(message, password);
        BufferedImage stegoImage = stegoEngine.embed(sourceImage, encryptedData);

        // Always save as PNG (lossless). JPEG compression would destroy the LSBs.
        ImageIO.write(stegoImage, "png", outputFile);
    }

    /**
     * Loads a stego image, extracts the hidden bytes, and decrypts them.
     */
    public String decode(File inputFile, String password) throws IOException {
        BufferedImage stegoImage = loadImage(inputFile);
        byte[] extractedData = stegoEngine.extract(stegoImage);
        return cipherEngine.decrypt(extractedData, password);
    }

    /**
     * Returns the max byte capacity of the selected image file.
     */
    public int getImageCapacity(File inputFile) throws IOException {
        BufferedImage image = loadImage(inputFile);
        return stegoEngine.calculateMaxCapacity(image);
    }

    private BufferedImage loadImage(File file) throws IOException {
        if (file == null || !file.exists()) {
            throw new IOException("Selected file does not exist.");
        }
        BufferedImage image = ImageIO.read(file);
        if (image == null) {
            throw new IOException("Unsupported or corrupted image file.");
        }
        return image;
    }
}