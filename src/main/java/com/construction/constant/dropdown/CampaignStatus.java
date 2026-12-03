package com.construction.constant.dropdown;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.List;

@Getter
@RequiredArgsConstructor
public enum CampaignStatus implements BaseEnum {
    DLTD("DLTD"), // Delete
    DRFT("DRFT"), // Draft
    CP_NEWR("CP_NEWR"), // New (pending approval)
    CP_ACTV("CP_ACTV"), // Approved
    PILR("PILR"), // Pilot Running
    PILC("PILC"), // Pilot Completed
    PILX("PILX"), // Pilot Completed with Exception
    PILF("PILF"), // Pilot Failed
    GLVR("GLVR"), // Go-live Running
    CMPL("CMPL"), // Completed
    CMPX("CMPX"), // Completed with Exception
    GLVF("GLVF"),// Go-live Failed
    CTMD("CTMD"); // Campaign Terminated

    private final String key;


    public static final List<String> ACTIVE_STATUSES = List.of(
            CP_ACTV.getKey(),
            PILR.getKey(),
            PILC.getKey(),
            PILX.getKey(),
            PILF.getKey(),
            GLVR.getKey(),
            CMPL.getKey(),
            CMPX.getKey(),
            GLVF.getKey()
    );

    @JsonValue
    public String getKey() {
        return this.key;
    }

    public static CampaignStatus findByKey(String key) {
        return Arrays.stream(CampaignStatus.values())
                .filter(x -> x.getKey().equals(key))
                .findFirst()
                .orElse(null);
    }
}
