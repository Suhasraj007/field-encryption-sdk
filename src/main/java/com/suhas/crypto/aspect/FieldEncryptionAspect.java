package com.suhas.crypto.aspect;

import com.suhas.crypto.annotation.EncryptDecrypt;
import com.suhas.crypto.crypto.AesGcmEncryptor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.Optional;
import java.util.function.UnaryOperator;

/**
 * The heart of the SDK. This aspect keeps all crypto out of business code:
 * services just save and read entities, and the aspect transparently encrypts
 * fields marked with {@link EncryptDecrypt} before they hit the database and
 * decrypts them after they are read back.
 *
 * <p><b>Pointcuts (where it weaves in):</b></p>
 * <ul>
 *   <li>any {@code create*}/{@code save*} method in the service package →
 *       encrypt annotated fields of every argument <i>before</i> proceeding</li>
 *   <li>any {@code get*}/{@code find*} method in the service package →
 *       decrypt annotated fields of the returned value <i>after</i> proceeding
 *       (handles both a bare entity and an {@link Optional})</li>
 * </ul>
 *
 * <p>It targets the service layer (not the JPA repository) on purpose: service
 * beans are plain Spring proxies, so {@code execution(..)} advice weaves
 * reliably, whereas advising Spring Data's generated repository proxy is more
 * fragile. The pointcut can be widened to a base package to make the SDK
 * drop-in across services.</p>
 */
@Aspect
@Component
public class FieldEncryptionAspect {

    private final AesGcmEncryptor encryptor;

    public FieldEncryptionAspect(AesGcmEncryptor encryptor) {
        this.encryptor = encryptor;
    }

    @Around("execution(* com.suhas.crypto.service.*.create*(..)) " +
            "|| execution(* com.suhas.crypto.service.*.save*(..))")
    public Object encryptOnWrite(ProceedingJoinPoint pjp) throws Throwable {
        for (Object arg : pjp.getArgs()) {
            if (arg != null) {
                transformAnnotatedFields(arg, encryptor::encrypt);
            }
        }
        return pjp.proceed();
    }

    @Around("execution(* com.suhas.crypto.service.*.get*(..)) " +
            "|| execution(* com.suhas.crypto.service.*.find*(..))")
    public Object decryptOnRead(ProceedingJoinPoint pjp) throws Throwable {
        Object result = pjp.proceed();
        if (result instanceof Optional<?> optional) {
            optional.ifPresent(value -> transformAnnotatedFields(value, encryptor::decrypt));
            return optional;
        }
        if (result != null) {
            transformAnnotatedFields(result, encryptor::decrypt);
        }
        return result;
    }

    /**
     * Reflectively walks the object's declared String fields and applies the
     * given transform (encrypt or decrypt) to any field carrying
     * {@link EncryptDecrypt}. Null values are skipped.
     */
    private void transformAnnotatedFields(Object target, UnaryOperator<String> transform) {
        for (Field field : target.getClass().getDeclaredFields()) {
            if (field.isAnnotationPresent(EncryptDecrypt.class) && field.getType().equals(String.class)) {
                try {
                    field.setAccessible(true);
                    String current = (String) field.get(target);
                    if (current != null) {
                        field.set(target, transform.apply(current));
                    }
                } catch (IllegalAccessException e) {
                    throw new IllegalStateException(
                            "Could not access @EncryptDecrypt field: " + field.getName(), e);
                }
            }
        }
    }
}
