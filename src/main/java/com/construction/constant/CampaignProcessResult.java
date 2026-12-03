package com.construction.constant;

import lombok.Getter;

import java.util.Arrays;
import java.util.List;

@Getter
public enum CampaignProcessResult {
    PILOT_FAIL(
            List.of(
                    MgmtErrorCode.CAMPAIGN_PILOT_FAIL,
                    MgmtErrorCode.CAMPAIGN_PILOT_START_FAILED
            )
    ),

    GO_LIVE_FAIL(
            List.of(
                    MgmtErrorCode.CAMPAIGN_GO_LIVE_FAIL,
                    MgmtErrorCode.CAMPAIGN_GO_LIVE_START_FAILED
            )
    ),

    PILOT_WITH_EX(
            List.of(
                    MgmtErrorCode.CAMPAIGN_PILOT_WITH_EX
            )
    ),

    GO_LIVE_WITH_EX(
            List.of(
                    MgmtErrorCode.CAMPAIGN_GO_LIVE_WITH_EX
            )
    ),

    PILOT_SUCC(
            List.of(
                    MgmtErrorCode.CAMPAIGN_PILOT_SUCC
            )
    ),

    GO_LIVE_SUCC(
            List.of(MgmtErrorCode.CAMPAIGN_GO_LIVE_SUCC)
    ),

    PILOT_RUNNING(
            List.of(
                    MgmtErrorCode.CAMPAIGN_PILOT_RUNNING
            )
    ),

    GO_LIVE_RUNNING(
            List.of(
                    MgmtErrorCode.CAMPAIGN_GO_LIVE_RUNNING
            )
    )
    ;

    private final List<MgmtErrorCode> errorCodes;

    CampaignProcessResult(List<MgmtErrorCode> errorCodes) {
        this.errorCodes = errorCodes;
    }

    public static CampaignProcessResult fromCode(String code) {
        return Arrays.stream(values())
                .filter(result -> result.errorCodes.stream().anyMatch(errorCode -> errorCode.getCode().equals(code)))
                .findFirst()
                .orElse(null);
    }
}
