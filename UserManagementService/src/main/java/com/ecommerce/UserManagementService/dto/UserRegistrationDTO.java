package com.ecommerce.UserManagementService.dto;

import com.ecommerce.UserManagementService.model.Role;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserRegistrationDTO {

    @Pattern(regexp = "[a-zA-Z]+",message = "Please enter a valid name")
    @NotBlank(message = "FirstName cannot be blank/null")
    private String firstName;

    @Pattern(regexp = "[a-zA-Z]+",message = "Please enter a valid name")
    @NotBlank(message = "LastName cannot be blank/null")
    private String lastName;

    @Email(message = "Enter a valid email")
    private String email;

    @Min(value = 1000000000L)
    @Max(value = 9999999999L)
    private Long phone;

    @NotBlank(message = "Password cannot be blank/null")
    private String password;

}
