package com.yhcanbay.opsbridge.dto.request;

import com.yhcanbay.opsbridge.enums.UserRole;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserRoleRequest {

    @NotNull
    private UserRole role;
}
