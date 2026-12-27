package com.agriconnect.auth.controller;

import com.agriconnect.auth.dto.UpdateUserRequest;
import com.agriconnect.auth.dto.UserResponse;
import com.agriconnect.auth.service.UserService;
import com.agriconnect.common.dto.ApiResponse;
import com.agriconnect.common.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Users", description = "Authenticated user account endpoints")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    @Operation(summary = "Get current authenticated user")
    public ApiResponse<UserResponse> getMe() {
        return ApiResponse.ok(userService.getCurrentUser(SecurityUtils.currentUserId()));
    }

    @PutMapping("/me")
    @Operation(summary = "Update current authenticated user preferences/profile basics")
    public ApiResponse<UserResponse> updateMe(@Valid @RequestBody UpdateUserRequest request) {
        return ApiResponse.ok("User updated", userService.updateCurrentUser(SecurityUtils.currentUserId(), request));
    }
}
