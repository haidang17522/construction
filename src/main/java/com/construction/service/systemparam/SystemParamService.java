package com.construction.service.systemparam;
import com.construction.dao.model.SystemParam;
import com.construction.dao.model.SystemParamDetail;

import java.util.List;
import java.util.Map;

public interface SystemParamService {

    SystemParam getByKey(String key);

    List<SystemParamDetail> findByParentKey(String key);

    SystemParamDetail findSysDetailByKey(String key);

    List<SystemParamDetail> findSysDetail(Map<String, Object> params);

    Integer getMaxQueryRangeInMonths();

    String getValueByKey(String key);

    List<SystemParam> getAll();

    void create(SystemParam param);

    void update(SystemParam param);

    void delete(String key);

    boolean checkSecretParam(String clientId, String secret, String status, String type);

    int getBatchSize();

    String findValueByKeyAndParentKey(String key, String parentKey);
}
