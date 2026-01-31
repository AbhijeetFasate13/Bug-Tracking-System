package com.bugtracking.service;

import com.bugtracking.dto.UserRequestDto;
import com.bugtracking.dto.UserResponseDto;
import com.bugtracking.entity.User;
import com.bugtracking.exception.BugTrackingException;
import com.bugtracking.repository.IUserRepository;

import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService implements IUserService {

	private static final Logger logger = LoggerFactory.getLogger(UserService.class);

	private final IUserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final ModelMapper modelMapper;

	// Stores the username of the currently logged-in user
	private String loggedInUserName = null;

	public UserService(IUserRepository userRepository, PasswordEncoder passwordEncoder, ModelMapper modelMapper) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.modelMapper = modelMapper; 
	}

	// Registers a new user
	@Override
	public UserResponseDto registerUser(UserRequestDto userDto) throws BugTrackingException {
		logger.info("Attempting to register user: {}", userDto.getUserName());

		if (userRepository.existsByUserName(userDto.getUserName())) {
			logger.warn("Username already exists: {}", userDto.getUserName());
			throw new BugTrackingException("Username '" + userDto.getUserName() + "' already exists.");
		}

		User user = modelMapper.map(userDto, User.class);
		user.setUserPassword(passwordEncoder.encode(userDto.getUserPassword()));

		User savedUser = userRepository.save(user);
		logger.debug("User registered successfully: {}", savedUser.getUserName());

		return modelMapper.map(savedUser, UserResponseDto.class);
	}

	// Authenticates a user and initiates a session
	@Override
	public UserResponseDto signIn(String userName, String password) throws BugTrackingException {
		logger.info("Attempting login for user: {}", userName);

		Optional<User> userOpt = userRepository.findByUserName(userName);
		if (userOpt.isEmpty()) {
			logger.error("Login failed: user not found - {}", userName);
			throw new BugTrackingException("User '" + userName + "' not found.");
		}

		User user = userOpt.get();
		if (!passwordEncoder.matches(password, user.getUserPassword())) {
			logger.error("Login failed: invalid password for user - {}", userName);
			throw new BugTrackingException("Invalid password for user '" + userName + "'.");
		}

		loggedInUserName = userName;
		logger.debug("User logged in successfully: {}", userName);
		return modelMapper.map(user, UserResponseDto.class);
	}

	// Ends the current user session
	@Override
	public String signOut() {
		if (loggedInUserName == null) {
			logger.info("Sign-out attempted with no active session");
			return "No user is currently signed in.";
		}

		String user = loggedInUserName;
		loggedInUserName = null;
		logger.debug("User signed out successfully: {}", user);
		return "User '" + user + "' signed out successfully.";
	}
}