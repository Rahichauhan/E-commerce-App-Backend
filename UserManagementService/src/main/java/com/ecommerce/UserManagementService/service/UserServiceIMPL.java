package com.ecommerce.UserManagementService.service;

import com.ecommerce.UserManagementService.clients.CartClient;
import com.ecommerce.UserManagementService.dto.*;
import com.ecommerce.UserManagementService.exception.TokenException;
import com.ecommerce.UserManagementService.exception.UserAlreadyExistsException;
import com.ecommerce.UserManagementService.exception.UserNotFoundException;
import com.ecommerce.UserManagementService.model.RefreshToken;
import com.ecommerce.UserManagementService.model.Role;
import com.ecommerce.UserManagementService.model.Users;
import com.ecommerce.UserManagementService.repository.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UserServiceIMPL implements UserService {

    @Autowired
    private UserRepository repo;

    @Autowired
    private ModelMapper mapper;

    @Autowired
    private BCryptPasswordEncoder encoder;

    @Autowired
    private JWTService jwtService;

    @Autowired
    private AuthenticationManager authManager;

    @Autowired
    private CartClient cartClient;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Override
    public ResponseDTO registerUser(UserRegistrationDTO user) throws UserAlreadyExistsException {
        ResponseDTO response = new ResponseDTO();
        Users user1 = repo.findByEmail(user.getEmail());
        Users user2 = repo.findByPhone(user.getPhone());
        if(user1 != null || user2 != null){
            throw new UserAlreadyExistsException("User already exists", HttpStatus.BAD_REQUEST);
        }else{
            user.setPassword(encoder.encode(user.getPassword()));
            Users newUser = mapper.map(user,Users.class);
            newUser.setCreatedAt(LocalDateTime.now());
            newUser.setRole(Role.USER);
            newUser = repo.save(newUser);

            ResponseEntity<ResponseDTO> responseDTO2 = cartClient.createCart(newUser.getId());
            response.setMessage("User added successfully");
            response.setData(mapper.map(newUser, UserDTO.class));
            response.setStatus(HttpStatus.OK);
            response.setTimestamp(LocalDateTime.now());
        }
        return response;
    }

    @Override
    public ResponseDTO registerAdmin(UserRegistrationDTO user) throws UserAlreadyExistsException {
        ResponseDTO response = new ResponseDTO();
        Users user1 = repo.findByEmail(user.getEmail());
        Users user2 = repo.findByPhone(user.getPhone());
        if(user1 != null || user2 != null){
            throw new UserAlreadyExistsException("User already exists", HttpStatus.BAD_REQUEST);
        }else{
            user.setPassword(encoder.encode(user.getPassword()));
            Users newUser = mapper.map(user,Users.class);
            newUser.setCreatedAt(LocalDateTime.now());
            newUser.setRole(Role.ADMIN);
            newUser = repo.save(newUser);
            response.setMessage("Admin added successfully");
            response.setData(mapper.map(newUser, UserDTO.class));
            response.setStatus(HttpStatus.OK);
            response.setTimestamp(LocalDateTime.now());
        }
        return response;
    }

    @Override
    public ResponseDTO getUserInfo(String email) throws UserNotFoundException {
        ResponseDTO response = new ResponseDTO();
        Users user1 = repo.findByEmail(email);
        if(user1 == null){
            throw new UserNotFoundException("User Not found", HttpStatus.NOT_FOUND);
        }else{
            response.setMessage("User details fetched successfully");
            response.setData(mapper.map(user1, UserDTO.class));
            response.setStatus(HttpStatus.OK);
            response.setTimestamp(LocalDateTime.now());
        }
        return response;
    }

    @Override
    public ResponseDTO loginUser(UserLoginDTO user) throws UserNotFoundException, TokenException {
        ResponseDTO response = new ResponseDTO();
        Authentication authentication = authManager.authenticate(new UsernamePasswordAuthenticationToken(user.getEmail(), user.getPassword()));
        Role r = repo.getRoleFromEmail(user.getEmail());
        if (authentication.isAuthenticated() && r.equals(Role.USER)) {
            response.setMessage("Login successful");
            RefreshToken token = refreshTokenService.getToken(user.getEmail());
            if(token == null) token = refreshTokenService.createRefreshToken(user.getEmail());
            else{
                if(refreshTokenService.isExpired(token.getToken())){
                    token = refreshTokenService.extendExpiry(token.getToken());
                }
            }
            UserLoginResponseDTO dto = new UserLoginResponseDTO();
            dto.setJwtToken(jwtService.generateToken(user.getEmail(),Role.USER.toString()));
            dto.setRefreshToken(token.getToken());

            response.setData(dto);
            response.setStatus(HttpStatus.OK);
            response.setTimestamp(LocalDateTime.now());
            return response;
        } else {
            response.setMessage("Login Failed");
            response.setStatus(HttpStatus.BAD_REQUEST);
            response.setTimestamp(LocalDateTime.now());
            return response;
        }
    }

    @Override
    public ResponseDTO loginAdmin(UserLoginDTO user) throws UserNotFoundException, TokenException {
        ResponseDTO response = new ResponseDTO();
        Authentication authentication = authManager.authenticate(new UsernamePasswordAuthenticationToken(user.getEmail(), user.getPassword()));
        Role r = repo.getRoleFromEmail(user.getEmail());
        if (authentication.isAuthenticated() && r.equals(Role.ADMIN)) {
            response.setMessage("Login successful");
            RefreshToken token = refreshTokenService.getToken(user.getEmail());
            if(token == null) token = refreshTokenService.createRefreshToken(user.getEmail());
            else{
                if(refreshTokenService.isExpired(token.getToken())){
                    token = refreshTokenService.extendExpiry(token.getToken());
                }
            }
            UserLoginResponseDTO dto = new UserLoginResponseDTO();
            dto.setJwtToken(jwtService.generateToken(user.getEmail(),Role.ADMIN.toString()));
            dto.setRefreshToken(token.getToken());
            response.setData(dto);
            response.setStatus(HttpStatus.OK);
            response.setTimestamp(LocalDateTime.now());
            return response;
        } else {
            response.setMessage("Login Failed");
            response.setStatus(HttpStatus.BAD_REQUEST);
            response.setTimestamp(LocalDateTime.now());
            return response;
        }
    }

    @Override
    public ResponseDTO updateFirstName(String email, String firstName) throws UserNotFoundException {
        ResponseDTO response = new ResponseDTO();
        Users user = repo.findByEmail(email);
        if(user == null){
            throw new UserNotFoundException("Unable to find user",HttpStatus.NOT_FOUND);
        }
        else{
            repo.updateFirstName(email,firstName);
            response.setMessage("First Name updated successfully");
            response.setData(mapper.map(repo.findByEmail(email),UserDTO.class));
            response.setStatus(HttpStatus.OK);
            response.setTimestamp(LocalDateTime.now());
            return response;
        }
    }

    @Override
    public ResponseDTO updateLastName(String email, String lastName) throws UserNotFoundException {
        ResponseDTO response = new ResponseDTO();
        Users user = repo.findByEmail(email);
        if(user == null){
            throw new UserNotFoundException("Unable to find user",HttpStatus.NOT_FOUND);
        }
        else{
            int x = repo.updateLastName(email,lastName);
            response.setMessage("Last Name updated successfully");
            response.setData(mapper.map(repo.findByEmail(email),UserDTO.class));
            response.setStatus(HttpStatus.OK);
            response.setTimestamp(LocalDateTime.now());
            return response;
        }
    }

    @Override
    public ResponseDTO updatePhoneNumber(String email, Long phone) throws UserNotFoundException {
        ResponseDTO response = new ResponseDTO();
        Users user = repo.findByEmail(email);
        if(user == null){
            throw new UserNotFoundException("Unable to find user",HttpStatus.NOT_FOUND);
        }
        else{
            repo.updatePhone(email,phone);
            response.setMessage("Phone updated successfully");
            response.setData(mapper.map(repo.findByEmail(email),UserDTO.class));
            response.setStatus(HttpStatus.OK);
            response.setTimestamp(LocalDateTime.now());
            return response;
        }
    }

    @Override
    public ResponseDTO updatePassword(String email, String oldPassword,String newPassowrd) throws UserNotFoundException {
        ResponseDTO response = new ResponseDTO();
        Users user = repo.findByEmail(email);
        if(user == null){
            throw new UserNotFoundException("Unable to find user",HttpStatus.NOT_FOUND);
        }
        else{
            if(!encoder.matches(oldPassword, user.getPassword())){
                response.setMessage("Old Password incorrect");
                response.setData(mapper.map(repo.findByEmail(email),UserDTO.class));
                response.setStatus(HttpStatus.NOT_ACCEPTABLE);
                response.setTimestamp(LocalDateTime.now());
                return response;
            }
            repo.updatePassword(email, encoder.encode(newPassowrd));
            response.setMessage("Password updated successfully");
            response.setData(mapper.map(repo.findByEmail(email),UserDTO.class));
            response.setStatus(HttpStatus.OK);
            response.setTimestamp(LocalDateTime.now());
            return response;
        }
    }

    @Override
    public ResponseDTO deleteUser(String email) throws UserNotFoundException {
        ResponseDTO response = new ResponseDTO();
        Users user = repo.findByEmail(email);
        if(user == null){
            throw new UserNotFoundException("Unable to find user",HttpStatus.NOT_FOUND);
        }else{
            refreshTokenService.deleteRefreshToken(email);
            String message = "User profile for "+user.getEmail()+ " is deleted";
            repo.delete(user);
            response.setMessage(message);
            response.setStatus(HttpStatus.OK);
            response.setTimestamp(LocalDateTime.now());
            return response;
        }
    }

    @Override
    public ResponseDTO verifyUser(String userEmail,String authority) throws UserNotFoundException {
        ResponseDTO response = new ResponseDTO();
        VerificationDTO verificationDTO = new VerificationDTO();
        Users user = repo.findByEmail(userEmail);
        Role r = repo.getRoleFromEmail(userEmail);
        System.out.println(r);
        if (user != null && r.toString().equals(authority)) {
            verificationDTO.setUserEmail(userEmail);
            verificationDTO.setRole(r.toString());
            verificationDTO.setStatus(HttpStatus.OK);
            response.setMessage("User verified");
            response.setData(verificationDTO);
            response.setStatus(HttpStatus.OK);
            response.setTimestamp(LocalDateTime.now());
            return response;
        } else {
            verificationDTO.setUserEmail(userEmail);
            verificationDTO.setStatus(HttpStatus.UNAUTHORIZED);
            verificationDTO.setRole(r.toString());
            response.setMessage("User Not verified");
            response.setData(verificationDTO);
            response.setStatus(HttpStatus.OK);
            response.setTimestamp(LocalDateTime.now());
            return response;
        }
    }


}
