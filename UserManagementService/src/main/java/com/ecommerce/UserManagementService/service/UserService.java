package com.ecommerce.UserManagementService.service;

import com.ecommerce.UserManagementService.dto.ResponseDTO;
import com.ecommerce.UserManagementService.dto.UserLoginDTO;
import com.ecommerce.UserManagementService.dto.UserRegistrationDTO;
import com.ecommerce.UserManagementService.exception.TokenException;
import com.ecommerce.UserManagementService.exception.UserAlreadyExistsException;
import com.ecommerce.UserManagementService.exception.UserNotFoundException;
import org.springframework.stereotype.Service;

@Service
public interface UserService {
    public ResponseDTO registerUser(UserRegistrationDTO user) throws UserAlreadyExistsException;
    public ResponseDTO registerAdmin(UserRegistrationDTO user) throws UserAlreadyExistsException;
    public ResponseDTO getUserInfo(String email) throws UserNotFoundException;
    public ResponseDTO loginUser(UserLoginDTO user) throws UserNotFoundException, TokenException;
    public ResponseDTO loginAdmin(UserLoginDTO user) throws UserNotFoundException, TokenException;
    public ResponseDTO updateFirstName(String email,String firstName) throws UserNotFoundException;
    public ResponseDTO updateLastName(String email,String lastName) throws UserNotFoundException;
    public ResponseDTO updatePhoneNumber(String email,Long phone) throws UserNotFoundException;
    public ResponseDTO updatePassword(String email,String oldPassword,String newPassword) throws UserNotFoundException;
    public ResponseDTO deleteUser(String email) throws UserNotFoundException;
    public ResponseDTO verifyUser(String userEmail,String authority) throws UserNotFoundException;
}
