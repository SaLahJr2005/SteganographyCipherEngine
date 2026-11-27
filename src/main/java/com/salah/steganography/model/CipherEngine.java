package com.salah.steganography.model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class CipherEngine {

    // Secret tag we attach before encrypting so we can detect wrong passwords later
    private static final String VERIFICATION_PREFIX = "VERIFIED:";

    /**
     * Converts any password string into a fixed 32-byte key using SHA-256.
     */
    private byte[] deriveKey(String password) {
        try {
            MessageDigest hasher = MessageDigest.getInstance("SHA-256");
            return hasher.digest(password.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }
    /**
     * Scrambles or unscrambles data using bitwise XOR with the derived key.
     * Because (A ^ B) ^ B = A, this single method works for both encryption and decryption.
     */
    private byte[] xorWithKey(byte[] data, byte[] key) {
        byte[] result = new byte[data.length];
        for (int i = 0; i < data.length; i++) {
            result[i] = (byte) (data[i] ^ key[i % key.length]);
        }
        return result;
    }
    /**
     * Attaches the verification tag and encrypts the message into raw bytes.
     */
    public byte[] encrypt(String message, String password) {
        if (message == null || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Message and password cannot be empty.");
        }

        String taggedMessage = VERIFICATION_PREFIX + message;
        byte[] messageBytes = taggedMessage.getBytes(StandardCharsets.UTF_8);
        byte[] key = deriveKey(password);

        return xorWithKey(messageBytes, key);
    }

    /**
     * Decrypts the raw bytes and verifies the password using the tag.
     */
    public String decrypt(byte[] encryptedData, String password) {
        if (encryptedData == null || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Encrypted data and password cannot be empty.");
        }

        byte[] key = deriveKey(password);
        byte[] decryptedBytes = xorWithKey(encryptedData, key);
        String decryptedText = new String(decryptedBytes, StandardCharsets.UTF_8);

        if (!decryptedText.startsWith(VERIFICATION_PREFIX)) {
            throw new IllegalArgumentException("Incorrect password or corrupted image data.");
        }

        return decryptedText.substring(VERIFICATION_PREFIX.length());
    }
}