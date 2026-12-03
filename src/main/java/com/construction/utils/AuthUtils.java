package com.construction.utils;

import com.construction.constant.IErrorCode;
import com.construction.dto.common.CustomUserDetails;
import com.construction.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Collections;
import java.util.List;

@Slf4j
public class AuthUtils {
    /**
     * Retrieves the current {@link Authentication} object from the Security Context.
     *
     * @return The Authentication object, or null if no user is authenticated.
     */
    public static Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    /**
     * Extracts the username of the currently logged-in user.
     * Useful for auditing, logging, or filtering data based on ownership.
     *
     * @return The username as a String, or null if the security context is empty or an error occurs.
     */
    public static String getUsername() {
        try {
            Authentication authentication = AuthUtils.getAuthentication();
            if (authentication != null) {
                return authentication.getName();
            }
        } catch (Exception e) {
            log.error(">>> Authentication.getAuthentication() Not authentication: {}", e.getMessage(), e);
        }
        return null;
    }

    /**
     * Extracts the userId of the currently logged-in user.
     * Useful for auditing, logging, or filtering data based on ownership.
     *
     * @return The userId as a Long, or null if the security context is empty or an error occurs.
     */
    public static Long getUserId() {
        try {
            Authentication authentication = AuthUtils.getAuthentication();
            if (authentication.getPrincipal() instanceof CustomUserDetails userDetails) {
                return userDetails.getUserId();
            }
            log.warn(">>> Authentication principal is not of type CustomUserDetails: {}", authentication.getPrincipal().getClass());
        } catch (Exception e) {
            log.warn(">>> Authentication.getUserId() Not authentication: {}", e.getMessage());
        }
        return null;
    }

    public static void validCurrentUser(IErrorCode code) {
        if (AuthUtils.getUserId() == null) {
            throw new BusinessException(code);
        }
    }
    /**
     * Extracts the roles of the currently logged-in user.
     * Useful for auditing, logging, or filtering data based on ownership.
     *
     * @return The userId as a Long, or null if the security context is empty or an error occurs.
     */
    public static List<String> getUserRoles() {
        try {
            return AuthUtils.getAuthentication().getAuthorities()
                    .stream()
                    .map(GrantedAuthority::getAuthority)
                    .map(role -> role.replaceFirst("^ROLE_", ""))
                    .toList();
        } catch (Exception e) {
            log.error(">>> Authentication.getUserRoles() Not authentication: {}", e.getMessage(), e);
        }
        return Collections.emptyList();
    }
}
