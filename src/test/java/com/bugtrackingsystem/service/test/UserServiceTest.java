package com.bugtrackingsystem.service.test;



import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.bugtracking.dto.UserRequestDto;
import com.bugtracking.mapper.EntityMapper;
import com.bugtracking.util.PasswordManager;
import com.bugtracking.validation.UserValidator;
import com.bugtracking.dto.UserResponseDto;
import com.bugtracking.entity.User;
import com.bugtracking.exception.BugTrackingException;
import com.bugtracking.repository.IUserRepository;
import com.bugtracking.service.UserService;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private IUserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private EntityMapper entityMapper;

    @Mock
    private PasswordManager passwordManager;

    @Mock
    private UserValidator userValidator;

    @InjectMocks
    private UserService userService;

    private UserRequestDto requestDTO;
    private User user;
    private UserResponseDto responseDTO;

    @BeforeEach
    void setup() {
        requestDTO = new UserRequestDto(
                "John Doe",
                "securePass123",
                "john@example.com",
                "9876543210",
                "Developer"
        );

        user = new User();
        user.setUserId(1);
        user.setUserName("John Doe");
        user.setUserPassword("encodedPass");
        user.setUserEmail("john@example.com");
        user.setUserContact("9876543210");
        user.setUserRole("Developer");

        responseDTO = new UserResponseDto(1L, "John Doe", "john@example.com", "Developer");
    }

    @Test
    void testRegisterUser_Success() {
        when(entityMapper.map(requestDTO, User.class)).thenReturn(user);
        when(passwordManager.encode("securePass123")).thenReturn("encodedPass");
        when(userRepository.save(user)).thenReturn(user);
        when(entityMapper.map(user, UserResponseDto.class)).thenReturn(responseDTO);

        UserResponseDto result = userService.registerUser(requestDTO);

        assertNotNull(result);
        assertEquals("John Doe", result.getUserName());
        verify(userRepository).save(user);
    }

    @Test
    void testRegisterUser_UsernameAlreadyExists() throws Exception {
        org.mockito.Mockito.doThrow(new com.bugtracking.exception.BugTrackingException("Username 'John Doe' already exists."))
            .when(userValidator).validateUsernameUnique("John Doe");

        assertThrows(BugTrackingException.class, () ->
                userService.registerUser(requestDTO));
    }

    @Test
    void testSignIn_Success() {
        when(userRepository.findByUserName("John Doe")).thenReturn(Optional.of(user));
        when(passwordManager.matches("securePass123", "encodedPass")).thenReturn(true);
        when(entityMapper.map(user, UserResponseDto.class)).thenReturn(responseDTO);

        UserResponseDto result = userService.signIn("John Doe", "securePass123");

        assertEquals("John Doe", result.getUserName());
    }

    @Test
    void testSignIn_UserNotFound() {
        when(userRepository.findByUserName("Unknown")).thenReturn(Optional.empty());

        assertThrows(BugTrackingException.class, () ->
                userService.signIn("Unknown", "securePass123"));
    }

    @Test
    void testSignIn_InvalidPassword() {
        when(userRepository.findByUserName("John Doe")).thenReturn(Optional.of(user));
        when(passwordManager.matches("wrongPass", "encodedPass")).thenReturn(false);

        assertThrows(BugTrackingException.class, () ->
                userService.signIn("John Doe", "wrongPass"));
    }


    @Test
    void testSignOut_WhenNotLoggedIn() {
        String result = userService.signOut();

        assertEquals("User signed out successfully.", result);
    }
}