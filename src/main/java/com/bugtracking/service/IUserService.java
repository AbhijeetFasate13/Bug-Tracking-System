package com.bugtracking.service;

import com.bugtracking.dto.UserRequestDto;
import com.bugtracking.dto.UserResponseDto;

public interface IUserService {

	// Registers a new user
	UserResponseDto registerUser(UserRequestDto userDto);

	// Authenticates a user and initiates a session
	UserResponseDto signIn(String userName, String password);

	// Ends the current user session
	String signOut();
}