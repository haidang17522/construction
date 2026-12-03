package com.construction.dao.mapper;

import com.construction.dao.model.SystemParam;
import com.construction.dao.model.SystemParamDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface SystemParamMapper {
    SystemParam findByKey(@Param("key") String key);

    List<SystemParamDetail> findByParentKey(@Param("key") String key);

    List<SystemParamDetail> findSysDetail(@Param("params") Map<String, Object> params);

    String findValueByKey(@Param("key") String key);

    List<SystemParam> findAll();

    void insert(SystemParam param);

    void update(SystemParam param);

    void delete(@Param("key") String key);

    boolean existsSecretParam(@Param("clientId") String clientId, @Param("secret") String secret,
                              @Param("status") String status, @Param("type") String type);
    String findValueByKeyAndParentKey(@Param("key") String key, @Param("parentKey")String parentKey);
}
