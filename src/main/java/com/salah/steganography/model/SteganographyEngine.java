package com.salah.steganography.model;

import java.awt.image.BufferedImage;
import java.nio.ByteBuffer;

public class SteganographyEngine {

    // 4 bytes (32 bits) reserved at the start to store the message length
    private static final int LENGTH_HEADER_BYTES = 4;

    /**
     * Calculates the maximum number of data bytes that can fit in this image
     * using 1 bit per pixel (Blue channel LSB).
     */
    public int calculateMaxCapacity(BufferedImage image) {
        if (image == null) {
            throw new IllegalArgumentException("Image cannot be null.");
        }

        int totalPixels = image.getWidth() * image.getHeight();
        int totalBytesAvailable = totalPixels / 8; // 8 pixels hold 1 byte (8 bits)

        return Math.max(0, totalBytesAvailable - LENGTH_HEADER_BYTES);
    }

    /**
     * Embeds the encrypted byte array into a copy of the given image
     * using the Least Significant Bit (LSB) of each pixel's Blue channel.
     */
    public BufferedImage embed(BufferedImage sourceImage, byte[] data) {
        if (sourceImage == null || data == null) {
            throw new IllegalArgumentException("Image and data cannot be null.");
        }
        if (data.length > calculateMaxCapacity(sourceImage)) {
            throw new IllegalArgumentException("Message is too large for this image.");
        }

        // 1. Combine [4-byte length header] + [encrypted data] into one payload array
        byte[] payload = ByteBuffer.allocate(LENGTH_HEADER_BYTES + data.length)
                .putInt(data.length)
                .put(data)
                .array();

        // 2. Make a clean ARGB copy so we don't overwrite the original image in memory
        int width = sourceImage.getWidth();
        int height = sourceImage.getHeight();
        BufferedImage stegoImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        stegoImage.getGraphics().drawImage(sourceImage, 0, 0, null);

        // 3. Walk through every bit of the payload and hide it in consecutive pixels
        int pixelIndex = 0;
        for (byte b : payload) {
            for (int bitPos = 7; bitPos >= 0; bitPos--) {
                int bit = (b >> bitPos) & 1;

                int x = pixelIndex % width;
                int y = pixelIndex / width;

                int rgb = stegoImage.getRGB(x, y);
                int newRgb = (rgb & 0xFFFFFFFE) | bit; // Clear last bit, then insert our bit
                stegoImage.setRGB(x, y, newRgb);

                pixelIndex++;
            }
        }

        return stegoImage;
    }
}