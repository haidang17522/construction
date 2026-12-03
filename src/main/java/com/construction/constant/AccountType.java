package com.construction.constant;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum AccountType {
    OWNER("OWNER"),
    MEMBER("MEMBER");

    private final String key;

    public String getKey() {
        return key;
    }

    public static AccountType findByKey(String key) {
        if (key == null) {
            return null;
        }

        return Arrays.stream(AccountType.values())
                .filter(x -> x.getKey().equals(key))
                .findFirst()
                .orElse(null);
    }
}
