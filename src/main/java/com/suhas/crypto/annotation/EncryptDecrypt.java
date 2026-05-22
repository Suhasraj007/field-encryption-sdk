package com.suhas.crypto.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a String field as sensitive: the SDK will transparently encrypt it
 * before persistence and decrypt it on retrieval.
 *
 * <p>Retention is RUNTIME because the aspect inspects this annotation
 * reflectively at runtime; the target is FIELD because we encrypt at the
 * field level rather than the whole record.</p>
 *
 * <pre>
 * &#64;Entity
 * public class Customer {
 *     &#64;EncryptDecrypt
 *     private String email;     // stored as ciphertext, read back as plaintext
 * }
 * </pre>
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface EncryptDecrypt {
}
