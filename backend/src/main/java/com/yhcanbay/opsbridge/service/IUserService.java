package com.yhcanbay.opsbridge.service;

import java.util.List;

import com.yhcanbay.opsbridge.dto.request.UserCreateRequest;
import com.yhcanbay.opsbridge.dto.response.UserResponse;
import com.yhcanbay.opsbridge.enums.UserRole;

public interface IUserService {

    List<UserResponse> getAllUsers();

    boolean isConfigurationManaged(String username);

    UserResponse saveUser(UserCreateRequest request);

    UserResponse updateUserRole(String username, UserRole role);
}
