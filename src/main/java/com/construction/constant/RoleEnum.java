package com.construction.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

@AllArgsConstructor
@Getter
@Slf4j
public enum RoleEnum {
    ADMIN("ADMN", "Admin"),
    TELLER("TELL", "Teller"),
    GDV("GDV", "GDV"),
    KSV("KSV", "KSV"),
    CHECKER("CHECKER", "CHECKER"),
    OTHER("OTHR", "Other");

    private final String code;
    private final String name;

    public static RoleEnum fromCode(String code) {
        for (RoleEnum role : RoleEnum.values()) {
            if (role.getCode().equals(code)) {
                return role;
            }
        }

        log.info("Unknown role from core: {}, mapping default to OTHER", code);
        return OTHER;
    }
}
