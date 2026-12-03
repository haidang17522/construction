package com.construction.constant.dropdown;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@RequiredArgsConstructor
@Getter
public enum UserType implements BaseEnum {
    OWNER("owner"), STAFF("staff");
    @JsonValue
    private final String value;

    @JsonCreator
    public static UserType fromValue(String value) {
        return Arrays.stream(values())
                .filter(v -> v.value.equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown ClientType: " + value));
    }

    @Override
    public String getKey() {
        return this.value;
    }
}
