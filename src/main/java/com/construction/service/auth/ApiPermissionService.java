package com.construction.service.auth;

import java.util.List;

public interface ApiPermissionService {

    boolean hasAccess(String username, List<String> roles, String httpMethod, String requestPath);

    boolean checkSystemUser(String username);
}
