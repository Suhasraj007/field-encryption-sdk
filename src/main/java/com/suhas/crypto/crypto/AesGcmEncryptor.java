package com.suhas.crypto.crypto;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Core crypto primitive: AES-256 in GCM mode (authenticated encryption).
 *
 * <p><b>Why AES/GCM?</b> GCM gives confidentiality <i>and</i> integrity in one
 * pass (a 128-bit authentication tag), so tampered ciphertext is rejected on
 * decrypt instead of silently producing garbage. That is the modern default
 * over AES/CBC, which needs a separate MAC to be safe.</p>
 *
 * <p><b>IV handling:</b> a fresh 12-byte IV (the GCM-recommended size) is
 * generated per encryption with {@link SecureRandom}, then prepended to the
 * ciphertext. Reusing an IV with the same key in GCM is catastrophic, so we
 * never reuse one — every call gets a new random IV.</p>
 *
 * <p><b>Key:</b> for this demo the 256-bit key is derived as SHA-256 of a
 * configured passphrase, so any secret string works out of the box. In
 * production you would instead load a real 256-bit key from a managed store
 * (AWS KMS, HashiCorp Vault, etc.) and support rotation — never a hard-coded
 * passphrase.</p>
 */
@Component
public class AesGcmEncryptor {

    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int IV_LENGTH_BYTES = 12;
    private static final int GCM_TAG_LENGTH_BITS = 128;

    private final SecretKeySpec key;
    private final SecureRandom secureRandom = new SecureRandom();

    public AesGcmEncryptor(@Value("${app.crypto.secret:change-me-in-prod}") String secret) {
        this.key = deriveKey(secret);
    }

    /** Encrypts plaintext and returns Base64(iv || ciphertext+tag). */
    public String encrypt(String plaintext) {
        try {
            byte[] iv = new byte[IV_LENGTH_BYTES];
            secureRandom.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv));
            byte[] ciphertext = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

            byte[] out = new byte[iv.length + ciphertext.length];
            System.arraycopy(iv, 0, out, 0, iv.length);
            System.arraycopy(ciphertext, 0, out, iv.length, ciphertext.length);
            return Base64.getEncoder().encodeToString(out);
        } catch (Exception e) {
            throw new IllegalStateException("Encryption failed", e);
        }
    }

    /** Reverses {@link #encrypt(String)}: splits off the IV, then decrypts. */
    public String decrypt(String encoded) {
        try {
            byte[] all = Base64.getDecoder().decode(encoded);
            byte[] iv = new byte[IV_LENGTH_BYTES];
            byte[] ciphertext = new byte[all.length - IV_LENGTH_BYTES];
            System.arraycopy(all, 0, iv, 0, IV_LENGTH_BYTES);
            System.arraycopy(all, IV_LENGTH_BYTES, ciphertext, 0, ciphertext.length);

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv));
            return new String(cipher.doFinal(ciphertext), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalStateException("Decryption failed", e);
        }
    }

    private SecretKeySpec deriveKey(String secret) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(secret.getBytes(StandardCharsets.UTF_8));
            return new SecretKeySpec(digest, "AES"); // SHA-256 => exactly 32 bytes = AES-256
        } catch (Exception e) {
            throw new IllegalStateException("Could not derive AES key", e);
        }
    }
}
