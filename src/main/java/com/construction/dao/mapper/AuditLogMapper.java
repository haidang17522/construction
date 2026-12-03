package com.construction.dao.mapper;

import com.construction.dao.model.AuditLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface AuditLogMapper {
    int insert(AuditLog auditLog);
    AuditLog findByParams(@Param("params") Map<String, Object> params);

    List<AuditLog> search(@Param("params") Map<String, Object> params);

    AuditLog findById(@Param("id") Long id);

    AuditLog findByAuditId(@Param("id") Long id);

    boolean isLastActionLogout(@Param("userId") Long userId);

    void updateLastestByEntityId(@Param("params") Map<String, Object> params);

    AuditLog findLatestByEntityId(@Param("params") Map<String, Object> params);

}
