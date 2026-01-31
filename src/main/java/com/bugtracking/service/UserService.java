package com.bugtracking.service;

import com.bugtracking.dto.UserRequestDto;
import com.bugtracking.dto.UserResponseDto;
import com.bugtracking.entity.User;
import com.bugtracking.exception.BugTrackingException;
import com.bugtracking.mapper.EntityMapper;
import com.bugtracking.repository.IUserRepository;
import com.bugtracking.util.PasswordManager;
import com.bugtracking.validation.UserValidator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService implements IUserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final IUserRepository userRepository;
    private final PasswordManager passwordManager;
    private final EntityMapper entityMapper;
    private final UserValidator userValidator;

    public UserService(IUserRepository userRepository, PasswordManager passwordManager, 
                      EntityMapper entityMapper, UserValidator userValidator) {
        this.userRepository = userRepository;
        this.passwordManager = passwordManager;
        this.entityMapper = entityMapper;
        this.userValidator = userValidator;
    }

    @Override
    public UserResponseDto registerUser(UserRequestDto userDto) throws BugTrackingException {
        logger.info("Attempting to register user: {}", userDto.getUserName());

        userValidator.validateUsernameUnique(userDto.getUserName());

        User user = entityMapper.map(userDto, User.class);
        user.setUserPassword(passwordManager.encode(userDto.getUserPassword()));

        User savedUser = userRepository.save(user);
        logger.debug("User registered successfully: {}", savedUser.getUserName());

        return entityMapper.map(savedUser, UserResponseDto.class);
    }

    @Override
    public UserResponseDto signIn(String userName, String password) throws BugTrackingException {
        logger.info("Attempting login for user: {}", userName);

        Optional<User> userOpt = userRepository.findByUserName(userName);
        if (userOpt.isEmpty()) {
            logger.error("Login failed: user not found - {}", userName);
            throw new BugTrackingException("User '" + userName + "' not found.");
        }

        User user = userOpt.get();
        if (!passwordManager.matches(password, user.getUserPassword())) {
            logger.error("Login failed: invalid password for user - {}", userName);
            throw new BugTrackingException("Invalid password for user '" + userName + "'.");
        }

        logger.debug("User logged in successfully: {}", userName);
        return entityMapper.map(user, UserResponseDto.class);
    }

    @Override
    public String signOut() {
        logger.info("Sign-out initiated");
        return "User signed out successfully.";
    }
}