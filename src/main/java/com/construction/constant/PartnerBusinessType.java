package com.construction.constant;

public enum PartnerBusinessType {
    WB("Large corp"),
    SME("Small medium enterprise");

    private final String description;

    PartnerBusinessType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
