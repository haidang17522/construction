package com.construction.service.error;

import com.construction.dao.model.ErrorDefinition;

import java.util.List;
import java.util.Map;


public interface ErrorDefinitionService {

    /**
     * Get all business error definitions (with localized messages)
     */
    List<ErrorDefinition> getAllErrorDefinitions();

    /**
     * Get a specific error definition by code and optional language
     *
     * @param errorCode business error code (e.g., "BIZ-001")
     * @param language  optional language code (e.g., "EN", "VI")
     * @return ErrorDefinitionDTO or null if not found
     */
    ErrorDefinition getErrorDefinition(String errorCode, String language);

    /**
     * Get all business error definitions (with localized messages)
     */
    List<ErrorDefinition> getAllErrorDefinitionsByCondition(Map<String, Object> condition);
}
