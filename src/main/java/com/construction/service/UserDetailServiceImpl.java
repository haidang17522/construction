package com.construction.service;

import com.construction.constant.ErrorCode;
import com.construction.constant.status.BaseStatus;
import com.construction.dao.mapper.UserMapper;
import com.construction.dao.model.User;
import com.construction.dto.common.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service("cmpUserDetailsService")
@RequiredArgsConstructor
public class UserDetailServiceImpl implements UserDetailsService {
    private final UserMapper userMapper;

    @Override
    public @NonNull UserDetails loadUserByUsername(@NonNull String username) throws UsernameNotFoundException {
        User user = userMapper.findByUsernameForLogin(username);

        if (user == null) {
            throw new UsernameNotFoundException(ErrorCode.AUTH_INCORRECT_CREDENTIALS.getCode());
        }

        switch (user.getStatus()) {
            case BaseStatus.NEWR, BaseStatus.SECP, BaseStatus.LOCK, BaseStatus.DLTD ->
                    throw new UsernameNotFoundException(ErrorCode.CMN_STATUS_NOT_ALLOWED.getCode());
        }

        return CustomUserDetails.builder()
                .userId(user.getId())
                .username(username)
                .status(user.getStatus())
                .isUserSystem(user.getIsSystemUser())
                .build();
    }
}
