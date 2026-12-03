package com.construction.service.error.impl;

import com.construction.dao.mapper.ErrorDefinitionMapper;
import com.construction.dao.model.ErrorDefinition;
import com.construction.service.error.ErrorDefinitionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;


@Service
@Transactional(readOnly = true)
public class ErrorDefinitionServiceImpl implements ErrorDefinitionService {

    private static final Logger log = LoggerFactory.getLogger(ErrorDefinitionServiceImpl.class);

    private final ErrorDefinitionMapper errorDefinitionMapper;

    public ErrorDefinitionServiceImpl(ErrorDefinitionMapper errorDefinitionMapper) {
        this.errorDefinitionMapper = errorDefinitionMapper;
    }

    /**
     * Retrieves all error definitions available in the system.
     * Useful for initializing local error caches or administrative exports.
     *
     * @return A {@link List} of all {@link ErrorDefinition} records.
     */
    @Override
    public List<ErrorDefinition> getAllErrorDefinitions() {
        log.debug("Fetching all error definitions from database...");
        List<ErrorDefinition> result = errorDefinitionMapper.findAllErrorDefinitions();
        log.debug("Fetched {} error definitions", result.size());
        return result;
    }

    /**
     * Retrieves a specific error definition based on its unique code and the target language.
     *
     * @param errorCode The unique business error code (e.g., "USER_NOT_FOUND").
     * @param language  The target language code (e.g., "vi", "en").
     * @return The matching {@link ErrorDefinition} object, or null if no record is found.
     */
    @Override
    public ErrorDefinition getErrorDefinition(String errorCode, String language) {
        log.debug("Fetching error definition for code={}, language={}", errorCode, language);
        ErrorDefinition result =
                errorDefinitionMapper.findErrorDefinitionByCodeAndLang(errorCode, language);
        if (result == null) {
            log.warn("No error definition found for code={}, language={}", errorCode, language);
        }
        return result;
    }

    /**
     * Searches for error definitions based on dynamic filtering criteria.
     *
     * @param condition A {@link Map} containing search parameters (e.g., status, module).
     * @return A {@link List} of {@link ErrorDefinition} records matching the conditions.
     */
    @Override
    public List<ErrorDefinition> getAllErrorDefinitionsByCondition(Map<String, Object> condition) {
        List<ErrorDefinition> result =
                errorDefinitionMapper.getAllErrorDefinitionsByCondition(condition);
        return result;
    }
}
