package com.yhcanbay.opsbridge.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.yhcanbay.opsbridge.enums.UserRole;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserCreateRequest {

    @NotBlank
    @Pattern(regexp = "[a-z0-9][a-z0-9._-]{2,63}",
            message = "3–64 küçük harf, rakam, nokta, kısa çizgi veya alt çizgi kullanın.")
    private String username;

    @ToString.Exclude
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    @NotNull
    private UserRole role;
}
