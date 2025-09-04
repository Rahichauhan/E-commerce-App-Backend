package com.ecommerce.UserManagementService.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TokenVerificationDTO {
    @Email(message = "Please enter a valid email")
    private String email;

    @NotNull(message = "Token cannot be null")
    private UUID token;
}
