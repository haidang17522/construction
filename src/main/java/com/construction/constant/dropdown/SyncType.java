package com.construction.constant.dropdown;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum SyncType implements BaseEnum {
    CONSENT("CONSENT"),
    APPLICATION("APPLICATION"),
    AUDIT("AUDIT"),
    MDA("MDA")
    ;

    private final String key;
}
