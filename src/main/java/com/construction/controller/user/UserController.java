package com.construction.controller.user;

import com.construction.dao.model.User;
import com.construction.dto.common.ApiResponse;
import com.construction.dto.common.MetaData;
import com.construction.dto.common.PageResponse;
import com.construction.dto.request.user.ResetPasswordRequest;
import com.construction.dto.request.user.UserCreateRequest;
import com.construction.dto.request.user.UserSearchRequest;
import com.construction.dto.request.user.UserUpdateRequest;
import com.construction.dto.response.UserResponse;
import com.construction.service.user.UserService;
import com.construction.utils.HashIdUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/users")
@RequiredArgsConstructor
@Tag(name = "User Controller", description = "User management")
public class UserController {
    private final UserService userService;

    @GetMapping
    public ResponseEntity<ApiResponse<Object>> listUsers(@ParameterObject UserSearchRequest request) {
        PageResponse<UserResponse, User> pageResponse = userService.listUsers(request);
        Object data = pageResponse.getList();
        MetaData metaData = pageResponse.getMetaData();
        return ResponseEntity.ok(ApiResponse.success(data, metaData));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserDetail(@PathVariable("id") String id) {
        return ResponseEntity.ok(ApiResponse.success(userService.getUserByIdHash(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Void>> createUser(@Valid @RequestBody UserCreateRequest request) {
        userService.createUser(request);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> updateUser(
            @PathVariable String id,
            @Valid @RequestBody UserUpdateRequest request) {
        Long userIdDecode = HashIdUtil.decode(id);
        userService.updateUser(userIdDecode, request);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @PutMapping("/{userId}/reset-password")
    public ResponseEntity<ApiResponse<Void>> doResetPassword(@PathVariable("userId") String userId,
        @RequestBody @Valid ResetPasswordRequest dataRequest) {
        Long userIdDecode = HashIdUtil.decode(userId);
        userService.resetPassword(userIdDecode, dataRequest);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @PutMapping("/{userId}/freeze")
    public ResponseEntity<ApiResponse<Void>> doFreezeUser(@PathVariable("userId") String userId) {
        Long userIdDecode = HashIdUtil.decode(userId);
        userService.freezeUser(userIdDecode);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @PutMapping("/{userId}/restore")
    public ResponseEntity<ApiResponse<Void>> doRestoreUser(
            @PathVariable("userId") String userId
    ) {
        Long userIdDecode = HashIdUtil.decode(userId);
        userService.restoreUser(userIdDecode);
        return ResponseEntity.ok(ApiResponse.success());
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<ApiResponse<Void>> doDelete(@PathVariable("userId") String userId) {
        Long userIdDecode = HashIdUtil.decode(userId);
        userService.deleteUser(userIdDecode);
        return ResponseEntity.ok(ApiResponse.success());
    }
}
