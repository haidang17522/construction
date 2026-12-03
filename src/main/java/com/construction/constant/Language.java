package com.construction.constant;

import lombok.Getter;

@Getter
public enum Language {
    VI("vi"),
    EN("en");

    private final String code;

    Language(String code) {
        this.code = code;
    }

    public static boolean isSupported(String code) {
        for (Language language : values()) {
            if (language.code.equals(code)) {
                return true;
            }
        }
        return false;
    }
}
