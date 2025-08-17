package com.ecommerce.UserManagementService;

import com.ecommerce.UserManagementService.clients.CartClient;
import com.ecommerce.UserManagementService.dto.ResponseDTO;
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
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.UUID;

import static org.mockito.Mockito.when;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
public class UserTestsFailure {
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
