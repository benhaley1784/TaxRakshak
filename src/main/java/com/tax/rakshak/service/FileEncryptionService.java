package com.tax.rakshak.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Service for encrypting and decrypting files using AES-256-GCM
 */
@Slf4j
@Service
public class FileEncryptionService {

    @Value("${file.encryption.key:ChangeMeToASecure32CharacterKey!!}")
    private String masterKey;

    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int GCM_IV_LENGTH = 12;
    private static final int GCM_TAG_LENGTH = 128;

    /**
     * Encrypt file bytes
     */
    public byte[] encrypt(byte[] data) throws Exception {
        try {
            SecretKey secretKey = getSecretKey();
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);

            // Generate random IV
            byte[] iv = new byte[GCM_IV_LENGTH];
            SecureRandom random = new SecureRandom();
            random.nextBytes(iv);

            GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, spec);

            byte[] encryptedData = cipher.doFinal(data);

            // Combine IV and encrypted data
            ByteBuffer byteBuffer = ByteBuffer.allocate(iv.length + encryptedData.length);
            byteBuffer.put(iv);
            byteBuffer.put(encryptedData);

            log.debug("File encrypted successfully. Size: {} bytes", data.length);
            return byteBuffer.array();

        } catch (Exception e) {
            log.error("File encryption failed: {}", e.getMessage());
            throw new Exception("Failed to encrypt file", e);
        }
    }

    /**
     * Decrypt file bytes
     */
    public byte[] decrypt(byte[] encryptedData) throws Exception {
        try {
            SecretKey secretKey = getSecretKey();
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);

            // Extract IV and encrypted content
            ByteBuffer byteBuffer = ByteBuffer.wrap(encryptedData);
            byte[] iv = new byte[GCM_IV_LENGTH];
            byteBuffer.get(iv);
            byte[] cipherText = new byte[byteBuffer.remaining()];
            byteBuffer.get(cipherText);

            GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, spec);

            byte[] decryptedData = cipher.doFinal(cipherText);

            log.debug("File decrypted successfully. Size: {} bytes", decryptedData.length);
            return decryptedData;

        } catch (Exception e) {
            log.error("File decryption failed: {}", e.getMessage());
            throw new Exception("Failed to decrypt file", e);
        }
    }

    /**
     * Generate a secure encryption key
     */
    public String generateSecureKey() throws NoSuchAlgorithmException {
        KeyGenerator keyGen = KeyGenerator.getInstance(ALGORITHM);
        keyGen.init(256, new SecureRandom());
        SecretKey secretKey = keyGen.generateKey();
        return Base64.getEncoder().encodeToString(secretKey.getEncoded());
    }

    /**
     * Get secret key from master key
     */
    private SecretKey getSecretKey() {
        byte[] decodedKey = masterKey.getBytes();
        // Ensure key is 32 bytes (256 bits)
        byte[] key = new byte[32];
        System.arraycopy(decodedKey, 0, key, 0, Math.min(decodedKey.length, 32));
        return new SecretKeySpec(key, 0, key.length, ALGORITHM);
    }
}

