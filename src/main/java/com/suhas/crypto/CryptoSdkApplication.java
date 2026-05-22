package com.suhas.crypto;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Field Encryption SDK demo application.
 *
 * The SDK lets you mark sensitive entity fields with {@code @EncryptDecrypt};
 * a Spring AOP aspect then encrypts them with AES-256-GCM before they are
 * persisted and decrypts them after they are read back — so no business code
 * ever touches the crypto layer.
 */
@SpringBootApplication
public class CryptoSdkApplication {

    public static void main(String[] args) {
        SpringApplication.run(CryptoSdkApplication.class, args);
    }
}
