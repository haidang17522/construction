package com.construction.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.List;

@AllArgsConstructor
@Getter
@Slf4j
public enum ServiceNameEnum {
    SENSITIVITY_LEVEL("SENSITIVITY_LEVEL", "sensitivityLevel"),
    DATA_CATEGORY("DATA_CATEGORY", "dataCategory"),
    DATA_ATTRIBUTE("DATA_ATTRIBUTE", "dataAttribute"),
    ATTRIBUTE_GROUP("ATTRIBUTE_GROUP", "attributeGroup"),
    LEGAL_BASIS("LEGAL_BASIS", "legalBasis"),
    DOMAIN("DOMAIN", "domain"),
    RESOURCE("RESOURCE", "consentResource"),
    PURPOSE("PURPOSE", "purpose"),
    SCOPE("SCOPE", "scope"),
    AUTH_METHOD("AUTH_METHOD", "authMethod"),
    CONSENT_LETTER("CONSENT_LETTER", "consentLetter");

    private final String code;
    private final String name;

    public static List<ServiceNameEnum> getAllExceptConsentLetter() {
        return Arrays.stream(values())
                .filter(e -> e != CONSENT_LETTER)
                .toList();
    }
}
