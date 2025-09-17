package com.ecommerce.UserManagementService;

import com.ecommerce.UserManagementService.clients.CartClient;
import com.ecommerce.UserManagementService.dto.*;
import com.ecommerce.UserManagementService.exception.TokenException;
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
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Collections;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
public class UserTestsSuccess {
    private static final ModelMapper modelMapper = new ModelMapper();
    @Mock
    private UserRepository repository;

    @Mock
    private BCryptPasswordEncoder encoder;

    @Mock
    private ModelMapper mapper;

    @Mock
    private CartClient cartClient;

    @Mock
    private JWTService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private UserServiceIMPL service;

    @Test
    public void testAddUser() throws UserAlreadyExistsException {
        UserRegistrationDTO regDTO = new UserRegistrationDTO("Sujyot","Kothale","sujyot@gmail.com",9988776655L,"123456");
        Users user = modelMapper.map(regDTO,Users.class);
        Users ans = modelMapper.map(regDTO,Users.class);
        ans.setId(UUID.randomUUID());

        when(mapper.map(regDTO,Users.class)).thenReturn(user);
        when(mapper.map(ans,UserDTO.class)).thenReturn(modelMapper.map(ans,UserDTO.class));
        when(repository.save(user)).thenReturn(ans);
        when(repository.findByEmail(user.getEmail())).thenReturn(null);
        when(repository.findByPhone(user.getPhone())).thenReturn(null);
        when(cartClient.createCart(ans.getId())).thenReturn(new ResponseEntity<>(new ResponseDTO(), HttpStatus.OK));

        ResponseDTO response = service.registerUser(regDTO);
        Assertions.assertEquals(ans.getId(),((UserDTO) response.getData()).getId());
    }

    @Test
    public void testAddAdmin() throws UserAlreadyExistsException {
        UserRegistrationDTO regDTO = new UserRegistrationDTO("Sujyot","Kothale","sujyot@gmail.com",9988776655L,"123456");
        Users user = modelMapper.map(regDTO,Users.class);
        Users ans = modelMapper.map(regDTO,Users.class);
        ans.setId(UUID.randomUUID());

        when(mapper.map(regDTO,Users.class)).thenReturn(user);
        when(mapper.map(ans,UserDTO.class)).thenReturn(modelMapper.map(ans,UserDTO.class));
        when(repository.save(user)).thenReturn(ans);
        when(repository.findByEmail(user.getEmail())).thenReturn(null);
        when(repository.findByPhone(user.getPhone())).thenReturn(null);

        ResponseDTO response = service.registerAdmin(regDTO);
        Assertions.assertEquals(ans.getId(),((UserDTO) response.getData()).getId());
    }

