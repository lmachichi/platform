package com.appsaas.platform.accounts.application;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Chiffre les mots de passe des comptes pour permettre leur restitution autorisée. */
@Component
public class AccountPasswordCipher {
    private static final int IV_LENGTH = 12;
    private static final int GCM_TAG_LENGTH = 128;
    private static final SecureRandom RANDOM = new SecureRandom();
    private final SecretKeySpec key;

    /** Construit la clé AES à partir d’un secret externe dédié. */
    public AccountPasswordCipher(@Value("${app.security.account-password-encryption-key}") String secret) {
        if (secret == null || secret.length() < 32) {
            throw new IllegalArgumentException("ACCOUNT_PASSWORD_ENCRYPTION_KEY doit contenir au moins 32 caractères.");
        }
        try {
            byte[] keyBytes = MessageDigest.getInstance("SHA-256").digest(secret.getBytes(StandardCharsets.UTF_8));
            this.key = new SecretKeySpec(keyBytes, "AES");
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Impossible d’initialiser le chiffrement des mots de passe.", exception);
        }
    }

    /** Chiffre un mot de passe avec AES-GCM et un vecteur aléatoire propre à chaque valeur. */
    public String encrypt(String password) {
        try {
            byte[] iv = new byte[IV_LENGTH];
            RANDOM.nextBytes(iv);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_LENGTH, iv));
            byte[] encrypted = cipher.doFinal(password.getBytes(StandardCharsets.UTF_8));
            Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();
            return "v1:" + encoder.encodeToString(iv) + ":" + encoder.encodeToString(encrypted);
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Impossible de chiffrer le mot de passe du compte.", exception);
        }
    }

    /** Déchiffre une valeur stockée au format versionné AES-GCM. */
    public String decrypt(String encryptedPassword) {
        try {
            String[] parts = encryptedPassword.split(":", -1);
            if (parts.length != 3 || !"v1".equals(parts[0])) {
                throw new IllegalArgumentException("Format de mot de passe chiffré non reconnu.");
            }
            Base64.Decoder decoder = Base64.getUrlDecoder();
            byte[] iv = decoder.decode(parts[1]);
            byte[] ciphertext = decoder.decode(parts[2]);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_LENGTH, iv));
            return new String(cipher.doFinal(ciphertext), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException exception) {
            throw new IllegalStateException("Impossible de déchiffrer le mot de passe; vérifiez la clé configurée.", exception);
        }
    }
}
