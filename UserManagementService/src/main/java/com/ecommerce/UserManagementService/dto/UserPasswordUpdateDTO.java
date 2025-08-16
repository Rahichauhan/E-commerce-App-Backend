package com.ecommerce.UserManagementService.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserPasswordUpdateDTO {

    @Email(message = "Enter a valid email")
    private String email;

    @NotBlank(message = "Old Password cannot be blank/null")
    private String oldPassword;

    @NotBlank(message = "New Password cannot be blank/null")
    private String newPassword;

}
