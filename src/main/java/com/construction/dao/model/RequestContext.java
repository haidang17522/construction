package com.construction.dao.model;

import lombok.Data;

/**
 * RequestContext entity to hold request metadata
 */
@Data
public class RequestContext {
    private String deviceId;
    private String deviceName;
    private String channel;
    private String clientIp;
    private String userAgent;
    private String version;
    private String acceptLanguage;
    private String requestId;
}
