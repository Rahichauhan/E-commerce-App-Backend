package com.ecommerce.UserManagementService;

import com.ecommerce.UserManagementService.clients.CartClient;
import com.ecommerce.UserManagementService.dto.*;
import com.ecommerce.UserManagementService.exception.UserAlreadyExistsException;
import com.ecommerce.UserManagementService.exception.UserNotFoundException;
import com.ecommerce.UserManagementService.model.Role;
import com.ecommerce.UserManagementService.model.Users;
import com.ecommerce.UserManagementService.repository.UserRepository;
import com.ecommerce.UserManagementService.service.JWTService;
import com.ecommerce.UserManagementService.service.UserServiceIMPL;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Collections;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
public class UserTestsFailure {
    private static final ModelMapper modelMapper = new ModelMapper();
    @Mock
    private UserRepository repository;
    @Mock
    private JWTService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    @Mock
    private ModelMapper mapper;

    @Mock
    private CartClient cartClient;

    @InjectMocks
    private UserServiceIMPL service;

    @Test
    public void testAddUserWhichExists() throws UserAlreadyExistsException {
        UserRegistrationDTO regDTO = new UserRegistrationDTO("Sujyot","Kothale","sujyot@gmail.com",9988776655L,"123456");
        Users user = modelMapper.map(regDTO,Users.class);
        Users ans = modelMapper.map(regDTO,Users.class);
        ans.setId(UUID.randomUUID());
        when(repository.findByEmail(user.getEmail())).thenReturn(ans);
        when(repository.findByPhone(user.getPhone())).thenReturn(ans);

        Assertions.assertThrows(UserAlreadyExistsException.class,()->service.registerUser(regDTO));
    }
    @Test
    public void testAddAdminWhichExists() throws UserAlreadyExistsException {
        UserRegistrationDTO regDTO = new UserRegistrationDTO("Sujyot","Kothale","sujyot@gmail.com",9988776655L,"123456");
        Users user = modelMapper.map(regDTO,Users.class);
        Users ans = modelMapper.map(regDTO,Users.class);
        ans.setId(UUID.randomUUID());
        when(repository.findByEmail(user.getEmail())).thenReturn(ans);
        when(repository.findByPhone(user.getPhone())).thenReturn(ans);

        Assertions.assertThrows(UserAlreadyExistsException.class,()->service.registerAdmin(regDTO));
    }

    @Test
    public void testGetUserInfoFailure() throws UserNotFoundException {
        String email = "sujyot@gmail.com";

        Users user = new Users();
        user.setRole(Role.USER);
        user.setEmail(email);

        when(repository.findByEmail(email)).thenReturn(null);
        Assertions.assertThrows(UserNotFoundException.class,()->service.getUserInfo(email));
    }

    @Test
    public void testLoginUserFailureWrongPassword() throws UserNotFoundException {
        String email = "sujyot@gmail.com";
        String password = "123456";
        UserLoginDTO userLoginDTO = new UserLoginDTO(email,password);

        Authentication authenticatedUser = new UsernamePasswordAuthenticationToken(
                email, password, Collections.singletonList(new SimpleGrantedAuthority("USER"))
        );
        when(authenticationManager.authenticate(Mockito.any(Authentication.class))).thenThrow(new BadCredentialsException("Bad credentials"));
        Assertions.assertThrows(BadCredentialsException.class,()->service.loginUser(userLoginDTO));
    }
    @Test
    public void testLoginUserFailureWrongRole() throws UserNotFoundException {
        String email = "sujyot@gmail.com";
        String password = "123456";
        UserLoginDTO userLoginDTO = new UserLoginDTO(email,password);

        Authentication authenticatedUser = new UsernamePasswordAuthenticationToken(
                email, password, Collections.singletonList(new SimpleGrantedAuthority("USER"))
        );
        when(repository.getRoleFromEmail(email)).thenReturn(Role.ADMIN);
        when(authenticationManager.authenticate(Mockito.any(Authentication.class))).thenReturn(authenticatedUser);
        ResponseDTO responseDTO = service.loginUser(userLoginDTO);
        Assertions.assertEquals(HttpStatus.BAD_REQUEST,responseDTO.getStatus());
    }


