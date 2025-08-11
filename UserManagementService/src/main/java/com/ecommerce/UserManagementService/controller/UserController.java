package com.ecommerce.UserManagementService.controller;

import com.ecommerce.UserManagementService.dto.ResponseDTO;
import com.ecommerce.UserManagementService.dto.UserLoginDTO;
import com.ecommerce.UserManagementService.dto.UserRegistrationDTO;
import com.ecommerce.UserManagementService.exception.UserAlreadyExistsException;
import com.ecommerce.UserManagementService.exception.UserNotFoundException;
import com.ecommerce.UserManagementService.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Validated
@CrossOrigin(origins = "http://localhost:5173")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register-user")
    public ResponseEntity<ResponseDTO> registerUser(@RequestBody @Valid UserRegistrationDTO user) throws UserAlreadyExistsException {
        ResponseDTO responseDTO = userService.registerUser(user);
        return new ResponseEntity<>(responseDTO,responseDTO.getStatus());
    }

    @PostMapping("/register-admin")
    public ResponseEntity<ResponseDTO> registerAdmin(@RequestBody @Valid UserRegistrationDTO user) throws UserAlreadyExistsException {
        ResponseDTO responseDTO = userService.registerAdmin(user);
        return new ResponseEntity<>(responseDTO,responseDTO.getStatus());
    }

    @PostMapping("/login-user")
    public ResponseEntity<ResponseDTO> LoginUser(@RequestBody @Valid UserLoginDTO user) throws UserNotFoundException {
        ResponseDTO responseDTO = userService.loginUser(user);
        return new ResponseEntity<>(responseDTO,responseDTO.getStatus());
    }

    @PostMapping("/login-admin")
    public ResponseEntity<ResponseDTO> LoginAdmin(@RequestBody @Valid UserLoginDTO user) throws UserNotFoundException {
        ResponseDTO responseDTO = userService.loginAdmin(user);
        return new ResponseEntity<>(responseDTO,responseDTO.getStatus());
    }

    @GetMapping("/get-user-info")
    public ResponseEntity<ResponseDTO> getUserInfo(@RequestParam @Email(message = "Please enter a valid email") String email) throws UserNotFoundException {
        ResponseDTO responseDTO = userService.getUserInfo(email);
        return new ResponseEntity<>(responseDTO,responseDTO.getStatus());
    }

    @PutMapping("/update-first-name/{email}")
    public ResponseEntity<ResponseDTO> updateUserFname(@PathVariable @Email(message = "Please enter a valid email") String email,@RequestParam String fname) throws UserNotFoundException {
        ResponseDTO responseDTO = userService.updateFirstName(email,fname);
        return new ResponseEntity<>(responseDTO,responseDTO.getStatus());
    }
    @PutMapping("/update-last-name/{email}")
    public ResponseEntity<ResponseDTO> updateUserLname(@PathVariable @Email(message = "Please enter a valid email") String email,@RequestParam String lname) throws UserNotFoundException {
        ResponseDTO responseDTO = userService.updateLastName(email,lname);
        return new ResponseEntity<>(responseDTO,responseDTO.getStatus());
    }
    @PutMapping("/update-phone/{email}")
    public ResponseEntity<ResponseDTO> updatePhone(@PathVariable @Email(message = "Please enter a valid email") String email, @RequestParam @Min(value = 1000000000L) @Max(value = 9999999999L) Long phone) throws UserNotFoundException {
        ResponseDTO responseDTO = userService.updatePhoneNumber(email,phone);
        return new ResponseEntity<>(responseDTO,responseDTO.getStatus());
    }

    @PutMapping("/update-password")
    public ResponseEntity<ResponseDTO> updatePassword(@RequestBody @Valid UserLoginDTO user) throws UserNotFoundException {
        ResponseDTO responseDTO = userService.updatePassword(user.getEmail(), user.getPassword());
        return new ResponseEntity<>(responseDTO,responseDTO.getStatus());
    }

    @DeleteMapping("/delete-user")
    public ResponseEntity<ResponseDTO> deleteUser(@RequestBody @Valid UserLoginDTO user) throws UserNotFoundException {
        ResponseDTO responseDTO = userService.deleteUser(user.getEmail(), user.getPassword());
        return new ResponseEntity<>(responseDTO,responseDTO.getStatus());
    }

}
