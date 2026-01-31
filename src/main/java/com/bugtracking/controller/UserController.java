package com.bugtracking.controller;

import com.bugtracking.dto.UserRequestDto;
import com.bugtracking.dto.UserResponseDto;
import com.bugtracking.exception.BugTrackingException;
import com.bugtracking.service.IUserService;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@CrossOrigin(origins = "http://localhost:5174")

@RequestMapping("/api/users")
@Tag(name = "User Controller", description = "APIs for user registration, login, and logout")
public class UserController {

	private static final Logger logger = LoggerFactory.getLogger(UserController.class);

	private final IUserService userService;

	public UserController(IUserService userService) {
		this.userService = userService;
	}

	// Registers a new user account
	@PostMapping("/register")
	@Operation(summary = "Register New User", description = "Create a new user account")
	public ResponseEntity<UserResponseDto> registerUser(@Valid @RequestBody UserRequestDto userDto)
			throws BugTrackingException {
		logger.info("Register User API called");
		return ResponseEntity.ok(userService.registerUser(userDto));
	}

	// Authenticates user and starts a session
	@PostMapping("/login")
	@Operation(summary = "User Login", description = "Authenticate user and start session")
	public ResponseEntity<UserResponseDto> login(@RequestParam String userName, @RequestParam String password)
			throws BugTrackingException {
		logger.info("Login API called");
		return ResponseEntity.ok(userService.signIn(userName, password));
	}

	// Ends the current user session
	@PostMapping("/logout")
	@Operation(summary = "User Logout", description = "End user session")
	public ResponseEntity<String> logout() throws BugTrackingException {
		logger.info("Logout API called");
		return ResponseEntity.ok(userService.signOut());
	}
}