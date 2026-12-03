package com.construction.constant.dropdown;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum AuthMethodLevel implements BaseEnum {
    LOW("LOW"),
    MEDIUM("MEDIUM"),
    HIGH("HIGH"),
    VERY_HIGH("VERY_HIGH");

    private final String key;

    public static AuthMethodLevel findByKey(String key) {
        return Arrays.stream(AuthMethodLevel.values()).filter(x -> x.getKey().equals(key)).findFirst().orElse(null);
    }
}
