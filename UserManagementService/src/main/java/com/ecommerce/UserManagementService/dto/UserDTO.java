package com.ecommerce.UserManagementService.dto;

import com.ecommerce.UserManagementService.model.Role;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserDTO {

    private UUID id;

    @NotBlank(message = "FirstName cannot be blank/null")
    private String firstName;

    @NotBlank(message = "LastName cannot be blank/null")
    private String lastName;

    @Email(message = "Enter a valid email")
    private String email;

    @Min(value = 1000000000L)
    @Max(value = 9999999999L)
    private Long phone;

    @NotNull(message = "Role cannot be null")
    private Role role;

    @PastOrPresent(message = "Creation date cannot be in future")
    private LocalDateTime createdAt;

}
