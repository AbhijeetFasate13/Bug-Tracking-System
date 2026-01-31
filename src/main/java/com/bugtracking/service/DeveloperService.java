package com.bugtracking.service;

import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.bugtracking.dto.*;
import com.bugtracking.entity.Developer;
import com.bugtracking.exception.BugTrackingException;
import com.bugtracking.mapper.EntityMapper;
import com.bugtracking.repository.IDeveloperRepository;
import com.bugtracking.util.PasswordManager;
import com.bugtracking.util.UserRole;
import com.bugtracking.validation.UserValidator;

@Service
public class DeveloperService implements IDeveloperService {

    private static final Logger logger = LoggerFactory.getLogger(DeveloperService.class);

    private final IDeveloperRepository developerRepository;
    private final EntityMapper entityMapper;
    private final PasswordManager passwordManager;
    private final UserValidator userValidator;

    public DeveloperService(IDeveloperRepository developerRepository, EntityMapper entityMapper,
                           PasswordManager passwordManager, UserValidator userValidator) {
        this.developerRepository = developerRepository;
        this.entityMapper = entityMapper;
        this.passwordManager = passwordManager;
        this.userValidator = userValidator;
    }

    @Override
    public DeveloperResponseDto addDeveloper(DeveloperRequestDto request) throws BugTrackingException {
        logger.info("Adding new developer: {}", request.getUserName());

        userValidator.validateDeveloperUsernameUnique(request.getUserName());
        userValidator.validateDeveloperEmailUnique(request.getUserEmail());

        Developer developer = entityMapper.map(request, Developer.class);
        developer.setUserPassword(passwordManager.encode(request.getUserPassword()));
        developer.setUserRole(UserRole.DEVELOPER.getValue());

        Developer saved = developerRepository.save(developer);
        logger.debug("Developer saved successfully: {}", saved.getUserId());

        return entityMapper.map(saved, DeveloperResponseDto.class);
    }

    @Override
    public DeveloperResponseDto updateDeveloper(DeveloperRequestDto request) throws BugTrackingException {
        logger.info("Updating developer with ID: {}", request.getUserId());

        Developer existing = developerRepository.findById(request.getUserId()).orElseThrow(() -> {
            logger.error("Developer not found with ID: {}", request.getUserId());
            return new BugTrackingException("Developer not found");
        });

        userValidator.validateDeveloperUsernameUniqueForUpdate(existing.getUserName(), request.getUserName());
        userValidator.validateDeveloperEmailUniqueForUpdate(existing.getUserEmail(), request.getUserEmail());

        entityMapper.map(request, existing);
        existing.setUserPassword(passwordManager.encode(existing.getUserPassword()));
        existing.setUserRole(existing.getUserRole());

        Developer saved = developerRepository.save(existing);
        logger.debug("Developer updated successfully: {}", saved.getUserId());

        return entityMapper.map(saved, DeveloperResponseDto.class);
    }

    @Override
    public DeveloperResponseDto getDeveloperById(Integer developerId) throws BugTrackingException {
        logger.info("Fetching developer by ID: {}", developerId);

        Developer developer = developerRepository.findById(developerId).orElseThrow(() -> {
            logger.error("Developer not found with ID: {}", developerId);
            return new BugTrackingException("Developer not found");
        });

        return entityMapper.map(developer, DeveloperResponseDto.class);
    }

    @Override
    public List<DeveloperResponseDto> getAllDevelopers() {
        logger.info("Fetching all developers");

        List<Developer> developers = developerRepository.findAll();
        logger.debug("Total developers found: {}", developers.size());

        return developers.stream()
                .map(developer -> entityMapper.map(developer, DeveloperResponseDto.class))
                .collect(Collectors.toList());
    }

    @Override
    public List<ProjectResponseDto> getProjectByDevId(Integer developerId) throws BugTrackingException {
        logger.info("Fetching projects for developer ID: {}", developerId);

        Developer developer = developerRepository.findById(developerId).orElseThrow(() -> {
            logger.error("Developer not found with ID: {}", developerId);
            return new BugTrackingException("Developer not found");
        });

        List<ProjectResponseDto> projects = developer.getProjects().stream()
                .map(project -> entityMapper.map(project, ProjectResponseDto.class))
                .collect(Collectors.toList());

        logger.debug("Projects found for developer {}: {}", developerId, projects.size());
        return projects;
    }
}