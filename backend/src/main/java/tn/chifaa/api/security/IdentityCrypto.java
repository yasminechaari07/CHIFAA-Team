package tn.chifaa.api.security;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Protection des données identifiantes (table identities).
 * <ul>
 *   <li>AES-256-GCM : chiffrement du numéro et du surnom. Format stocké : nonce (12 octets) + chiffré.</li>
 *   <li>HMAC-SHA-256 : empreinte du numéro (64 caractères hexadécimaux), pour retrouver un compte
 *       sans déchiffrer. Clé différente de la clé AES.</li>
 * </ul>
 * Les deux clés viennent des variables d'environnement CHIFAA_AES_KEY et CHIFAA_HMAC_KEY.
 */
@Component
public class IdentityCrypto {

    private static final String CIPHER = "AES/GCM/NoPadding";
    private static final int NONCE_BYTES = 12;
    private static final int TAG_BITS = 128;

    private final SecretKeySpec aesKey;
    private final SecretKeySpec hmacKey;
    private final SecureRandom random = new SecureRandom();

    public IdentityCrypto(@Value("${chifaa.crypto.aes-key}") String aesKey,
                          @Value("${chifaa.crypto.hmac-key}") String hmacKey) {
        byte[] aes = decodeKey(aesKey, "CHIFAA_AES_KEY");
        byte[] hmac = decodeKey(hmacKey, "CHIFAA_HMAC_KEY");
        if (java.util.Arrays.equals(aes, hmac)) {
            throw new IllegalStateException("CHIFAA_AES_KEY et CHIFAA_HMAC_KEY doivent être différentes");
        }
        this.aesKey = new SecretKeySpec(aes, "AES");
        this.hmacKey = new SecretKeySpec(hmac, "HmacSHA256");
    }

    private static byte[] decodeKey(String base64, String name) {
        byte[] key;
        try {
            key = Base64.getDecoder().decode(base64.trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(name + " n'est pas du Base64 valide");
        }
        if (key.length != 32) {
            throw new IllegalStateException(name + " doit contenir 32 octets encodés en Base64 (openssl rand -base64 32)");
        }
        return key;
    }

    public byte[] encrypt(String value) {
        try {
            byte[] nonce = new byte[NONCE_BYTES];
            random.nextBytes(nonce);
            Cipher cipher = Cipher.getInstance(CIPHER);
            cipher.init(Cipher.ENCRYPT_MODE, aesKey, new GCMParameterSpec(TAG_BITS, nonce));
            byte[] encrypted = cipher.doFinal(value.getBytes(StandardCharsets.UTF_8));
            return ByteBuffer.allocate(nonce.length + encrypted.length).put(nonce).put(encrypted).array();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Chiffrement impossible", e);
        }
    }

    public String decrypt(byte[] stored) {
        try {
            Cipher cipher = Cipher.getInstance(CIPHER);
            cipher.init(Cipher.DECRYPT_MODE, aesKey, new GCMParameterSpec(TAG_BITS, stored, 0, NONCE_BYTES));
            byte[] plain = cipher.doFinal(stored, NONCE_BYTES, stored.length - NONCE_BYTES);
            return new String(plain, StandardCharsets.UTF_8);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Déchiffrement impossible", e);
        }
    }

    /** Empreinte HMAC-SHA-256 en hexadécimal minuscule (64 caractères). */
    public String hash(String value) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(hmacKey);
            return HexFormat.of().formatHex(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Empreinte impossible", e);
        }
    }
}
