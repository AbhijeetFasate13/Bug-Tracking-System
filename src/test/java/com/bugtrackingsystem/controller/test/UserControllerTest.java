package com.bugtrackingsystem.controller.test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import com.bugtracking.controller.UserController;
import com.bugtracking.dto.UserRequestDto;
import com.bugtracking.dto.UserResponseDto;
import com.bugtracking.exception.BugTrackingException;
import com.bugtracking.service.IUserService;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private IUserService userService;

    @InjectMocks
    private UserController userController;

    @Test
    void testRegisterUser_Failure() throws BugTrackingException {
        UserRequestDto userDto = new UserRequestDto();
        when(userService.registerUser(userDto)).thenThrow(new BugTrackingException("Registration failed"));

        assertThrows(BugTrackingException.class, () -> userController.registerUser(userDto));
    }

    @Test
    void testLogin_InvalidCredentials_ShouldThrowException() throws BugTrackingException {
        String userName = "invalidUser";
        String password = "wrongPassword";
        when(userService.signIn(userName, password)).thenThrow(new BugTrackingException("Invalid credentials"));

        assertThrows(BugTrackingException.class, () -> userController.login(userName, password));
    }

    @Test
    void testLogout_Failure() throws BugTrackingException {
        when(userService.signOut()).thenThrow(new BugTrackingException("Logout failed"));

        assertThrows(BugTrackingException.class, () -> userController.logout());
    }
}