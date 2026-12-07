package com.yhcanbay.opsbridge.controller.impl;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.yhcanbay.opsbridge.controller.IAuthController;
import com.yhcanbay.opsbridge.dto.response.CsrfResponse;
import com.yhcanbay.opsbridge.dto.response.UserResponse;
import com.yhcanbay.opsbridge.service.IUserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(path = "/api/auth")
@RequiredArgsConstructor
public class AuthControllerImpl implements IAuthController {

    private final IUserService userService;

    @Override
    public CsrfResponse getCsrfToken(CsrfToken csrfToken) {
        return CsrfResponse.builder()
                .headerName(csrfToken.getHeaderName())
                .token(csrfToken.getToken())
                .build();
    }

    @Override
    public UserResponse getCurrentUser(Authentication authentication) {
        String authority = authentication.getAuthorities().iterator().next().getAuthority();
        return UserResponse.builder()
                .username(authentication.getName())
                .role(authority.substring("ROLE_".length()))
                .configurationManaged(userService.isConfigurationManaged(authentication.getName()))
                .build();
    }
}
