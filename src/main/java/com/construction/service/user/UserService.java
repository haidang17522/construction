package com.construction.service.user;

import com.construction.dao.model.User;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.user.ResetPasswordRequest;
import com.construction.dto.request.user.UserCreateRequest;
import com.construction.dto.request.user.UserSearchRequest;
import com.construction.dto.request.user.UserUpdateRequest;
import com.construction.dto.response.UserLoginResponse;
import com.construction.dto.response.UserResponse;

import java.util.Set;

public interface UserService {
    PageResponse<UserResponse, User> listUsers(UserSearchRequest request);

    UserLoginResponse getUserByUsername(String username);

    User getUserForLogin(String username);

    UserResponse getUserById(Long id);

    UserResponse getUserByIdWithOutCache(Long id);

    UserResponse getUserByIdHash(String id);

    Long createUser(UserCreateRequest request);

    void createUser(User user);

    void updateUser(Long id, UserUpdateRequest request);

    void updateLoginFailure(Long userId, int loginFailure);

    void lockUserForLoginFailure(Long userId, int loginFailure);

    void resetLoginFailure(Long userId);

    void updateTokenVersion(Long userId, Long tokenVersion);

    void resetPassword(Long userId, ResetPasswordRequest dataRequest);

    void deleteUser(Long userId);

    boolean isExistedUsers(Set<Long> userIds);

    void restoreUser(Long userId);

    void freezeUser(Long userId);
}
