package com.construction.constant.dropdown;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ConsentRiskType implements BaseEnum {
    REVOKED_IMMEDIATE("REVOKED_IMMEDIATE"),
    EXPIRING_SOON("EXPIRING_SOON"),
    OVERDUE_RECONSENT("OVERDUE_RECONSENT");

    private final String key;
}
