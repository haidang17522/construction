package com.construction.dao.model;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Represents an audit log entry.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    private Long id;
    private String entityName;
    private String entityId;
    private String actionType;
    private String actionTypeName;
    private Long userId;
    private String userName;
    private String requestId;
    private String dataBefore;
    private String dataAfter;
    private String ipAddress;
    private String userAgent;
    private LocalDateTime createdAt;
    private String appModule;
    private String description;
    private String channel;
    private String result;
    private Long parentAuditId;
    private String branchCode;
    private List<AuditLogEntity> auditLogEntities;
    private boolean isShowViewDetail;
}
