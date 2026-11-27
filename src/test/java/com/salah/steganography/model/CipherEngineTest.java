package com.salah.steganography.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CipherEngineTest {

    private CipherEngine engine;

    @BeforeEach
    void setUp() {
        engine = new CipherEngine();
    }

    @Test
    void testEncryptAndDecryptWithCorrectPassword() {
        String originalMessage = "Meet at the library at 6 PM.";
        String password = "secretPassword123";

        byte[] encrypted = engine.encrypt(originalMessage, password);
        String decrypted = engine.decrypt(encrypted, password);

        assertEquals(originalMessage, decrypted);
    }

    @Test
    void testDecryptWithWrongPasswordThrowsException() {
        byte[] encrypted = engine.encrypt("Top secret", "rightPassword");

        assertThrows(IllegalArgumentException.class, () -> {
            engine.decrypt(encrypted, "wrongPassword");
        });
    }

    @Test
    void testInvalidInputsThrowException() {
        assertThrows(IllegalArgumentException.class, () -> engine.encrypt(null, "pass"));
        assertThrows(IllegalArgumentException.class, () -> engine.encrypt("msg", ""));
        assertThrows(IllegalArgumentException.class, () -> engine.decrypt(null, "pass"));
        assertThrows(IllegalArgumentException.class, () -> engine.decrypt(new byte[]{1, 2}, null));
    }
}