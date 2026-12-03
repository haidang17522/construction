package com.construction.utils;

import org.apache.commons.lang3.StringUtils;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

public class SignatureUtils {
    private static final String ALGORITHM = "RSA";
    private static final String SIGNATURE_ALGORITHM = "SHA256withRSA";
    private static final ObjectMapper MAPPER = JsonMapper.builder()
            .enable(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY)
            // Jackson 3 mặc định xếp creator-properties (từ @AllArgsConstructor) theo thứ tự khai báo,
            // đè alphabet -> tắt để mọi property luôn sort alphabet, giữ canonical JSON ổn định cho chữ ký
            .disable(MapperFeature.SORT_CREATOR_PROPERTIES_FIRST)
            .build();

    private SignatureUtils() {
    }

    /**
     * Sign object data using RSA private key.
     *
     * @param originalObject            object data
     * @param privateKeyPem             private key PEM string
     * @return base64 signature
     */
    public static String sign(Object originalObject, String privateKeyPem) throws
            NoSuchAlgorithmException, InvalidKeySpecException, SignatureException
            , InvalidKeyException, JacksonException {

        if (originalObject == null || StringUtils.isBlank(privateKeyPem)) {
            throw new SignatureException("OriginalObject and privateKeyPem is required");
        }

        String data = MAPPER.writeValueAsString(originalObject);

        PrivateKey privateKey = loadPrivateKey(privateKeyPem);

        Signature signature = Signature.getInstance(SIGNATURE_ALGORITHM);

        signature.initSign(privateKey);

        signature.update(data.getBytes(StandardCharsets.UTF_8));

        byte[] signedBytes = signature.sign();

        return Base64.getEncoder().encodeToString(signedBytes);
    }

    /**
     * Verify signature using RSA public key.
     *
     * @param originalObject            original data object
     * @param signatureBase64           base64 signature
     * @param publicKeyPem              public key PEM string
     * @return true if valid
     */
    public static boolean verify(
            Object originalObject,
            String signatureBase64,
            String publicKeyPem
    ) throws NoSuchAlgorithmException, InvalidKeySpecException, SignatureException
            , InvalidKeyException, JacksonException {

        if (originalObject == null || StringUtils.isAnyBlank(signatureBase64, publicKeyPem)) {
            return false;
        }

        String data = MAPPER.writeValueAsString(originalObject);

        PublicKey publicKey = loadPublicKey(publicKeyPem);

        Signature signature = Signature.getInstance(SIGNATURE_ALGORITHM);

        signature.initVerify(publicKey);

        signature.update(data.getBytes(StandardCharsets.UTF_8));

        byte[] signatureBytes = Base64.getDecoder().decode(signatureBase64);

        return signature.verify(signatureBytes);
    }

    /**
     * Load RSA private key from PEM.
     */
    public static PrivateKey loadPrivateKey(String pem) throws NoSuchAlgorithmException, InvalidKeySpecException {

        String privateKeyContent = pem
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s", "");

        byte[] keyBytes = Base64.getDecoder().decode(privateKeyContent);

        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);

        KeyFactory keyFactory = KeyFactory.getInstance(ALGORITHM);

        return keyFactory.generatePrivate(keySpec);
    }

    /**
     * Load RSA public key from PEM.
     */
    public static PublicKey loadPublicKey(String pem) throws NoSuchAlgorithmException, InvalidKeySpecException {

        String publicKeyContent = pem
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s", "");

        byte[] keyBytes = Base64.getDecoder().decode(publicKeyContent);

        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);

        KeyFactory keyFactory = KeyFactory.getInstance(ALGORITHM);

        return keyFactory.generatePublic(keySpec);
    }
}
