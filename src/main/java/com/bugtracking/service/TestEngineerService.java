package com.bugtracking.service;

import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.bugtracking.dto.ProjectResponseDto;
import com.bugtracking.dto.TestEngineerRequestDto;
import com.bugtracking.dto.TestEngineerResponseDto;
import com.bugtracking.entity.TestEngineer;
import com.bugtracking.exception.BugTrackingException;
import com.bugtracking.mapper.EntityMapper;
import com.bugtracking.repository.ITestEngineerRepository;
import com.bugtracking.util.PasswordManager;
import com.bugtracking.util.UserRole;
import com.bugtracking.validation.UserValidator;

@Service
public class TestEngineerService implements ITestEngineerService {

    private static final Logger logger = LoggerFactory.getLogger(TestEngineerService.class);

    private final ITestEngineerRepository testEngineerRepository;
    private final EntityMapper entityMapper;
    private final PasswordManager passwordManager;
    private final UserValidator userValidator;

    public TestEngineerService(ITestEngineerRepository testEngineerRepository, EntityMapper entityMapper,
                              PasswordManager passwordManager, UserValidator userValidator) {
        this.testEngineerRepository = testEngineerRepository;
        this.entityMapper = entityMapper;
        this.passwordManager = passwordManager;
        this.userValidator = userValidator;
    }

    @Override
    public TestEngineerResponseDto addTestEngineer(TestEngineerRequestDto request) throws BugTrackingException {
        logger.info("Adding new Test Engineer: {}", request.getUserName());

        userValidator.validateTestEngineerUsernameUnique(request.getUserName());
        userValidator.validateTestEngineerEmailUnique(request.getUserEmail());

        TestEngineer testEngineer = entityMapper.map(request, TestEngineer.class);
        testEngineer.setUserPassword(passwordManager.encode(request.getUserPassword()));
        testEngineer.setUserRole(UserRole.TEST_ENGINEER.getValue());

        TestEngineer saved = testEngineerRepository.save(testEngineer);
        logger.debug("Test Engineer saved successfully: {}", saved.getUserId());

        return entityMapper.map(saved, TestEngineerResponseDto.class);
    }

    @Override
    public TestEngineerResponseDto updateTestEngineer(TestEngineerRequestDto request)
            throws BugTrackingException {
        logger.info("Updating Test Engineer with ID: {}", request.getUserId());

        TestEngineer existing = testEngineerRepository.findById(request.getUserId()).orElseThrow(() -> {
            logger.error("Test Engineer not found with ID: {}", request.getUserId());
            return new BugTrackingException("Test Engineer not found");
        });

        TestEngineer updated = entityMapper.map(request, TestEngineer.class);
        updated.setUserId(existing.getUserId());

        TestEngineer saved = testEngineerRepository.save(updated);
        logger.debug("Test Engineer updated successfully: {}", saved.getUserId());

        return entityMapper.map(saved, TestEngineerResponseDto.class);
    }

    @Override
    public TestEngineerResponseDto getTestEngineerById(Integer userId) throws BugTrackingException {
        logger.info("Fetching Test Engineer by ID: {}", userId);

        return testEngineerRepository.findById(userId)
                .map(engineer -> entityMapper.map(engineer, TestEngineerResponseDto.class))
                .orElseThrow(() -> {
                    logger.error("Test Engineer not found with ID: {}", userId);
                    return new BugTrackingException("Test Engineer not found");
                });
    }

    @Override
    public List<TestEngineerResponseDto> getAllTestEngineers() {
        logger.info("Fetching all Test Engineers");

        List<TestEngineer> testEngineers = testEngineerRepository.findAll();
        logger.debug("Total Test Engineers found: {}", testEngineers.size());

        return testEngineers.stream()
                .map(engineer -> entityMapper.map(engineer, TestEngineerResponseDto.class))
                .collect(Collectors.toList());
    }

    @Override
    public List<ProjectResponseDto> getProjectsByTesterId(Integer userId) throws BugTrackingException {
        logger.info("Fetching projects for Test Engineer ID: {}", userId);

        TestEngineer testEngineer = testEngineerRepository.findById(userId).orElseThrow(() -> {
            logger.error("Test Engineer not found with ID: {}", userId);
            return new BugTrackingException("Test Engineer not found");
        });

        List<ProjectResponseDto> projects = testEngineer.getProjects().stream()
                .map(project -> entityMapper.map(project, ProjectResponseDto.class))
                .collect(Collectors.toList());

        logger.debug("Projects found for tester {}: {}", userId, projects.size());
        return projects;
    }

    @Override
    public List<TestEngineerResponseDto> findBySpecialization(String specialization) {
        logger.info("Fetching Test Engineers with specialization: {}", specialization);
        List<TestEngineer> engineers = testEngineerRepository.findBySpecialization(specialization);
        return engineers.stream()
                .map(engineer -> entityMapper.map(engineer, TestEngineerResponseDto.class))
                .collect(Collectors.toList());
    }
}