# Field Encryption SDK

A small, reusable **Spring Boot SDK** that transparently encrypts sensitive entity fields **at rest**. Annotate a field with `@EncryptDecrypt`, and a **Spring AOP** aspect encrypts it with **AES-256-GCM** before it's persisted and decrypts it after it's read — so no business code ever touches the crypto layer.

```
@Entity
public class Customer {
    @EncryptDecrypt
    private String email;       // ciphertext in the DB, plaintext in your code
    @EncryptDecrypt
    private String panNumber;
}
```

## How it works

```
Controller ──> Service.create(customer) ──> Repository.save(...)
                      │
                      ▼  (Spring AOP @Around)
            FieldEncryptionAspect
                      │  reflectively finds @EncryptDecrypt fields
                      ▼  and encrypts them BEFORE save
              AesGcmEncryptor (AES-256-GCM)

Controller <── Service.getById(id) <── Repository.findById(...)
                      │
                      ▼  (Spring AOP @Around)
            FieldEncryptionAspect
                      │  decrypts @EncryptDecrypt fields AFTER read
                      ▼
                 plaintext back to the caller
```

- **`@EncryptDecrypt`** — a `RUNTIME`, `FIELD`-level annotation marking a field as sensitive.
- **`FieldEncryptionAspect`** — `@Around` advice on the service layer's `create*/save*` (encrypt args) and `get*/find*` (decrypt results) methods; uses reflection to find annotated `String` fields.
- **`AesGcmEncryptor`** — AES-256-GCM with a random 12-byte IV per call (prepended to the ciphertext), Base64-encoded.

## Run it

```bash
mvn spring-boot:run
```

```bash
# Create a customer (fields get encrypted at rest)
curl -X POST http://localhost:8080/customers \
  -H "Content-Type: application/json" \
  -d '{"name":"Suhas","email":"suhas@example.com","panNumber":"ABCDE1234F"}'
# -> returns the new id, e.g. 1

# Read it back (fields come out decrypted)
curl http://localhost:8080/customers/1
```

Open **`http://localhost:8080/h2-console`** (JDBC URL `jdbc:h2:mem:cryptodb`) and `SELECT * FROM CUSTOMER` — `EMAIL` and `PAN_NUMBER` are stored as Base64 ciphertext, while the GET endpoint returns plaintext.

```bash
mvn test    # round-trip, IV-uniqueness, and tamper-detection tests
```

## Design decisions

- **AES-GCM over AES-CBC** — GCM is *authenticated* encryption: a 128-bit tag gives integrity for free, so tampered ciphertext is rejected on decrypt instead of decrypting to garbage.
- **Fresh random IV per encryption** — reusing an IV with the same key in GCM is catastrophic, so each call gets a new `SecureRandom` IV, prepended to the output. A nice side effect: the same plaintext encrypts to different ciphertext each time, hiding repeated values.
- **AOP, not scattered calls** — keeping crypto in one aspect means business code stays clean and you can't *forget* to encrypt a field.
- **Service-layer pointcut** — service beans are plain Spring proxies, so `execution(..)` advice weaves reliably; advising Spring Data's generated repository proxy is more fragile.

## Production notes / what I'd improve

- **Key management:** the demo derives the key as SHA-256 of a passphrase for zero-setup. In production, load a real 256-bit key from **AWS KMS / Vault** and support **key rotation** (e.g. a key id/version stored alongside each ciphertext).
- **Avoid mutating the managed entity:** the aspect encrypts fields in place before save; a cleaner approach is a **JPA `AttributeConverter`** (or encrypting a detached copy) so the persistence-context entity isn't left holding ciphertext.
- **Searchability:** encrypted columns can't be queried directly — add **blind indexes / HMAC** if you need equality lookups on encrypted data.

## Tech

Java 17 · Spring Boot 3 · Spring AOP (AspectJ) · Spring Data JPA · H2 · JUnit 5 · Maven
