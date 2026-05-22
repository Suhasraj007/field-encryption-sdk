package com.suhas.crypto.model;

import com.suhas.crypto.annotation.EncryptDecrypt;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Demo entity. {@code name} is stored in the clear; {@code email} and
 * {@code panNumber} are marked {@link EncryptDecrypt}, so they are written to
 * the database as AES-256-GCM ciphertext and returned as plaintext on read —
 * without this class (or the service) knowing anything about encryption.
 */
@Entity
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @EncryptDecrypt
    private String email;

    @EncryptDecrypt
    private String panNumber;

    public Customer() {
    }

    public Customer(String name, String email, String panNumber) {
        this.name = name;
        this.email = email;
        this.panNumber = panNumber;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPanNumber() {
        return panNumber;
    }

    public void setPanNumber(String panNumber) {
        this.panNumber = panNumber;
    }
}
