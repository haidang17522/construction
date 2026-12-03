package com.construction.constant;

import com.construction.exception.BusinessException;
import com.construction.utils.TraceUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;

@AllArgsConstructor
@Getter
@Slf4j
public enum ConsentChannelEnum {
    COUNTER("COUNTER", "Kênh Quầy"),
    ONLINE("ONLINE", "Kênh Online"),
    WEBSITE("WEBSITE", "Kênh Website"),
    EMPLOYEE("EMPLOYEE", "Kênh nhân sự"),
    RECRUITMENT("RECRUITMENT", "Kênh tuyển dụng"),
    OPEN_BANKING("OPEN_BANKING", "Kênh Open Banking");

    private final String code;
    private final String description;

    public static ConsentChannelEnum fromCode(String code) {
        return Arrays.stream(values())
                .filter(channel -> channel.code.equals(code))
                .findFirst()
                .orElseThrow(() -> {
                    log.error("[{}]>>> ConsentChannel not found for code: {}", TraceUtil.getRequestId(), code);
                    return new BusinessException(ErrorCode.CMN_NOT_FOUND_DATA);
                });
    }

}
