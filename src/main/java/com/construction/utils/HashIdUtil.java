package com.construction.utils;

import org.hashids.Hashids;


public class HashIdUtil {

    private static final Hashids HashUtils = new Hashids("user-service-secret", 16);

    /**
     * Encodes a long integer ID into a Hashid string.
     *
     * @param id The internal database ID (Long).
     * @return A unique, reversible hash string.
     */
    public static String encode(Long id) {
        return HashUtils.encode(id);
    }

    /**
     * Decodes a Hashid string back into its original long integer ID.
     *
     * @param hash The obfuscated hash string received from the client.
     * @return The original Long ID.
     * @throws IllegalArgumentException If the hash is invalid or cannot be decoded.
     */
    public static Long decode(String hash) {
        try {
            long[] decoded = HashUtils.decode(hash);
            if (decoded.length == 0) {
                throw new IllegalArgumentException("Invalid hash value: " + hash);
            }
            return decoded[0];
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to decode hash: " + hash, e);
        }
    }
}
