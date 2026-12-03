package com.construction.dao.mapper;

import com.construction.dao.model.AuditLogEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface AuditLogEntityMapper {

    int insert(AuditLogEntity entity);

    int insertBatch(@Param("list") List<AuditLogEntity> list);

    List<AuditLogEntity> findByParams(Map<String, Object> params);

    List<AuditLogEntity> findByAuditLogId(@Param("auditLogId") Long auditLogId);
}
