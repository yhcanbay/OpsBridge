package com.yhcanbay.opsbridge.service.impl;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.yhcanbay.opsbridge.dto.request.UserCreateRequest;
import com.yhcanbay.opsbridge.dto.response.UserResponse;
import com.yhcanbay.opsbridge.entity.UserAccount;
import com.yhcanbay.opsbridge.enums.UserRole;
import com.yhcanbay.opsbridge.repository.UserAccountRepository;
import com.yhcanbay.opsbridge.service.IUserService;

import jakarta.persistence.EntityManager;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements IUserService, UserDetailsService {

    private final UserAccountRepository userRepository;
    private final EntityManager entityManager;
    private final PasswordEncoder passwordEncoder;
    private final UserDetails configuredAdmin;

    public UserServiceImpl(UserAccountRepository userRepository, EntityManager entityManager,
            PasswordEncoder passwordEncoder,
            @Value("${opsbridge.admin.username}") String adminUsername,
            @Value("${opsbridge.admin.password}") String adminPassword) {
        if (adminUsername.isBlank() || adminPassword.isBlank() || adminPassword.startsWith("replace-with-")) {
            throw new IllegalStateException(
                    "Set OPSBRIDGE_ADMIN_USERNAME and OPSBRIDGE_ADMIN_PASSWORD before starting.");
        }
        this.userRepository = userRepository;
        this.entityManager = entityManager;
        this.passwordEncoder = passwordEncoder;
        this.configuredAdmin = User.withUsername(adminUsername)
                .password(passwordEncoder.encode(adminPassword))
                .roles(UserRole.ADMIN.name())
                .build();
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        if (configuredAdmin.getUsername().equals(username)) {
            // Spring Security parola bilgisini istek sonunda silebilir. Her çağrı ayrı bir nesne alır.
            return User.withUserDetails(configuredAdmin).build();
        }
        UserAccount account = userRepository.findById(username)
                .orElseThrow(() -> new UsernameNotFoundException("Kullanıcı bulunamadı."));
        return User.withUsername(account.getUsername())
                .password(account.getPasswordHash())
                .roles(account.getRole().name())
                .build();
    }

    @Override
    public List<UserResponse> getAllUsers() {
        List<UserResponse> users = new ArrayList<>();
        users.add(UserResponse.builder()
                .username(configuredAdmin.getUsername())
                .role(UserRole.ADMIN.name())
                .configurationManaged(true)
                .build());
        for (UserAccount account : userRepository.findAllByOrderByUsernameAsc()) {
            users.add(toDto(account));
        }
        return users;
    }

    @Override
    public boolean isConfigurationManaged(String username) {
        return configuredAdmin.getUsername().equals(username);
    }

    @Override
    @Transactional
    public UserResponse saveUser(UserCreateRequest request) {
        String username = request.getUsername();
        if (isConfiguredAdminName(username) || userRepository.existsById(username)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bu kullanıcı adı zaten kullanılıyor.");
        }
        String password = request.getPassword();
        if (password == null || password.isBlank() || password.length() < 12) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Parola en az 12 karakter olmalıdır.");
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Parola UTF-8 biçiminde 72 baytı aşamaz.");
        }

        UserAccount account = new UserAccount();
        account.setUsername(username);
        account.setPasswordHash(passwordEncoder.encode(password));
        account.setRole(request.getRole());
        // persist, eşzamanlı bir kayıt isteğinin mevcut hesabı güncellemesini engeller.
        try {
            entityManager.persist(account);
            entityManager.flush();
        } catch (ConstraintViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bu kullanıcı adı zaten kullanılıyor.");
        }
        return toDto(account);
    }

    @Override
    @Transactional
    public UserResponse updateUserRole(String username, UserRole role) {
        if (isConfiguredAdminName(username)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Kurulum yöneticisinin rolü sabittir.");
        }
        UserAccount account = userRepository.findById(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Kullanıcı bulunamadı."));
        account.setRole(role);
        return toDto(account);
    }

    private boolean isConfiguredAdminName(String username) {
        return configuredAdmin.getUsername().equalsIgnoreCase(username);
    }

    private UserResponse toDto(UserAccount account) {
        return UserResponse.builder()
                .username(account.getUsername())
                .role(account.getRole().name())
                .build();
    }
}
