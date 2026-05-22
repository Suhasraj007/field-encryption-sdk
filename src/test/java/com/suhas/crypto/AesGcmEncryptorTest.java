package com.suhas.crypto;

import com.suhas.crypto.crypto.AesGcmEncryptor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for the core crypto primitive — no Spring context needed.
 */
class AesGcmEncryptorTest {

    private final AesGcmEncryptor encryptor = new AesGcmEncryptor("unit-test-secret");

    @Test
    void encryptThenDecrypt_returnsOriginalPlaintext() {
        String plaintext = "suhas@example.com";
        String encrypted = encryptor.encrypt(plaintext);

        assertNotEquals(plaintext, encrypted, "ciphertext must not equal plaintext");
        assertEquals(plaintext, encryptor.decrypt(encrypted), "round-trip must recover the original");
    }

    @Test
    void sameInput_producesDifferentCiphertext_dueToRandomIv() {
        String plaintext = "ABCDE1234F";
        // A fresh random IV per call means identical plaintext encrypts differently
        // each time — this prevents an attacker from spotting repeated values.
        assertNotEquals(encryptor.encrypt(plaintext), encryptor.encrypt(plaintext));
    }

    @Test
    void tamperedCiphertext_isRejected() {
        String encrypted = encryptor.encrypt("sensitive-data");
        String tampered = encrypted.substring(0, encrypted.length() - 2) + "AA";
        // GCM's authentication tag makes decryption fail on tampering.
        assertThrows(IllegalStateException.class, () -> encryptor.decrypt(tampered));
    }
}
