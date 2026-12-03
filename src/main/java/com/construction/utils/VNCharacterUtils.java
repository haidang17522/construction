package com.construction.utils;

import java.text.Normalizer;

public class VNCharacterUtils {

    /**
     * Removes all Vietnamese accents from a string and converts special characters
     * like 'đ' to 'd'.
     * <p>
     * <b>Process:</b>
     * 1. Uses Unicode Normalization Form D (NFD) to separate accents from base characters.
     * 2. Uses Regex to strip out all combining marks (accents).
     * 3. Manually replaces Vietnamese-specific letters that aren't handled by standard normalization.
     * </p>
     * * @param s The source string containing Vietnamese characters.
     *
     * @return The normalized string without accents, or null if input is null.
     */
    public static String removeAccent(String s) {
        if (s == null)
            return null;
        // Normalize to decomposed form
        String temp = Normalizer.normalize(s, Normalizer.Form.NFD);
        // Remove all combining marks (accents)
        temp = temp.replaceAll("\\p{M}+", "");
        // Handle Vietnamese special characters
        temp = temp.replace('đ', 'd').replace('Đ', 'D');
        return temp;
    }

}
