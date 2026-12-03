package com.construction.service.user;

import com.construction.dto.response.UserLoginResponse;

public interface UserContextAppService {

    UserLoginResponse getUserInfo();

    String getUserIdContext();

    Long getCurrentUserId();
}
