package com.construction.service.systemparam.impl;

import com.construction.constant.AppConstants;
import com.construction.constant.ErrorCode;
import com.construction.constant.SystemParamKeys;
import com.construction.dao.mapper.SystemParamMapper;
import com.construction.dao.model.SystemParam;
import com.construction.dao.model.SystemParamDetail;
import com.construction.exception.BusinessException;
import com.construction.service.systemparam.SystemParamService;
import com.construction.utils.TraceUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class SystemParamServiceImpl implements SystemParamService {

    private final SystemParamMapper mapper;

    /**
     * Retrieves a system parameter object based on its unique business key.
     *
     * @param key The unique string identifier (e.g., "PAGE_SIZE_DEFAULT").
     * @return The {@link SystemParam} object.
     */
    @Override
    public SystemParam getByKey(String key) {
        return Optional.ofNullable(mapper.findByKey(key))
                .orElseThrow(() -> {
                    log.error(">> getByKey() Error System parameter not found: key={}", key);
                    return new BusinessException(ErrorCode.CMN_INVALID_PARAM);
                });
    }

    @Override
    public List<SystemParamDetail> findByParentKey(String key) {
        return mapper.findByParentKey(key);
    }

    @Override
    public SystemParamDetail findSysDetailByKey(String key) {
        Map<String, Object> map = new HashMap<>();
        map.put("key", key);
        List<SystemParamDetail> details = findSysDetail(map);
        if (CollectionUtils.isEmpty(details)) {
            log.error(">> findSysDetailByKey() Error System parameter not found: key={}", key);
            throw  new BusinessException(ErrorCode.CMN_INVALID_PARAM);
        }
        if (details.size() > 1) {
            log.error(">> findSysDetailByKey() Error System parameter multiple value: key={}", key);
            throw  new BusinessException(ErrorCode.CMN_INVALID_PARAM);
        }
        return details.get(0);
    }

    @Override
    public List<SystemParamDetail> findSysDetail(Map<String, Object> params) {
        return mapper.findSysDetail(params);
    }

    @Override
    public Integer getMaxQueryRangeInMonths() {
        try {
            SystemParam systemParam = this.getByKey(SystemParamKeys.CONSENT_FILTER_MAX_MONTHS);
            return systemParam != null ? Integer.parseInt(systemParam.getValue()) : AppConstants.MAX_EXPORT_QUERY_RANGE_IN_MONTHS;
        }catch (Exception e){
            log.error("[{}]>>> Error getMaxExportQueryRangeInMonths Using default value for max export query range in months", TraceUtil.getRequestId(), e);
            return AppConstants.MAX_EXPORT_QUERY_RANGE_IN_MONTHS;
        }
    }

    /**
     * Fetches the string value of a parameter directly and caches the result.
     * This is optimized for frequent lookups during runtime.
     *
     * @param key The unique key of the parameter.
     * @return The value of the parameter as a String.
     */
    @Override
    @Cacheable(value = "systemParam", key = "#key")
    public String getValueByKey(String key) {
        return Optional.ofNullable(mapper.findValueByKey(key))
                .orElseThrow(() -> {
                    log.error(">> Error System parameter not found: key={}", key);
                    return new BusinessException(ErrorCode.CMN_INVALID_PARAM);
                });
    }

    /**
     * Returns a complete list of all system parameters.
     *
     * @return A {@link List} of {@link SystemParam}.
     */
    @Override
    public List<SystemParam> getAll() {
        return mapper.findAll();
    }

    /**
     * Creates and persists a new system parameter record.
     *
     * @param param The parameter entity to insert.
     */
    @Override
    public void create(SystemParam param) {
        mapper.insert(param);
    }

    /**
     * Updates an existing system parameter record in the database.
     *
     * @param param The parameter entity with updated values.
     */
    @Override
    @CacheEvict(value = "systemParam", key = "#param.key")
    public void update(SystemParam param) {
        mapper.update(param);
    }

    /**
     * Removes a system parameter from the database by its key.
     *
     * @param key The key of the record to delete.
     */
    @Override
    @CacheEvict(value = "systemParam", key = "#key")
    public void delete(String key) {
        mapper.delete(key);
    }

    /**
     * Validates the existence of a secret parameter based on client credentials and status.
     * Typically used for third-party application authentication or API keys.
     *
     * @param clientId The unique client identifier.
     * @param secret   The encrypted or raw secret value.
     * @param status   The required status of the parameter (e.g., "ACTV").
     * @param type     The specific type categorization for the secret.
     * @return true if a matching active secret exists; false otherwise.
     */
    @Override
    public boolean checkSecretParam(String clientId, String secret, String status, String type) {
        return mapper.existsSecretParam(clientId, secret, status, type);
    }

    @Override
    public int getBatchSize() {
        int batchSize = AppConstants.BATCH_SIZE;

        try {
            batchSize = Integer.parseInt(this.getByKey(SystemParamKeys.BATCH_SIZE).getValue());
        } catch (Exception e) {
            log.error("Khong the lay system_param key = BATCH_SIZE, dung constant mac dinh", e);
        }
        return batchSize;
    }

    @Override
    public String findValueByKeyAndParentKey(String key, String parentKey) {
        return mapper.findValueByKeyAndParentKey(key,parentKey );
    }

}
