package com.construction.constant;

public enum MissingConfigType {
    SCOPE("version.publish.missingConfig.scope"),
    RESOURCE("version.publish.missingConfig.resource"),
    PURPOSE("version.publish.missingConfig.purpose"),
    CONSENT_LETTER("version.publish.missingConfig.consentLetter");

    private final String i18nKey;

    MissingConfigType(String i18nKey) {
        this.i18nKey = i18nKey;
    }

    public String getI18nKey() {
        return i18nKey;
    }

}
