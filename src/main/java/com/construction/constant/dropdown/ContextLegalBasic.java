package com.construction.constant.dropdown;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum ContextLegalBasic implements BaseEnum {
    INTERNAL("INTERNAL"),
    EXTERNAL("EXTERNAL");

    private final String key;

    public static ContextLegalBasic findByKey(String key) {
        return Arrays.stream(ContextLegalBasic.values()).filter(x -> x.getKey().equals(key)).findFirst().orElse(null);
    }
}
