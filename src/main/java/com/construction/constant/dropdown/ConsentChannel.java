package com.construction.constant.dropdown;

import com.construction.constant.AppInstanceConstant;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum ConsentChannel implements BaseEnum, InstanceSensitiveEnum {
    COUNTER("COUNTER"),
    ONLINE("ONLINE"),
    WEBSITE("WEBSITE"),
    EMPLOYEE("EMPLOYEE"),
    RECRUITMENT("RECRUITMENT"),
    OPEN_BANKING("OPEN_BANKING");

    private final String key;

    @Override
    public boolean isAllowedFor(String instanceCode) {
        if (AppInstanceConstant.INSTANCE_VKEY.equalsIgnoreCase(instanceCode)) {
            return this == OPEN_BANKING;
        }
        return true;
    }

    public static ConsentChannel findByKey(String key) {
        return Arrays.stream(ConsentChannel.values()).filter(x -> x.getKey().equals(key)).findFirst().orElse(null);
    }
}
