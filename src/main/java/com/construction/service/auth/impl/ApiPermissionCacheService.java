package com.construction.service.auth.impl;

import com.construction.dao.mapper.ApiPermissionMapper;
import com.construction.dao.model.ApiInfo;
import com.construction.dao.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ApiPermissionCacheService {
    private final ApiPermissionMapper apiPermissionMapper;

    /**
     * Retrieves and caches the set of API signatures (permissions) granted to a specific user.
     * The cache is indexed by the username to ensure fast lookup during authorization checks.
     *
     * @param username The unique username of the account.
     * @param roles    The user's role.
     * @return A {@link Set} of granted API signatures (e.g., "GET:/api/v1/users/**").
     */
    @Cacheable(value = "userPermissions", key = "#username")
    public List<ApiInfo> getUserPermissions(String username, List<String> roles) {
        return apiPermissionMapper.findGrantedApiSignaturesByRole(roles);
    }

    /**
     * Retrieves and caches the list of system users used internally by the application.
     * This data is typically used for authentication/authorization checks.
     * The result is cached under the {@code systemUsers} cache region
     *
     * @return A {@link List} of {@link User} representing all configured system users.
     */
    @Cacheable(value = "systemUsers")
    public List<User> getSystemUser() {
        return apiPermissionMapper.findAllSystemUser();
    }
}
