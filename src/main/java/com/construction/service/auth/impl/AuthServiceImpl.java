package com.construction.service.auth.impl;

import com.construction.config.properties.JwtProperties;
import com.construction.constant.*;
import com.construction.constant.status.BaseStatus;
import com.construction.dao.mapper.PermissionMapper;
import com.construction.dao.mapper.ResourcePermissionMapper;
import com.construction.dao.model.*;
import com.construction.dto.common.ApiResponse;
import com.construction.dto.request.auth.EncryptPasswordRequest;
import com.construction.dto.request.auth.LoginRequest;
import com.construction.dto.request.auth.LogoutRequest;
import com.construction.dto.request.auth.RefreshTokenRequest;
import com.construction.dto.response.MenuResponse;
import com.construction.dto.response.RoleResponse;
import com.construction.dto.response.UserLoginResponse;
import com.construction.dto.response.auth.JwtResponse;
import com.construction.dto.response.auth.TokenPayload;
import com.construction.dto.response.oauth.EncryptPasswordResponse;
import com.construction.dto.response.permissions.PermissionActionResponse;
import com.construction.exception.BusinessException;
import com.construction.exception.LoginFailedException;
import com.construction.info.ResourcePermissionInfo;
import com.construction.service.auth.AuthCookieService;
import com.construction.service.auth.AuthRefreshTokenHistoryService;
import com.construction.service.auth.AuthRevokedTokenService;
import com.construction.service.auth.AuthService;
import com.construction.service.roleresource.RoleResourceService;
import com.construction.service.rsa.RSAService;
import com.construction.service.systemparam.SystemParamService;
import com.construction.service.user.UserService;
import com.construction.service.user.impl.UserContextAppServiceImpl;
import com.construction.transformation.RoleMapperStruct;
import com.construction.transformation.RoleResourceMapperStruct;
import com.construction.utils.DateTimeUtil;
import com.construction.utils.JwtUtil;
import com.construction.utils.MenuUtils;
import com.construction.utils.TraceUtil;
import io.jsonwebtoken.Claims;
import io.micrometer.common.util.StringUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final JwtUtil jwtUtil;
    private final UserService userService;
    private final ResourcePermissionMapper resourcePermissionMapper;
    private final JwtProperties jwtProperties;
    private final PasswordEncoder passwordEncoder;
    private final RoleResourceService roleResourceService;
    private final RSAService rsaService;
    private final SystemParamService systemParamService;
    private final RoleResourceMapperStruct roleResourceMapperStruct;
    private final UserContextAppServiceImpl userContextAppServiceImpl;
    private final RoleMapperStruct roleMapperStruct;
    private final AuthRevokedTokenService authRevokedTokenService;
    private final AuthRefreshTokenHistoryService authRefreshTokenHistoryService;
    private final PermissionMapper permissionMapper;
    private final AuthCookieService authCookieService;
    private final HttpServletResponse httpResponse;


    @Override
    public ApiResponse<JwtResponse> login(LoginRequest request) throws BusinessException {
        String decryptedPassword;
        try {
            decryptedPassword = rsaService.decrypt(request.getPassword());
        }
        catch (BusinessException ex) {
            throw new BusinessException(ErrorCode.AUTH_LOGIN_FAILED);
        }

        User user = userService.getUserForLogin(request.getUsername());

        validateUserStatus(user);

        ApiResponse<JwtResponse> apiResponse = authenticateLocalUser(user, decryptedPassword);

        authCookieService.writeTokenCookies(apiResponse.getData(), httpResponse);
        return apiResponse;
    }

    /**
     * Authenticates user against encoded password and checks password expiration states.
     */
    private ApiResponse<JwtResponse> authenticateLocalUser(User user, String decryptedPassword) {

        if (!passwordEncoder.matches(decryptedPassword, user.getPassword())) {
            handleLoginFailCount(user);
            return null;
        }
        return buildJwtResponse(user);
    }

    /**
     * Increments login failure count and locks the user if the threshold is exceeded.
     */
    public void handleLoginFailCount(User user) {
        SystemParam passwordRetryParam = systemParamService.getByKey(SystemParamKeys.PASSWORD_RETRY_LIMIT);
        assert passwordRetryParam != null;
        assert StringUtils.isNotBlank(passwordRetryParam.getValue());
        try {
            int passwordRetryLimit = Integer.parseInt(passwordRetryParam.getValue());
            int currentRetryLimit = Objects.requireNonNullElse(user.getLoginFailure(), 0);
            currentRetryLimit++;
            if (currentRetryLimit < passwordRetryLimit) {
                userService.updateLoginFailure(user.getId(), currentRetryLimit);
                throw new BusinessException(ErrorCode.AUTH_LOGIN_FAILED);
            } else {
                userService.lockUserForLoginFailure(user.getId(), currentRetryLimit);
                throw new BusinessException(ErrorCode.AUTH_USER_LOCKED);
            }
        } catch (NumberFormatException e) {
            log.error("password retry limit params (key is {}) is not integer: {}",
                    SystemParamKeys.PASSWORD_RETRY_LIMIT, passwordRetryParam.getValue());
            throw new LoginFailedException();
        }
    }

    private void resetLoginFailureCount(User user) {
        userService.resetLoginFailure(user.getId());
    }

    private List<MenuResponse> buildUserModuleTree(List<Role> roles) {
        List<Long> roleIds = roles.stream()
                .map(Role::getId)
                .toList();
        List<RoleResource> resources = roleResourceService.getAvailableResourceByRoles(roleIds);
        List<MenuResponse> menuItems = roleResourceMapperStruct.toMenuResponses(resources);

        // Build action permissions of every module for the role
        Map<Long, List<PermissionActionResponse>> moduleActionMap = permissionMapper
                .findActionsByRoleIds(roleIds)
                .stream()
                .collect(Collectors.groupingBy(
                        ModulePermissionAction::getModuleId,
                        LinkedHashMap::new,
                        Collectors.mapping(roleResourceMapperStruct::toActionResponse, Collectors.toList())
                ));

        menuItems.forEach(menu -> {
            List<PermissionActionResponse> actions = moduleActionMap.get(menu.getModuleId());
            if (isActionBased(actions)) {
                menu.setActions(actions);
            }
        });

        return MenuUtils.getMenuResponses(menuItems);
    }

    /**
     * Generates Access/Refresh tokens and packs all user metadata into the final response.
     */
    @Override
    public ApiResponse<JwtResponse> buildJwtResponse(User user) {

        List<Role> userRoles = user.getRoles() != null ? user.getRoles() : Collections.emptyList();
        List<String> roleCodes = userRoles.stream().map(Role::getCode).toList();
        resetLoginFailureCount(user);

        boolean isSystemRole = roleCodes.contains(AppConstants.USERNAME_SYSTEM);
        if (!isSystemRole) {
            List<String> oldTokenJtis = authRefreshTokenHistoryService.findActiveTokenJtisByUserId(user.getId());
            authRevokedTokenService.bulkRevokeFromHistory(user.getId());
            authRefreshTokenHistoryService.bulkRevokeByUserId(user.getId());
        }

        String tokenId  = UUID.randomUUID().toString();

        String newRefreshToken = jwtUtil.generateRefreshToken(tokenId, user.getUsername(), user.getId());
        String newAccessToken = jwtUtil.generateAccessToken(tokenId, user.getUsername(), roleCodes, user.getId(), user.getTokenVersion());
        return getJwtResponseApiResponse(user, tokenId, newAccessToken, newRefreshToken);
    }

    @Override
    public ApiResponse<JwtResponse> buildJwtResponse(User user, Map<String, Object> claims) {
        List<Role> userRoles = user.getRoles() != null ? user.getRoles() : Collections.emptyList();
        List<String> roleCodes = userRoles.stream().map(Role::getCode).toList();
        resetLoginFailureCount(user);

        boolean isSystemRole = roleCodes.contains(AppConstants.USERNAME_SYSTEM);
        if (!isSystemRole) {
            List<String> oldTokenJtis = authRefreshTokenHistoryService.findActiveTokenJtisByUserId(user.getId());
            authRevokedTokenService.bulkRevokeFromHistory(user.getId());
            authRefreshTokenHistoryService.bulkRevokeByUserId(user.getId());
        }

        if (claims == null) {
            claims = new HashMap<>();
        }
        String tokenId  = UUID.randomUUID().toString();
        claims.put("userId", user.getId());

        String newRefreshToken = jwtUtil.generateRefresh(tokenId, user.getUsername(), claims);
        claims.put("roles", roleCodes);
        claims.put("tokenVersion", user.getTokenVersion());

        String newAccessToken = jwtUtil.generateToken(tokenId, user.getUsername(), claims);
        return getJwtResponseApiResponse(user, tokenId, newAccessToken, newRefreshToken);
    }

    private @NonNull ApiResponse<JwtResponse> getJwtResponseApiResponse(User user,
                                                                        String jti,
                                                                        String newAccessToken,
                                                                        String newRefreshToken) {
        Timestamp accessTokenExpired = DateTimeUtil.getTimestampPlusMilliSeconds(jwtProperties.getExpiration());
        JwtResponse response = new JwtResponse(
                jti,
                AppConstants.TOKEN_TYPE_BEARER,
                newAccessToken,
                newRefreshToken,
                accessTokenExpired,
                user.getFullName()
        );
        response.setShowVersionDropdown(hasMasterDataAccess(user.getUsername()));
        TokenPayload tokenPayload = extractPayload(newRefreshToken);
        authRefreshTokenHistoryService.insert(tokenPayload, false, false);
        return ApiResponse.successFromDB(ErrorCode.AUTH_LOGIN_SUCCESS, response);
    }

    private boolean hasMasterDataAccess(String username) {
        return permissionMapper.existsUserPermissionForModuleTree(
                username,
                MgmtConstants.SUB_MODULE_MASTERDATA
        );
    }

    /**
     * Invalidates current session and generates a fresh pair of JWT tokens.
     */
    @Override
    public JwtResponse refreshToken(RefreshTokenRequest tokenRequest, String accessToken, HttpServletRequest httpRequest) {
        String refreshToken = tokenRequest.getRefreshToken();
        log.info("[{}]>>> AuthServiceImpl.refreshToken()  Start refresh token process", TraceUtil.getRequestId());
        Claims claimsBody = jwtUtil.getClaims(refreshToken);

        Claims claimsToken = jwtUtil.getClaimsIgnoreExpired(accessToken);
        Long tokenVersion = claimsToken.get("tokenVersion", Long.class);
        TokenPayload accessTokenPayload = extractPayloadIgnoreExpired(accessToken);

        log.info("[{}]>>> AuthServiceImpl.refreshToken() check ExpiredAt", TraceUtil.getRequestId());
        if (accessTokenPayload.getExpiredAt().isAfter(LocalDateTime.now())) {
            authRevokedTokenService.insert(accessTokenPayload);
        }

        log.info("[{}]>>> AuthServiceImpl.refreshToken() check equals Jti", TraceUtil.getRequestId());
        if(!claimsBody.getId().equals(accessTokenPayload.getJti())){
            log.error(">> Error Refresh token  does not match access token ");
            throw new BusinessException(ErrorCode.ATH_TOKEN_INVALID);
        }
        String username = claimsBody.getSubject();
        User user = validateAndGetUserForLogin(username);
        List<Role> userRoles = user.getRoles() != null ? user.getRoles() : Collections.emptyList();
        List<String> roles = userRoles.stream().map(Role::getCode).toList();

        Long userId = user.getId();
        Long currentTokenVersion = user.getTokenVersion();

        AuthRefreshTokenHistory existingRefreshToken = authRefreshTokenHistoryService.getByTokenJti(claimsBody.getId());
        if(existingRefreshToken == null){
            throw new BusinessException(ErrorCode.CMN_NOT_FOUND_DATA);
        }else {
            if(!Objects.equals(tokenVersion, currentTokenVersion)){
                log.error("[{}]>>> AuthServiceImpl.refreshToken()  ERROR: token version mismatch", TraceUtil.getRequestId());
                handleRefreshTokenMisMatchToken(existingRefreshToken);
                throw new BusinessException(ErrorCode.AUTH_REFRESH_TOKEN_REVOKED);
            }else if(existingRefreshToken.getIsRevoke()){
                throw new BusinessException(ErrorCode.AUTH_REFRESH_TOKEN_REVOKED);
            }else if(existingRefreshToken.getIsUse()){
                handleRefreshTokenReuse(existingRefreshToken, userId, currentTokenVersion);
                throw new BusinessException(ErrorCode.AUTH_REFRESH_TOKEN_REUSED);
            }
        }
        String tokenId = UUID.randomUUID().toString();
        String newAccessToken = jwtUtil.generateAccessToken(tokenId, username, roles, userId, currentTokenVersion);
        String newRefreshToken = jwtUtil.generateRefreshToken(tokenId,username, userId);

        existingRefreshToken.setIsUse(true);
        existingRefreshToken.setReplacedBy(tokenId);
        existingRefreshToken.setUpdatedAt(LocalDateTime.now());
        authRefreshTokenHistoryService.update(existingRefreshToken);

        TokenPayload tokenPayload = extractPayload(newRefreshToken);
        authRefreshTokenHistoryService.insert(tokenPayload, false, false);

        Timestamp accessTokenExpired = DateTimeUtil.getTimestampPlusMilliSeconds(jwtProperties.getExpiration());
        return new JwtResponse(AppConstants.TOKEN_TYPE_BEARER, newAccessToken, newRefreshToken, accessTokenExpired);
    }

    /**
     * Retrieves fine-grained resource permissions for a specific user.
     */
    @Override
    public List<ResourcePermissionInfo> findPermissionsWithResourceByUsername(String username) {
        if (log.isDebugEnabled()) {
            log.debug("Finding permissions for username: {}", username);
        }

        return resourcePermissionMapper.findPermissionsWithResourceByUsername(username);
    }

    /**
     * Handles user logout by clearing session, security context, and FCM tokens.
     */
    @Override
    public void logout(LogoutRequest logoutRequest, HttpServletRequest request) {
        if (logoutRequest == null) {
            logoutRequest = new LogoutRequest();
        }
        if (logoutRequest.getRefreshToken() == null) {
            logoutRequest.setRefreshToken(authCookieService.getRefreshToken(request));
        }

        String token = authCookieService.getAccessToken(request, jwtUtil);
        TokenPayload tokenPayload = extractPayloadIgnoreExpired(token);
        authRevokedTokenService.insert(tokenPayload);
        revokeRefreshTokenHistory(logoutRequest.getRefreshToken());
        authCookieService.clearTokenCookies(httpResponse);
    }

    @Override
    public List<MenuResponse> getModule() {
      UserLoginResponse user = userContextAppServiceImpl.getUserInfo();
      List<RoleResponse> roles = user.getRoles() != null ? user.getRoles() : Collections.emptyList();

      return buildUserModuleTree(roleMapperStruct.responseToEntityList(roles));
    }

    private boolean isActionBased(List<PermissionActionResponse> actions) {
        if (actions == null || actions.isEmpty()) {
            return false;
        }
        return actions.stream().anyMatch(action -> !PermissionAction.ALL.getCode().equals(action.getActionCode()));
    }

    private void revokeRefreshTokenHistory(String refreshToken) {
        Claims claimsBody = jwtUtil.getClaims(refreshToken);

        AuthRefreshTokenHistory existingRefreshToken = authRefreshTokenHistoryService.getByTokenJti(claimsBody.getId());
        existingRefreshToken.setIsRevoke(true);
        existingRefreshToken.setRevokeAt(LocalDateTime.now());
        existingRefreshToken.setUpdatedAt(LocalDateTime.now());
        authRefreshTokenHistoryService.update(existingRefreshToken);
    }

    @Override
    public TokenPayload extractPayload(String token) {
        Claims claims = jwtUtil.getClaims(token);
        return TokenPayload.builder()
            .jti(claims.getId())
            .userId(claims.get("userId", Long.class))
            .expiredAt(DateTimeUtil.parseLocalDateTime(claims.getExpiration()))
            .build();
    }

    private TokenPayload extractPayloadIgnoreExpired(String token) {
        Claims claims = jwtUtil.getClaimsIgnoreExpired(token);
        return TokenPayload.builder()
                .jti(claims.getId())
                .userId(claims.get("userId", Long.class))
                .expiredAt(DateTimeUtil.parseLocalDateTime(claims.getExpiration()))
                .build();
    }

    private void handleRefreshTokenMisMatchToken(AuthRefreshTokenHistory refreshToken) {
        refreshToken.setIsRevoke(true);
        refreshToken.setRevokeAt(LocalDateTime.now());
        authRefreshTokenHistoryService.update(refreshToken);
    }

    private void handleRefreshTokenReuse(
            AuthRefreshTokenHistory refreshToken,
            Long userId,
            Long currentTokenVersion
    ) {
        handleRefreshTokenMisMatchToken(refreshToken);

        long nextTokenVersion = currentTokenVersion + 1;
        userService.updateTokenVersion(userId, nextTokenVersion);
    }

    private User validateAndGetUserForLogin(String username) {
        User user = userService.getUserForLogin(username);
        validateUserStatus(user);
        return user;
    }

    private void validateUserStatus(User user) {
        if (BaseStatus.FRZU.equals(user.getStatus())) {
            throw new BusinessException(ErrorCode.AUTH_USER_FROZEN);
        }
        if (!BaseStatus.ACTV.equals(user.getStatus())) {
            throw new BusinessException(ErrorCode.AUTH_USER_LOCKED);
        }
    }


    @Override
    public void addBlackListToken(Claims claims, String token) {
        TokenPayload tokenPayload = this.extractPayload(token);
        authRevokedTokenService.insert(tokenPayload);

        AuthRefreshTokenHistory existingRefreshToken = authRefreshTokenHistoryService.getByTokenJti(claims.getId());
        if(existingRefreshToken != null) {
            existingRefreshToken.setIsRevoke(true);
            existingRefreshToken.setRevokeAt(LocalDateTime.now());
            existingRefreshToken.setUpdatedAt(LocalDateTime.now());
            authRefreshTokenHistoryService.update(existingRefreshToken);
        }
    }

    @Override
    public EncryptPasswordResponse encryptPassword(EncryptPasswordRequest request) {
         String encryptPass = rsaService.encrypt(request.getPassword(), request.getPublicKey());
        log.info(encryptPass);
        EncryptPasswordResponse encryptPasswordResponse = new EncryptPasswordResponse();
        encryptPasswordResponse.setPasswordEncrypt(encryptPass);
        return encryptPasswordResponse;
    }
}
