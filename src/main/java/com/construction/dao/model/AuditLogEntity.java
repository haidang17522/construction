package com.construction.dao.model;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLogEntity {

    private Long id;
    private Long auditId;
    private String entityId;
    private String entityName;

    public AuditLogEntity(String entityId, String entityName) {
        this.entityId = entityId;
        this.entityName = entityName;
    }
}