    @Test
    public void testLoginAdminFailureWrongPassword() throws UserNotFoundException {
        String email = "sujyot@gmail.com";
        String password = "123456";
        UserLoginDTO userLoginDTO = new UserLoginDTO(email,password);

        Authentication authenticatedUser = new UsernamePasswordAuthenticationToken(
                email, password, Collections.singletonList(new SimpleGrantedAuthority("ADMIN"))
        );
        when(authenticationManager.authenticate(Mockito.any(Authentication.class))).thenThrow(new BadCredentialsException("Bad credentials"));
        Assertions.assertThrows(BadCredentialsException.class,()->service.loginAdmin(userLoginDTO));
    }
    @Test
    public void testLoginAdminFailureWrongRole() throws UserNotFoundException {
        String email = "sujyot@gmail.com";
        String password = "123456";
        UserLoginDTO userLoginDTO = new UserLoginDTO(email,password);

        Authentication authenticatedUser = new UsernamePasswordAuthenticationToken(
                email, password, Collections.singletonList(new SimpleGrantedAuthority("ADMIN"))
        );
        when(repository.getRoleFromEmail(email)).thenReturn(Role.USER);
        when(authenticationManager.authenticate(Mockito.any(Authentication.class))).thenReturn(authenticatedUser);
        ResponseDTO responseDTO = service.loginAdmin(userLoginDTO);
        Assertions.assertEquals(HttpStatus.BAD_REQUEST,responseDTO.getStatus());
    }

    @Test
    public void testUpdateFirstNameFailure() throws UserNotFoundException {
        String email = "sujyot@gmail.com";
        when(repository.findByEmail(email)).thenReturn(null);
        Assertions.assertThrows(UserNotFoundException.class,()->service.updateFirstName(email,"newFName"));
    }

    @Test
    public void testUpdateLastNameFailure() throws UserNotFoundException {
        String email = "sujyot@gmail.com";
        when(repository.findByEmail(email)).thenReturn(null);
        Assertions.assertThrows(UserNotFoundException.class,()->service.updateLastName(email,"newLName"));
    }
    @Test
    public void testUpdatePhoneFailure() throws UserNotFoundException {
        String email = "sujyot@gmail.com";
        when(repository.findByEmail(email)).thenReturn(null);
        Assertions.assertThrows(UserNotFoundException.class,()->service.updatePhoneNumber(email,7685948327L));
    }

    @Test
    public void testUpdatePasswordFailure() throws UserNotFoundException {
        String email = "sujyot@gmail.com";
        when(repository.findByEmail(email)).thenReturn(null);
        Assertions.assertThrows(UserNotFoundException.class,()->service.updatePassword(email,"123456","12345678"));
    }

    @Test
    public void testDeleteUserFailure() throws UserNotFoundException {
        String email = "sujyot@gmail.com";
        when(repository.findByEmail(email)).thenReturn(null);
        Assertions.assertThrows(UserNotFoundException.class,()->service.deleteUser(email));
    }

    @Test
    public void testUpdatePasswordFailureForWorngPass() throws UserNotFoundException {
        String email = "sujyot@gmail.com";
        String oldPass = "123456";
        String newPass = "1234556789";

        Users user = new Users();
        user.setRole(Role.USER);
        user.setEmail(email);
        user.setPassword(oldPass);
        when(encoder.matches(anyString(),anyString())).thenReturn(false);
        when(mapper.map(user,UserDTO.class)).thenReturn(modelMapper.map(user,UserDTO.class));
        when(repository.findByEmail(email)).thenReturn(user);
        ResponseDTO responseDTO = service.updatePassword(email,oldPass,newPass);
        Assertions.assertEquals(HttpStatus.NOT_ACCEPTABLE,responseDTO.getStatus());
    }

    @Test
    public void verifyWrongUser() throws UserNotFoundException {
        String email = "sujyot@gmail.com";
        String role = "ADMIN";

        Users user = new Users();

        user.setEmail(email);
        user.setRole(Role.USER);

        when(repository.getRoleFromEmail(email)).thenReturn(Role.USER);
        when(repository.findByEmail(email)).thenReturn(user);

        ResponseDTO responseDTO = service.verifyUser(email,role);
        Assertions.assertEquals(Role.USER.toString(),((VerificationDTO) responseDTO.getData()).getRole());
        Assertions.assertEquals(HttpStatus.UNAUTHORIZED,((VerificationDTO) responseDTO.getData()).getStatus());
    }
}
