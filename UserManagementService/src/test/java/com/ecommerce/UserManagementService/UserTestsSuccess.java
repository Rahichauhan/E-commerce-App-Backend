package com.ecommerce.UserManagementService;

import com.ecommerce.UserManagementService.clients.CartClient;
import com.ecommerce.UserManagementService.dto.ResponseDTO;
import com.ecommerce.UserManagementService.dto.UserDTO;
import com.ecommerce.UserManagementService.dto.UserRegistrationDTO;
import com.ecommerce.UserManagementService.dto.VerificationDTO;
import com.ecommerce.UserManagementService.exception.UserAlreadyExistsException;
import com.ecommerce.UserManagementService.exception.UserNotFoundException;
import com.ecommerce.UserManagementService.model.Role;
import com.ecommerce.UserManagementService.model.Users;
import com.ecommerce.UserManagementService.repository.UserRepository;
import com.ecommerce.UserManagementService.service.UserServiceIMPL;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.matches;
import static org.mockito.Mockito.when;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
public class UserTestsSuccess {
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
