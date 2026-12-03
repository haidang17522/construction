package com.construction.service.user.impl;

import com.construction.constant.AppConstants;
import com.construction.constant.ErrorCode;
import com.construction.constant.status.BaseStatus;
import com.construction.dao.mapper.RoleMapper;
import com.construction.dao.mapper.UserMapper;
import com.construction.dao.mapper.UserRoleMapper;
import com.construction.dao.model.*;
import com.construction.delegate.PagingDelegate;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.RelationshipUpdateRoleItem;
import com.construction.dto.request.user.*;
import com.construction.dto.response.UserLoginResponse;
import com.construction.dto.response.UserResponse;
import com.construction.dto.transformation.UserAuthProviderMapperStruct;
import com.construction.dto.transformation.UserMapperStruct;
import com.construction.exception.BusinessException;
import com.construction.exception.FieldValidationException;
import com.construction.exception.LoginFailedException;
import com.construction.service.rsa.RSAService;
import com.construction.service.systemparam.SystemParamService;
import com.construction.service.user.UserService;
import com.construction.utils.*;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.page.PageMethod;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final UserMapperStruct userMapperStruct;
    private final PasswordEncoder passwordEncoder;
    private final RSAService rsaService;
    private final SystemParamService systemParamService;
    private final RoleMapper roleMapper;
    private final UserRoleMapper userRoleMapper;
    private final PagingDelegate pagingDelegate;
    private final UserAuthProviderMapperStruct userAuthProviderMapperStruct;
    private static final int BATCH_SIZE = 999;

    private static final String DEFAULT_ORDER_BY = "u.UPDATED_AT DESC";
    private static final Map<String, String> SORT_FIELD_MAP = Map.ofEntries(
            Map.entry("username", "u.USERNAME"),
            Map.entry("email", "u.EMAIL"),
            Map.entry("status", "u.STATUS"),
            Map.entry("createdAt", "u.CREATED_AT"),
            Map.entry("updatedAt", "u.UPDATED_AT")
    );

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponse, User> listUsers(UserSearchRequest request) {
        boolean hasPageNum = request.getPageNum() != null;
        boolean hasPageSize = request.getPageSize() != null;

        if (hasPageNum != hasPageSize) {
            throw new BusinessException(ErrorCode.CMN_INVALID_PARAM);
        }

        try {
            String orderBy = PagingUtils.buildOrderBy(request.getSort(), DEFAULT_ORDER_BY, SORT_FIELD_MAP);

            if (request.getFocusId() != null && hasPageNum) {
                Map<String, Object> focusParams = new HashMap<>();
                focusParams.put("keyword", request.getKeyword());
                focusParams.put("status", request.getStatus());
                focusParams.put("orgIds", request.getOrgIds());
                focusParams.put("orderBy", orderBy);
                focusParams.put("focusId", HashIdUtil.decode(request.getFocusId()));
                Integer rn = userMapper.findRowNumberOfId(focusParams);
                if (rn != null) {
                    request.setPageNum((int) Math.ceil((double) rn / request.getPageSize()));
                }
            }

            if (hasPageNum) {
                pagingDelegate.startPage(request.getPageNum(), request.getPageSize());
            }

            if (StringUtils.isNotBlank(orderBy)) {
                PageMethod.orderBy(orderBy);
            }

            List<User> users = userMapper.getAllUsers(request.getKeyword(), request.getStatus(), request.getOrgIds());
            if (CollectionUtils.isEmpty(users)) {
                throw new BusinessException(ErrorCode.CMN_NO_RESULT);
            }

            PageInfo<User> pageInfo = null;
            if (hasPageNum) {
                pageInfo = new PageInfo<>(users);
            }

            List<UserResponse> responseList = userMapperStruct.toUserResponse(users);
            PageResponse<UserResponse, User> response = new PageResponse<>();
            response.setList(responseList);
            response.setPageInfo(pageInfo);
            return response;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error while listing users", e);
            throw new BusinessException(ErrorCode.CMN_INTERNAL_ERROR);
        } finally {
            PageMethod.clearPage();
        }
    }

    @Override
    public UserLoginResponse getUserByUsername(String username) {
        User u = Optional.ofNullable(userMapper.findByUsername(username))
                .orElseThrow(() -> new BusinessException(ErrorCode.CMN_NOT_FOUND_DATA));

        return userMapperStruct.toUserLoginResponse(u);
    }

    @Override
    public User getUserForLogin(String username) {
        return Optional.ofNullable(userMapper.findByUsernameForLogin(username))
                .orElseThrow(LoginFailedException::new);
    }

    @Override
    @Cacheable(value = "userInfo", key = "#id", unless = "#result == null")
    public UserResponse getUserById(Long id) {
        User u = Optional.ofNullable(userMapper.findById(id))
                .orElseThrow(() -> new BusinessException(ErrorCode.CMN_NOT_FOUND_DATA));

        return userMapperStruct.toUserResponse(u);
    }

    @Override
    public UserResponse getUserByIdWithOutCache(Long id) {
        User u = Optional.ofNullable(userMapper.findById(id))
                .orElseThrow(() -> new BusinessException(ErrorCode.CMN_NOT_FOUND_DATA));

        return userMapperStruct.toUserResponse(u);
    }

    @Override
    public UserResponse getUserByIdHash(String id) {
        User u = Optional.ofNullable(userMapper.findById(getIdByHash(id)))
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_RESOURCE_NOT_FOUND));

        return userMapperStruct.toUserResponse(u);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createUser(UserCreateRequest request) {
        if (userMapper.existsByParams(param("username", request.getUsername()))) {
            throw new BusinessException(ErrorCode.USER_RESOURCE_USERNAME_EXISTS);
        }

        String normalizedEmail = request.getEmail().toLowerCase().trim();
        if (userMapper.existsByParams(param("email", normalizedEmail))) {
            throw new BusinessException(ErrorCode.USER_RESOURCE_EMAIL_EXISTS);
        }
        User entity = userMapperStruct.toEntity(request);
        entity.setEmail(normalizedEmail);

        boolean isLdap = false;
        List<CreateUserProviderRequest> providers = request.getProviders();
        List<String> rolesRequest = request.getRoles();
        String password = request.getPassword();
        String confirmPassword = request.getConfirmPassword();

        validateUsername(request.getUsername());
        validateMaxSize(rolesRequest, AppConstants.MAX_ROLE_COUNT);
        
        if (!CollectionUtils.isEmpty(providers)) {
            if(StringUtils.isNotBlank(password) || StringUtils.isNotBlank(confirmPassword)){
                throw new BusinessException(ErrorCode.USER_PASSWORD_NOT_ALLOWED);
            }
            validateProviderRequestForCreate(providers);
            isLdap = true;
            password = rsaService.encrypt(UUID.randomUUID().toString().replace("-", "").substring(0, 30));
        }else{
            validatePasswordRequired(password, confirmPassword);
            validateDataPassword(password, confirmPassword);
        }

        Long userId = AuthUtils.getUserId();

        entity.setStatus(BaseStatus.ACTV);
        entity.setCreatedBy(userId);
        entity.setUpdatedBy(userId);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setTokenVersion(0L);
        entity.setIsLdap(isLdap);
        String decryptedPassword = rsaService.decrypt(password);
        entity.setPassword(passwordEncoder.encode(decryptedPassword));

        if (userMapper.insertUser(entity) == 0) {
            throw new BusinessException(ErrorCode.DATABASE_INSERT_FAILED);
        }

        List<Long> roleIds = rolesRequest.stream()
                .filter(StringUtils::isNotBlank)
                .map(this::getIdByHash)
                .toList();

        List<Role> roles = getListRoleByIds(roleIds);
        for (Role role : roles) {
            UserRole item = buildUserRole(entity.getId(), role.getId(), BaseStatus.ACTV, userId, LocalDateTime.now());
            if (userRoleMapper.insertUserRole(item) == 0) {
                throw new BusinessException(ErrorCode.DATABASE_INSERT_FAILED);
            }
        }

        if (!CollectionUtils.isEmpty(providers)) {
            validateProviderRequest(providers);
            List<UserAuthProvider> userAuthProviders = userAuthProviderMapperStruct.toEntity(providers);
            for (UserAuthProvider auth : userAuthProviders) {
                auth.setUserId(entity.getId());
                auth.setStatus(BaseStatus.ACTV);
                
            }
        }

        return entity.getId();
    }

    @Transactional
    public void createUser(User user) {
        if (user == null) {
            throw new BusinessException(ErrorCode.CMN_PARAM_INVALID);
        }

        if (userMapper.existsByParams(param("username", user.getUsername()))) {
            throw new BusinessException(ErrorCode.USER_RESOURCE_USERNAME_EXISTS);
        }

        String normalizedEmail = user.getEmail().toLowerCase().trim();
        user.setEmail(normalizedEmail);
        if (userMapper.existsByParams(param("email", normalizedEmail))) {
            throw new BusinessException(ErrorCode.USER_RESOURCE_EMAIL_EXISTS);
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        if (userMapper.insertUser(user) == 0) {
            throw new BusinessException(ErrorCode.DATABASE_INSERT_FAILED);
        }
        List<Role> roles = user.getRoles();
        if (!CollectionUtils.isEmpty(roles)) {
            for (Role role : roles) {
                UserRole item = buildUserRole(user.getId(), role.getId(), BaseStatus.ACTV, user.getCreatedBy(), LocalDateTime.now());
                if (userRoleMapper.insertUserRole(item) == 0) {
                    throw new BusinessException(ErrorCode.DATABASE_INSERT_FAILED);
                }
            }
        }
    }

    private Map<String, Object> param(String key, Object value) {
        return Map.of(key, value);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(Long userId, UserUpdateRequest request) {
        User existing = Optional.ofNullable(
                userMapper.findById(userId)
        ).orElseThrow(() -> new BusinessException(ErrorCode.USER_RESOURCE_NOT_FOUND));

        List<String> disallowedToUpdateStatus = List.of(BaseStatus.DLTD, BaseStatus.LOCK, BaseStatus.FRZU);
        if(disallowedToUpdateStatus.contains(existing.getStatus())) {
            log.error("User's status is invalid: expected not: {}, actual: {}", disallowedToUpdateStatus, existing.getStatus());
            throw new BusinessException(ErrorCode.CMN_INVALID_PARAM);
        }
        if (!request.getUsername().equals(existing.getUsername())) {
            throw new BusinessException(ErrorCode.USER_RESOURCE_USER_MISMATCH);
        }
        String normalizedEmail = request.getEmail().toLowerCase().trim();
        if (!normalizedEmail.equals(existing.getEmail() != null ? existing.getEmail().toLowerCase().trim() : null)
                && userMapper.existsByParams(param("email", normalizedEmail))) {
            throw new BusinessException(ErrorCode.USER_RESOURCE_EMAIL_EXISTS);
        }
        request.setEmail(normalizedEmail);
        // Reset login failure count when unlocking the user
        if (BaseStatus.LOCK.equals(existing.getStatus())) {
            existing.setLoginFailure(0);
        }
        userMapperStruct.updateToEntity(request, existing);

        existing.setUpdatedBy(AuthUtils.getUserId());
        existing.setUpdatedAt(LocalDateTime.now());

        List<Role> roles = buildRoles(request.getRoles());
        validateRoles(roles);

        Set<Long> existingRoleIds = getExistingRoleIds(roles);
        Set<Long> activeRoleIds = filterValidRoleIdsByStatus(roles, BaseStatus.ACTV, existingRoleIds);
        Set<Long> inactiveRoleIds = filterValidRoleIdsByStatus(roles, BaseStatus.DLTD, existingRoleIds);

        validateSingleRoleConstraint(userId, activeRoleIds, inactiveRoleIds);

        if(hasRolesToDeactivate(userId,inactiveRoleIds)){
            Long tokenVersion = existing.getTokenVersion() + 1;
            existing.setTokenVersion(tokenVersion);
        }

        if (userMapper.updateUser(existing) == 0) {
            throw new BusinessException(ErrorCode.DATABASE_UPDATE_FAILED);
        }
        syncUserRoles(userId, activeRoleIds, inactiveRoleIds);
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = "userInfo", key = "#userId"),
    })
    public void updateLoginFailure(Long userId, int loginFailure) {
        User userUpdate = User.builder()
                .id(userId)
                .loginFailure(loginFailure)
                .build();
        updatePartialUserWithoutTimestamp(userUpdate);
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = "userInfo", key = "#userId"),
    })
    public void lockUserForLoginFailure(Long userId, int loginFailure) {
        User userUpdate = User.builder()
                .id(userId)
                .loginFailure(loginFailure)
                .status(BaseStatus.LOCK)
                .build();
        updatePartialUser(userUpdate);
    }

    @Override
    public void resetLoginFailure(Long userId) {
        updateLoginFailure(userId, 0);
    }

    @Override
    public void updateTokenVersion(Long userId, Long tokenVersion) {
        User userUpdate = User.builder()
                .id(userId)
                .tokenVersion(tokenVersion)
                .updatedAt(LocalDateTime.now())
                .build();
        updatePartialUser(userUpdate);
    }

    private void updatePartialUser(User user) {
        if (userMapper.updateUser(user) == 0) {
            throw new BusinessException(ErrorCode.DATABASE_UPDATE_FAILED);
        }
    }

    private void updatePartialUserWithoutTimestamp(User user) {
        if (userMapper.updateUserWithoutTimestamp(user) == 0) {
            throw new BusinessException(ErrorCode.DATABASE_UPDATE_FAILED);
        }
    }

    @Override
    @CacheEvict(value = "userInfo", key = "#userId")
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(Long userId, ResetPasswordRequest dataRequest) {
        User user = validateAndGetUser(userId, List.of(BaseStatus.ACTV, BaseStatus.FRZU, BaseStatus.LOCK));
        if(user.getIsLdap()){
            log.error("User {} is LDAP user, password reset is not allowed", user.getUsername());
            throw new BusinessException(ErrorCode.USER_PASSWORD_NOT_ALLOWED);
        }

        validateDataPassword(dataRequest.getPassword(), dataRequest.getConfirmPassword());

        String decryptedPassword = rsaService.decrypt(dataRequest.getPassword());
        Long tokenVersion = user.getTokenVersion() + 1;

        User userUpdate = User.builder()
                .id(userId)
                .password(passwordEncoder.encode(decryptedPassword))
                .tokenVersion(tokenVersion)
                .updatedBy(AuthUtils.getUserId())
                .updatedAt(LocalDateTime.now())
                .build();
        userMapper.updateUser(userUpdate);
    }

    @Override
    @CacheEvict(value = "userInfo", key = "#userId")
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long userId) {
        User user = validateAndGetUser(userId, null);
        if(StringUtils.equals(user.getStatus(), BaseStatus.DLTD)){
            throw new BusinessException(ErrorCode.USER_RESOURCE_INVALID_STATUS);
        }
        Long tokenVersion = user.getTokenVersion() + 1;
        User userUpdate = User.builder()
                .id(userId)
                .status(BaseStatus.DLTD)
                .tokenVersion(tokenVersion)
                .updatedBy(AuthUtils.getUserId()).build();
        userMapper.updateUser(userUpdate);
    }

    private Long getIdByHash(String idHashed) {
        try {
            return HashIdUtil.decode(idHashed);
        } catch (Exception e) {
            log.error("[{}]>>>  UserService.getIdByHash()  ERROR: {}", TraceUtil.getRequestId(), e.getMessage(), e);
            throw new BusinessException(ErrorCode.USER_RESOURCE_INVALID_ID);
        }
    }

    private User validateAndGetUser(Long userId, List<String> status) {
        User user = Optional.ofNullable(userMapper.findById(userId))
            .orElseThrow(() -> new BusinessException(ErrorCode.USER_RESOURCE_NOT_FOUND));
        if (StringUtils.equals(user.getStatus(), BaseStatus.DLTD)) {
            log.error("user status is invalid, expected not: {}, actual: {}", BaseStatus.DLTD, user.getStatus());
            throw new BusinessException(ErrorCode.USER_RESOURCE_INVALID_STATUS);
        }
        if (!CollectionUtils.isEmpty(status) && !status.contains(user.getStatus())) {
            log.error("user status is invalid,  expected: {}, actual: {}", status, user.getStatus());
            throw new BusinessException(ErrorCode.USER_RESOURCE_INVALID_STATUS);
        }

        return user;
    }

    private void validatePassword(String password) {
        SystemParam systemParam = systemParamService.getByKey(AppConstants.SYS_PARAM_PATTERN_PASSWORD);

        if (!password.matches(systemParam.getValue())) {
            log.error("Password does not match the required pattern");
            String message = LanguageUtils.isVieLanguage()
                    ? systemParam.getName()
                    : systemParam.getNameEn();

            throw new BusinessException(ErrorCode.CMN_INVALID_PARAM.getCode(), message, null);
        }

    }

    private void validateDataPassword(String password, String confirmPassword) {
        try {
            String decryptedPassword = rsaService.decrypt(password);
            String confirmDecryptedPassword = rsaService.decrypt(confirmPassword);

            if (StringUtils.isBlank(decryptedPassword)) {
                throw new FieldValidationException(ErrorCode.USER_RESOURCE_BLANK_PASSWORD, AppConstants.KEY_CHECK_BLANK_PASSWORD);
            }

            if (StringUtils.isBlank(confirmDecryptedPassword)) {
                throw new FieldValidationException(ErrorCode.USER_RESOURCE_BLANK_PASSWORD, AppConstants.KEY_CHECK_BLANK_CONFIRM_PASSWORD);
            }

            if (!Objects.equals(decryptedPassword, confirmDecryptedPassword)) {
                throw new BusinessException(ErrorCode.USER_RESOURCE_MISMATCH_PASSWORD);
            }

            validatePassword(decryptedPassword);
        } catch (BusinessException | FieldValidationException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error while validating password data", e);
            throw new BusinessException(ErrorCode.CMN_INTERNAL_ERROR);
        }
    }


    private List<Role> getListRoleByIds(List<Long> roles) {

        if (CollectionUtils.isEmpty(roles)) {
            return List.of();
        }
        int batchSize = systemParamService.getBatchSize();
        int totalSize = roles.size();
        List<Role> result = new ArrayList<>();

        for (int i = 0; i < totalSize; i += batchSize) {

            List<Long> batchIds = roles.subList(
                    i,
                    Math.min(i + batchSize, totalSize)
            );

            Map<String, Object> params = new HashMap<>();
            params.put("ids", batchIds);
            params.put("status", BaseStatus.ACTV);
            List<Role> entities = roleMapper.findDynamicRoles(
                    params
            );

            if (!entities.isEmpty()) {
                result.addAll(entities);
            }
        }

        if (CollectionUtils.isEmpty(result)) {
            log.error("No valid roles found");
            throw new BusinessException(ErrorCode.ROL_ROLE_NOT_VALID);
        }

        return result;
    }

    private boolean hasRolesToDeactivate(Long userId, Set<Long> inActiveIds) {
        Set<Long> currentActiveIds = new HashSet<>(
            userRoleMapper.findRoleIdsByUserId(userId, BaseStatus.ACTV)
        );
        return inActiveIds.stream().anyMatch(currentActiveIds::contains);
    }

    private void syncUserRoles(Long userId, Set<Long> activeIds, Set<Long> inActiveIds) {
        Long userIdUpdate = AuthUtils.getUserId();
        LocalDateTime now = LocalDateTime.now();

        Set<Long> currentActiveIds = new HashSet<>(
                userRoleMapper.findRoleIdsByUserId(userId, BaseStatus.ACTV)
        );
        Set<Long> currentInactiveIds = new HashSet<>(
                userRoleMapper.findRoleIdsByUserId(userId, BaseStatus.DLTD)
        );

        // INSERT: Chua ton tai trong DB (ACTV && DLTD)
        // Hien tai chi co ACTV chua co trong DB -> INSERT ACTV, DLTD chua co trong DB -> bo qua
        activeIds.stream()
                .filter(id -> !currentActiveIds.contains(id) && !currentInactiveIds.contains(id))
                .forEach(id -> {
                    UserRole item = buildUserRole(userId, id, BaseStatus.ACTV, userIdUpdate, now);
                    if (userRoleMapper.insertUserRole(item) == 0) {
                        throw new BusinessException(ErrorCode.DATABASE_INSERT_FAILED);
                    }
                });

        // REACTIVATE: DLTD → UPDATE -> ACTV
        activeIds.stream()
                .filter(currentInactiveIds::contains)
                .forEach(id -> {
                    UserRole item = buildUserRole(userId, id, BaseStatus.ACTV, userIdUpdate, now);
                    if (userRoleMapper.updateUserRole(item) == 0) {
                        throw new BusinessException(ErrorCode.DATABASE_UPDATE_FAILED);
                    }
                });

        // DEACTIVATE:  ACTV → UPDATE -> DLTD
        inActiveIds.stream()
                .filter(currentActiveIds::contains)
                .forEach(id -> {
                    UserRole item = buildUserRole(userId, id, BaseStatus.DLTD, userIdUpdate, now);
                    if (userRoleMapper.updateUserRole(item) == 0) {
                        throw new BusinessException(ErrorCode.DATABASE_UPDATE_FAILED);
                    }
                });
    }

    private UserAuthProvider buildUserProvider(Long userId, Long providerId, String status, Long userIdAction, LocalDateTime now) {
        return UserAuthProvider.builder()
                .userId(userId)
                .providerId(providerId)
                .status(status)
                .createdBy(userIdAction)
                .updatedBy(userIdAction)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    private UserRole buildUserRole(Long userId, Long roleId, String status, Long userIdAction, LocalDateTime now) {
        return UserRole.builder()
                .userId(userId)
                .roleId(roleId)
                .status(status)
                .createdBy(userIdAction)
                .updatedBy(userIdAction)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    private List<Role> buildRoles(List<RelationshipUpdateRoleItem> items) {
        if(CollectionUtils.isEmpty(items)){
            return List.of();
        }

        return items.stream()
                .filter(Objects::nonNull)
                .filter(item -> StringUtils.isNotBlank(item.getId()))
                .map(item -> {
                    Role role = new Role();
                    role.setId(getIdByHash(item.getId()));
                    role.setStatus(item.getStatus());
                    return role;
                })
                .toList();
    }

    private Set<Long> getExistingRoleIds(
            List<Role> roles
    ) {

        List<Long> roleIds = roles.stream()
                .map(Role::getId)
                .toList();

        return getListRoleByIds(roleIds).stream()
                .map(Role::getId)
                .collect(Collectors.toSet());
    }

    private Set<Long> filterValidRoleIdsByStatus(
            List<Role> roles,
            String status,
            Set<Long> existingRoleIds
    ) {

        return roles.stream()
                .filter(role -> StringUtils.equals(status, role.getStatus()))
                .map(Role::getId)
                .filter(existingRoleIds::contains)
                .collect(Collectors.toSet());
    }


    @Override
    public boolean isExistedUsers(Set<Long> ids) {
        int total = 0;

        if (ids == null || ids.isEmpty()) {
            return false;
        }

        List<Long> checkedIds = new ArrayList<>(ids);

        for (int i = 0; i < ids.size(); i += BATCH_SIZE) {

            int end = Math.min(i + BATCH_SIZE, ids.size());

            List<Long> batch = checkedIds.subList(i, end);

            total += userMapper.countByUserIds(batch);
        }

        return total == ids.size();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "userInfo", key = "#userId")
    public void restoreUser(Long userId) {
        User user = validateAndGetUser(userId,
            List.of(BaseStatus.LOCK, BaseStatus.FRZU)
        );

        Integer loginFailure = null;
        if(BaseStatus.LOCK.equals(user.getStatus())){
            loginFailure = 0;
        }

        User userUpdate = User.builder()
                .id(userId)
                .status(BaseStatus.ACTV)
                .loginFailure(loginFailure)
                .updatedBy(AuthUtils.getUserId()).build();
        userMapper.updateUser(userUpdate);
    }

    @Override
    @CacheEvict(value = "userInfo", key = "#userId")
    @Transactional(rollbackFor = Exception.class)
    public void freezeUser(Long userId) {
        User user = validateAndGetUser(userId,
                List.of(BaseStatus.LOCK, BaseStatus.ACTV)
        );
        Long tokenVersion = user.getTokenVersion() + 1;

        User userUpdate = User.builder()
                .id(userId)
                .status(BaseStatus.FRZU)
                .tokenVersion(tokenVersion)
                .updatedBy(AuthUtils.getUserId()).build();

        userMapper.updateUser(userUpdate);
        updatePartialUser(userUpdate);
    }

    private void validatePasswordRequired(String password, String confirmPassword) {
        if (StringUtils.isBlank(password)) {
            throw new FieldValidationException(ErrorCode.USER_RESOURCE_BLANK_PASSWORD, AppConstants.KEY_CHECK_BLANK_PASSWORD);
        }

        if (StringUtils.isBlank(confirmPassword)) {
            throw new FieldValidationException(ErrorCode.USER_RESOURCE_BLANK_PASSWORD, AppConstants.KEY_CHECK_BLANK_CONFIRM_PASSWORD);
        }
    }

    private void validateProviderRequestForCreate(List<CreateUserProviderRequest> providerRequests) {
        validateProviderRequest(providerRequests);
        if(providerRequests.size() > AppConstants.MAX_PROVIDER_COUNT){
            log.error(">> Invalid number of providers: expected at most {}, actual: {}",AppConstants.MAX_PROVIDER_COUNT, providerRequests.size());
            throw new BusinessException(ErrorCode.USER_ALREADY_HAS_OAUTH_PROVIDER);
        }
    }

    private void validateProviderRequest(List<CreateUserProviderRequest> providerRequests) {
        Set<Long> providerIds = providerRequests.stream()
                .filter(Objects::nonNull)
                .map(CreateUserProviderRequest::getProviderId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        if (providerIds.size() != providerRequests.size()) {
            log.error(">> Duplicate provider IDs found in the request");
            throw new BusinessException(ErrorCode.AUTH_PROVIDER_NOT_VALID);
        }
    }

    private void validateRoles(List<Role> roles) {
        if (CollectionUtils.isEmpty(roles)) {
            throw new BusinessException(ErrorCode.AT_LEAST_ONE_REQUIRED, MessageUtils.getMessage("role"));
        }

        List<Role> delRoles = roles.stream()
                .filter(role -> BaseStatus.DLTD.equalsIgnoreCase(role.getStatus()))
                .toList();

        if (!delRoles.isEmpty() && delRoles.size() == roles.size()) {
            throw new BusinessException(ErrorCode.AT_LEAST_ONE_REQUIRED, MessageUtils.getMessage("role"));
        }

        Set<Long> uniqueRoleIds = roles.stream()
                .map(Role::getId)
                .collect(Collectors.toSet());

        if (roles.size() != uniqueRoleIds.size()) {
            log.error("Duplicate role IDs found in the request");
            throw new BusinessException(ErrorCode.CMN_INVALID_PARAM);
        }

    }

    private void validateMaxSize(Collection<?> roles, int maxSize) {
        if (roles != null && roles.size() > maxSize) {
            log.error("Invalid number of roles: expected at most {}, actual: {}", maxSize, roles.size());
            throw new BusinessException(ErrorCode.USER_ALREADY_HAS_ROLE);
        }
    }

    private void validateSingleRoleConstraint(Long userId, Set<Long> activeRoleIds, Set<Long> inactiveRoleIds) {
        if (CollectionUtils.isEmpty(activeRoleIds)) return;

        if (activeRoleIds.size() > AppConstants.MAX_ROLE_COUNT) {
            log.error("Invalid number of active roles in the request: expected at most {}, actual: {}", AppConstants.MAX_ROLE_COUNT, activeRoleIds.size());
            throw new BusinessException(ErrorCode.USER_ALREADY_HAS_ROLE);
        }

        Set<Long> currentActiveIds = new HashSet<>(
                userRoleMapper.findRoleIdsByUserId(userId, BaseStatus.ACTV)
        );

        if (CollectionUtils.isEmpty(currentActiveIds)) return;

        // Các role hien tai tru di cac role da remove
        Set<Long> remainingIds = new HashSet<>(currentActiveIds);
        remainingIds.removeAll(inactiveRoleIds);

        if (!remainingIds.isEmpty() && !remainingIds.containsAll(activeRoleIds)) {
            log.error("UserId {} already has active roles , cannot activate additional roles", userId);
            throw new BusinessException(ErrorCode.USER_ALREADY_HAS_ROLE);
        }
    }


    private void validateSingleOAuthProviderConstraint(Long userId, List<UpdateUserProviderRequest> providerRequests) {
        if (CollectionUtils.isEmpty(providerRequests)) return;

        List<Long> activeProviderIds = filterProviderIdsByStatus(providerRequests, BaseStatus.ACTV);
        if (CollectionUtils.isEmpty(activeProviderIds)) return;

        // Request không được gán quá 1 provider cùng lúc
        if (activeProviderIds.size() > AppConstants.MAX_PROVIDER_COUNT) {
            log.error("Invalid number of active providers in the request: expected at most {}, actual: {}", AppConstants.MAX_PROVIDER_COUNT, activeProviderIds.size());
            throw new BusinessException(ErrorCode.USER_ALREADY_HAS_OAUTH_PROVIDER);
        }

    }

    private List<Long> filterProviderIdsByStatus(List<UpdateUserProviderRequest> requests, String status) {
        return requests.stream()
                .filter(r -> StringUtils.equals(status, r.getStatus()))
                .map(UpdateUserProviderRequest::getProviderId)
                .toList();
    }

    private void validateUsername(String username) {
        SystemParam usernamePattern = systemParamService.getByKey(AppConstants.KEY_PATTERN_USERNAME);
        if (username.matches(usernamePattern.getValue())) {
            return;
        }
        log.error("Username does not match the required pattern {}", username);

        String message = LanguageUtils.isVieLanguage()
                ? usernamePattern.getName()
                : usernamePattern.getNameEn();

        throw new BusinessException(ErrorCode.CMN_INVALID_PARAM.getCode(), message, null
        );
    }
}
