package com.bugtracking.validation;

import org.springframework.stereotype.Component;

import com.bugtracking.exception.BugTrackingException;
import com.bugtracking.repository.IDeveloperRepository;
import com.bugtracking.repository.ITestEngineerRepository;
import com.bugtracking.repository.IUserRepository;

@Component
public class UserValidator {

    private final IUserRepository userRepository;
    private final IDeveloperRepository developerRepository;
    private final ITestEngineerRepository testEngineerRepository;

    public UserValidator(IUserRepository userRepository, 
                        IDeveloperRepository developerRepository,
                        ITestEngineerRepository testEngineerRepository) {
        this.userRepository = userRepository;
        this.developerRepository = developerRepository;
        this.testEngineerRepository = testEngineerRepository;
    }

    public void validateUsernameUnique(String username) throws BugTrackingException {
        if (userRepository.existsByUserName(username)) {
            throw new BugTrackingException("Username '" + username + "' already exists.");
        }
    }

    public void validateDeveloperUsernameUnique(String username) throws BugTrackingException {
        if (developerRepository.existsByDevName(username)) {
            throw new BugTrackingException("Username already exists");
        }
    }

    public void validateDeveloperEmailUnique(String email) throws BugTrackingException {
        if (developerRepository.existsByUserEmail(email)) {
            throw new BugTrackingException("Email already exists");
        }
    }

    public void validateTestEngineerUsernameUnique(String username) throws BugTrackingException {
        if (testEngineerRepository.existsByTesterName(username)) {
            throw new BugTrackingException("Username already exists");
        }
    }

    public void validateTestEngineerEmailUnique(String email) throws BugTrackingException {
        if (testEngineerRepository.existsByUserEmail(email)) {
            throw new BugTrackingException("Email already exists");
        }
    }

    public void validateDeveloperUsernameUniqueForUpdate(String currentUsername, String newUsername) 
            throws BugTrackingException {
        if (!currentUsername.equals(newUsername) && developerRepository.existsByDevName(newUsername)) {
            throw new BugTrackingException("Username already exists");
        }
    }

    public void validateDeveloperEmailUniqueForUpdate(String currentEmail, String newEmail) 
            throws BugTrackingException {
        if (!currentEmail.equals(newEmail) && developerRepository.existsByUserEmail(newEmail)) {
            throw new BugTrackingException("Email already exists");
        }
    }
}
