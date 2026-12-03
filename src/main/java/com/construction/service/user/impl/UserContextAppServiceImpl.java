package com.construction.service.user.impl;

import com.construction.constant.AppConstants;
import com.construction.dto.response.UserLoginResponse;
import com.construction.service.user.UserContextAppService;
import com.construction.service.user.UserService;
import com.construction.utils.AuthUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserContextAppServiceImpl implements UserContextAppService {

    private final UserService userService;

    public UserLoginResponse getUserInfo() {
        String userName = AuthUtils.getUsername();
        try {
            return userService.getUserByUsername(userName);
        } catch (Exception e) {
            log.error("*** User not found with userName = {}", userName, e);
            return null;
        }
    }

    public String getUserIdContext() {
        UserLoginResponse user = this.getUserInfo();
        return user == null ? null : String.valueOf(user.getId());
    }

    public Long getCurrentUserId() {
        String userId = this.getUserIdContext();
        return userId != null ? Long.parseLong(userId) : AppConstants.USER_ID_SYSTEM;
    }
}