    @Test
    public void testLoginUserSuccess() throws UserNotFoundException, TokenException {
        String email = "sujyot@gmail.com";
        String password = "123456";
        UserLoginDTO userLoginDTO = new UserLoginDTO(email,password);

        Authentication authenticatedUser = new UsernamePasswordAuthenticationToken(
                email, password, Collections.singletonList(new SimpleGrantedAuthority("USER"))
        );
        when(repository.getRoleFromEmail(email)).thenReturn(Role.USER);
        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authenticatedUser);
        when(jwtService.generateToken(email,Role.USER.toString())).thenReturn("1234567890");
        ResponseDTO responseDTO = service.loginUser(userLoginDTO);
        Assertions.assertEquals(HttpStatus.OK,responseDTO.getStatus());
    }

    @Test
    public void testLoginAdminSuccess() throws UserNotFoundException, TokenException {
        String email = "sujyot@gmail.com";
        String password = "123456";
        UserLoginDTO userLoginDTO = new UserLoginDTO(email,password);

        Authentication authenticatedUser = new UsernamePasswordAuthenticationToken(
                email, password, Collections.singletonList(new SimpleGrantedAuthority("ADMIN"))
        );
        when(repository.getRoleFromEmail(email)).thenReturn(Role.ADMIN);
        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authenticatedUser);
        when(jwtService.generateToken(email,Role.ADMIN.toString())).thenReturn("1234567890");
        ResponseDTO responseDTO = service.loginAdmin(userLoginDTO);
        Assertions.assertEquals(HttpStatus.OK,responseDTO.getStatus());
    }



    @Test
    public void testGetUserInfo() throws UserNotFoundException {
        String email = "sujyot@gmail.com";
        Users user = new Users();
        user.setRole(Role.USER);
        user.setEmail(email);

        when(mapper.map(user,UserDTO.class)).thenReturn(modelMapper.map(user,UserDTO.class));
        when(repository.findByEmail(email)).thenReturn(user);

        ResponseDTO responseDTO = service.getUserInfo(email);
        Assertions.assertEquals(email,((UserDTO) responseDTO.getData()).getEmail());
    }

    @Test
    public void testUpdateFirstName() throws UserNotFoundException {
        String email = "sujyot@gmail.com";
        String fName = "Sujyot";
        String newFName = "Siddharth";

        Users user = new Users();
        user.setRole(Role.USER);
        user.setEmail(email);
        user.setFirstName(newFName);

        when(mapper.map(user,UserDTO.class)).thenReturn(modelMapper.map(user,UserDTO.class));
        when(repository.updateFirstName(email,newFName)).thenReturn(1);
        when(repository.findByEmail(email)).thenReturn(user);

        ResponseDTO responseDTO = service.updateFirstName(email,newFName);
        Assertions.assertEquals(newFName,((UserDTO) responseDTO.getData()).getFirstName());
    }

    @Test
    public void testUpdateLastName() throws UserNotFoundException {
        String email = "sujyot@gmail.com";
        String lName = "Kothale";
        String newLName = "Shukla";

        Users user = new Users();
        user.setRole(Role.USER);
        user.setEmail(email);
        user.setLastName(newLName);


        when(mapper.map(user,UserDTO.class)).thenReturn(modelMapper.map(user,UserDTO.class));
        when(repository.updateLastName(email,newLName)).thenReturn(1);
        when(repository.findByEmail(email)).thenReturn(user);

        ResponseDTO responseDTO = service.updateLastName(email,newLName);
        Assertions.assertEquals(newLName,((UserDTO) responseDTO.getData()).getLastName());
    }

    @Test
    public void testUpdatePhone() throws UserNotFoundException {
        String email = "sujyot@gmail.com";
        Long newPhone = 9988776655L;;

        Users user = new Users();
        user.setRole(Role.USER);
        user.setEmail(email);
        user.setPhone(newPhone);

        when(mapper.map(user,UserDTO.class)).thenReturn(modelMapper.map(user,UserDTO.class));
        when(repository.updatePhone(email,newPhone)).thenReturn(1);
        when(repository.findByEmail(email)).thenReturn(user);

        ResponseDTO responseDTO = service.updatePhoneNumber(email,newPhone);
        Assertions.assertEquals(newPhone,((UserDTO) responseDTO.getData()).getPhone());
    }

    @Test
    public void testUpdatePassword() throws UserNotFoundException {
        String email = "sujyot@gmail.com";
        String oldPass = "123456";
        String newPass = "1234556789";
        Users user = new Users();
        user.setRole(Role.USER);
        user.setEmail(email);
        user.setPassword(oldPass);

        when(encoder.encode(anyString())).thenReturn(newPass);
        when(encoder.matches(anyString(),anyString())).thenReturn(true);
        when(mapper.map(user,UserDTO.class)).thenReturn(modelMapper.map(user,UserDTO.class));
        when(repository.updatePassword(anyString(),anyString())).thenReturn(1);
        when(repository.findByEmail(email)).thenReturn(user);

        ResponseDTO responseDTO = service.updatePassword(email,oldPass,newPass);
        Assertions.assertEquals(HttpStatus.OK,responseDTO.getStatus());
    }

    @Test
    public void deleteUserSuccessfully() throws UserNotFoundException {
        String email = "sujyot@gmail.com";

        Users user = new Users();
        user.setRole(Role.USER);
        user.setEmail(email);

        when(repository.findByEmail(email)).thenReturn(user);

        ResponseDTO responseDTO = service.deleteUser(email);
        Assertions.assertEquals(HttpStatus.OK,responseDTO.getStatus());
    }

    @Test
    public void verifyCorrectUser() throws UserNotFoundException {
        String email = "sujyot@gmail.com";
        String role = "USER";

        Users user = new Users();
        user.setRole(Role.USER);
        user.setEmail(email);

        when(repository.getRoleFromEmail(email)).thenReturn(Role.USER);
        when(repository.findByEmail(email)).thenReturn(user);

        ResponseDTO responseDTO = service.verifyUser(email,role);
        Assertions.assertEquals(Role.USER.toString(),((VerificationDTO) responseDTO.getData()).getRole());
        Assertions.assertEquals(HttpStatus.OK,((VerificationDTO) responseDTO.getData()).getStatus());
    }

}
