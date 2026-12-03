package com.construction.delegate;

import com.construction.dto.response.UserResponse;
import com.construction.service.user.UserService;
import com.construction.utils.AuthUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserDelegate {
    private final UserService userService;

    public UserResponse getCurrentUserInfo() {
        Long userId = AuthUtils.getUserId();
        try {
            return userService.getUserById(userId);
        } catch (Exception e) {
            log.error("*** Khong tim thay user = {}", userId, e);
            return null;
        }
    }
}
