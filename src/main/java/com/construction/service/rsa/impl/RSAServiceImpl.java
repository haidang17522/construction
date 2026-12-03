package com.construction.service.rsa.impl;

import com.construction.config.properties.PasswordKeyProperties;
import com.construction.constant.ErrorCode;
import com.construction.exception.BusinessException;
import com.construction.service.rsa.RSAService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.interfaces.RSAPrivateCrtKey;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.RSAPublicKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Service
@Slf4j
public class RSAServiceImpl implements RSAService {

    private static final String RSA = "RSA";
    private static final String TRANSFORMATION = "RSA/ECB/OAEPWithSHA-256AndMGF1Padding";

    private static final String PRIVATE_HEADER = "-----BEGIN PRIVATE KEY-----";
    private static final String PRIVATE_FOOTER = "-----END PRIVATE KEY-----";
    private static final String PUBLIC_HEADER = "-----BEGIN PUBLIC KEY-----";
    private static final String PUBLIC_FOOTER = "-----END PUBLIC KEY-----";
    private static final String MGF_NAME = "MGF1";
    private final PrivateKey privateKey;
    private final PublicKey publicKey;

    public RSAServiceImpl(PasswordKeyProperties props) throws Exception {
        this.privateKey = parsePrivateKey(props.getPrivateKey());
        this.publicKey = loadPublicKey(props.getPublicKey(), privateKey);
    }

    // ==================== KEY LOADING ====================

    private PublicKey loadPublicKey(String key, PrivateKey privateKey) {
        try {
            return parsePublicKey(key);
        } catch (Exception e) {
            log.warn("Public key not found → deriving from private key");
            return extractPublicKey(privateKey);
        }
    }

    private PrivateKey parsePrivateKey(String key) throws Exception {
        byte[] keyBytes = decodePem(key, PRIVATE_HEADER, PRIVATE_FOOTER);
        return KeyFactory.getInstance(RSA)
                .generatePrivate(new PKCS8EncodedKeySpec(keyBytes));
    }

    private PublicKey parsePublicKey(String key) throws Exception {
        byte[] keyBytes = decodePem(key, PUBLIC_HEADER, PUBLIC_FOOTER);
        return KeyFactory.getInstance(RSA)
                .generatePublic(new X509EncodedKeySpec(keyBytes));
    }

    private byte[] decodePem(String key, String header, String footer) {
        String content = key;
        // Handle Base64-wrapped PEM
        if (!key.startsWith(header)) {
            content = new String(Base64.getDecoder().decode(key), StandardCharsets.UTF_8);
        }
        content = content
                .replace(header, "")
                .replace(footer, "")
                .replaceAll("\\s", "");

        return Base64.getDecoder().decode(content);
    }

    private PublicKey extractPublicKey(PrivateKey privateKey) {
        try {
            RSAPrivateCrtKey rsa = (RSAPrivateCrtKey) privateKey;
            RSAPublicKeySpec spec = new RSAPublicKeySpec(
                    rsa.getModulus(),
                    rsa.getPublicExponent()
            );
            return KeyFactory.getInstance(RSA).generatePublic(spec);

        } catch (Exception e) {
            throw new IllegalStateException("Cannot extract public key", e);
        }
    }

    // ==================== ENCRYPT / DECRYPT ====================

    @Override
    public String encrypt(String plainText) throws BusinessException {
        try {
            Cipher cipher = buildCipher(Cipher.ENCRYPT_MODE, publicKey);
            byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encrypted);

        } catch (Exception e) {
            log.error("Encryption failed", e);
            throw new BusinessException(ErrorCode.CMN_ENCRYPTION_ERROR);
        }
    }

    @Override
    public String encrypt(String plainText, String publicKeyPem) throws BusinessException {
        try {
            PublicKey rsaPublicKey = parsePublicKey(publicKeyPem);
            Cipher cipher = buildCipher(Cipher.ENCRYPT_MODE, rsaPublicKey);
            byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encrypted);

        } catch (Exception e) {
            log.error("Encryption failed", e);
            throw new BusinessException(ErrorCode.CMN_ENCRYPTION_ERROR);
        }
    }

    @Override
    public String decrypt(String encryptedText) throws BusinessException {
        try {
            Cipher cipher = buildCipher(Cipher.DECRYPT_MODE, privateKey);
            byte[] decrypted = cipher.doFinal(Base64.getDecoder().decode(encryptedText));
            return new String(decrypted, StandardCharsets.UTF_8);

        } catch (Exception e) {
            log.error("Decryption failed", e);
            throw new BusinessException(ErrorCode.CMN_ENCRYPTION_ERROR);
        }
    }

    private Cipher buildCipher(int mode, Key key) throws Exception {
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(mode, key, buildOaepParams());
        return cipher;
    }

    private OAEPParameterSpec buildOaepParams() {
        MGF1ParameterSpec sha256 = MGF1ParameterSpec.SHA256;
        return new OAEPParameterSpec(
                sha256.getDigestAlgorithm(),
                MGF_NAME,
                sha256,
                PSource.PSpecified.DEFAULT
        );
    }

    // ==================== PUBLIC KEY EXPORT ====================

    @Override
    public String getPublicKeyBase64() {
        return Base64.getEncoder().encodeToString(publicKey.getEncoded());
    }

    @Override
    public String getPublicKeyString() {
        return PUBLIC_HEADER + "\n" +
                formatPem(getPublicKeyBase64()) +
                "\n" + PUBLIC_FOOTER;
    }

    private String formatPem(String base64) {
        return base64.replaceAll("(.{64})", "$1\n");
    }
}
