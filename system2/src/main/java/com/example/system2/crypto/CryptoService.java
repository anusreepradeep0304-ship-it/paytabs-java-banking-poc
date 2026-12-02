package com.example.system2.crypto;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

/**
 * All cryptography in one place:
 *  - PINs:  salted SHA-256 (never stored or logged in plain text)
 *  - Cards: AES-256-GCM encryption at rest + HMAC-SHA256 "lookup hash" so a card
 *           can be found without decrypting every row
 */
@Service
public class CryptoService {

    private static final int GCM_IV_BYTES = 12;
    private static final int GCM_TAG_BITS = 128;

    private final SecretKeySpec aesKey;
    private final SecretKeySpec hmacKey;
    private final SecureRandom random = new SecureRandom();

    public CryptoService(@Value("${app.crypto.secret}") String secret) {
        this.aesKey = new SecretKeySpec(sha256((secret + "|aes").getBytes(StandardCharsets.UTF_8)), "AES");
        this.hmacKey = new SecretKeySpec(sha256((secret + "|hmac").getBytes(StandardCharsets.UTF_8)), "HmacSHA256");
    }

    // ---------- PIN hashing (SHA-256 + per-card salt) ----------

    public String newSalt() {
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return HexFormat.of().formatHex(salt);
    }

    public String hashPin(String pin, String salt) {
        return HexFormat.of().formatHex(sha256((salt + pin).getBytes(StandardCharsets.UTF_8)));
    }

    /** Hashes the supplied PIN and compares to the stored hash in constant time. */
    public boolean pinMatches(String pin, String salt, String storedHash) {
        byte[] candidate = hashPin(pin, salt).getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(candidate, storedHash.getBytes(StandardCharsets.UTF_8));
    }

    // ---------- Card number encryption (AES-256-GCM) ----------

    public String encrypt(String plain) {
        try {
            byte[] iv = new byte[GCM_IV_BYTES];
            random.nextBytes(iv);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, aesKey, new GCMParameterSpec(GCM_TAG_BITS, iv));
            byte[] ct = cipher.doFinal(plain.getBytes(StandardCharsets.UTF_8));
            ByteBuffer buf = ByteBuffer.allocate(iv.length + ct.length);
            buf.put(iv).put(ct);
            return Base64.getEncoder().encodeToString(buf.array());
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Card encryption failed", e);
        }
    }

    public String decrypt(String encoded) {
        try {
            byte[] all = Base64.getDecoder().decode(encoded);
            byte[] iv = new byte[GCM_IV_BYTES];
            System.arraycopy(all, 0, iv, 0, GCM_IV_BYTES);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, aesKey, new GCMParameterSpec(GCM_TAG_BITS, iv));
            byte[] plain = cipher.doFinal(all, GCM_IV_BYTES, all.length - GCM_IV_BYTES);
            return new String(plain, StandardCharsets.UTF_8);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Card decryption failed", e);
        }
    }

    /** Deterministic keyed hash used to look a card up (AES-GCM output is randomised, so it can't be searched). */
    public String lookupHash(String cardNumber) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(hmacKey);
            return HexFormat.of().formatHex(mac.doFinal(cardNumber.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Card hashing failed", e);
        }
    }

    // ---------- Masking ----------

    /** 4111111111111111 -> 4111********1111 */
    public static String mask(String card) {
        if (card == null || card.length() < 9) {
            return "****";
        }
        return card.substring(0, 4) + "*".repeat(card.length() - 8) + card.substring(card.length() - 4);
    }

    private static byte[] sha256(byte[] data) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(data);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
