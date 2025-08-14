package com.ecommerce.UserManagementService;

import com.ecommerce.UserManagementService.clients.CartClient;
import com.ecommerce.UserManagementService.dto.ResponseDTO;
import com.ecommerce.UserManagementService.dto.UserDTO;
import com.ecommerce.UserManagementService.dto.UserRegistrationDTO;
import com.ecommerce.UserManagementService.exception.UserAlreadyExistsException;
import com.ecommerce.UserManagementService.exception.UserNotFoundException;
import com.ecommerce.UserManagementService.model.Role;
import com.ecommerce.UserManagementService.model.Users;
import com.ecommerce.UserManagementService.repository.UserRepository;
import com.ecommerce.UserManagementService.service.UserService;
import com.ecommerce.UserManagementService.service.impl.EComUserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.matches;
import static org.mockito.Mockito.when;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
public class UserTests {
    private static final ModelMapper modelMapper = new ModelMapper();
    @Mock
    private UserRepository repository;

    @Mock
    private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    @Mock
    private ModelMapper mapper;

    @Mock
    private CartClient cartClient;

    @InjectMocks
    private EComUserService service;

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

}
