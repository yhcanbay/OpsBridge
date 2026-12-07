package com.yhcanbay.opsbridge.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.yhcanbay.opsbridge.dto.request.UserCreateRequest;
import com.yhcanbay.opsbridge.dto.request.UserRoleRequest;
import com.yhcanbay.opsbridge.dto.response.UserResponse;

import jakarta.validation.Valid;

public interface IUserController {

    @GetMapping
    List<UserResponse> getAllUsers();

    @PostMapping
    ResponseEntity<UserResponse> saveUser(@Valid @RequestBody UserCreateRequest request);

    @PutMapping("/{username}/role")
    UserResponse updateUserRole(@PathVariable String username, @Valid @RequestBody UserRoleRequest request);
}
