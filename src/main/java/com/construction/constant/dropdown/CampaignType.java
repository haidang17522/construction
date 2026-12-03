package com.construction.constant.dropdown;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum CampaignType implements BaseEnum {
    RECOLLECT_CONSENT_LETTER("RECOLLECT_CONSENT_LETTER"),
    RECOLLECT_CONSENT("RECOLLECT_CONSENT");

    private final String key;

    public static CampaignType findByKey(String key) {
        return Arrays.stream(CampaignType.values())
                .filter(x -> x.getKey().equals(key))
                .findFirst()
                .orElse(null);
    }
}
