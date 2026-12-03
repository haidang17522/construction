package com.construction.service.auth.impl;

import com.construction.dao.model.ApiInfo;
import com.construction.dao.model.User;
import com.construction.service.auth.ApiPermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ApiPermissionServiceImpl implements ApiPermissionService {

    private final ApiPermissionCacheService apiPermissionCacheService;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    /**
     * Validates if a user has been granted access to a specific API resource.
     * Matches the user's permission signatures (METHOD:PATH) against the current request.
     *
     * @param username    The identity of the user.
     * @param httpMethod  The HTTP method of the current request.
     * @param requestPath The URI path of the current request.
     * @return true if the user has a matching granted signature; false otherwise.
     */
    @Override
    public boolean hasAccess(String username, List<String> roles, String httpMethod, String requestPath) {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(httpMethod) || !StringUtils.hasText(
                requestPath)) {
            return false;
        }

        List<ApiInfo> grantedSignatures = apiPermissionCacheService.getUserPermissions(username, roles);
        String normalizedMethod = httpMethod.toUpperCase();
        for (ApiInfo signature : grantedSignatures) {
            String antPattern = toAntPattern(signature.getPath());
            if (normalizedMethod.equals(signature.getMethod()) && pathMatcher.match(antPattern, requestPath)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean checkSystemUser(String username) {
        List<User> systemUsers = apiPermissionCacheService.getSystemUser();

        for (User user : systemUsers) {
            if (user.getUsername().equals(username)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Converts database-style path variables (e.g., /users/{id})
     * into Ant-style patterns (e.g., /users/*) for the path matcher.
     *
     * @param dbPathTemplate The template string from the database.
     * @return An Ant-compatible path pattern.
     */
    private String toAntPattern(String dbPathTemplate) {
        return dbPathTemplate.replaceAll("\\{[^/]+}", "*");
    }
}
