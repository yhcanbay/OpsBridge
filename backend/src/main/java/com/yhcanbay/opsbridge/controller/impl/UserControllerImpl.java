package com.yhcanbay.opsbridge.controller.impl;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.yhcanbay.opsbridge.controller.IUserController;
import com.yhcanbay.opsbridge.dto.request.UserCreateRequest;
import com.yhcanbay.opsbridge.dto.request.UserRoleRequest;
import com.yhcanbay.opsbridge.dto.response.UserResponse;
import com.yhcanbay.opsbridge.service.IUserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserControllerImpl implements IUserController {

    private final IUserService userService;

    @Override
    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers();
    }

    @Override
    public ResponseEntity<UserResponse> saveUser(UserCreateRequest request) {
        UserResponse user = userService.saveUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    @Override
    public UserResponse updateUserRole(String username, UserRoleRequest request) {
        return userService.updateUserRole(username, request.getRole());
    }
}
