package com.construction.constant.dropdown;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum OpenBankingApproveRequestType implements BaseEnum {
    CREATE_PARTNER("create_partner"),
    CREATE_SUBSCRIPTION("create_subscription"),
    ;

    private final String key;

    public static OpenBankingApproveRequestType findByKey(String key) {
        return Arrays.stream(OpenBankingApproveRequestType.values()).filter(x -> x.getKey().equals(key)).findFirst().orElse(null);
    }
}
