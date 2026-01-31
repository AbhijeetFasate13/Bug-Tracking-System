package com.bugtracking.service;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.bugtracking.dto.ProjectResponseDto;
import com.bugtracking.dto.TestEngineerRequestDto;
import com.bugtracking.dto.TestEngineerResponseDto;
import com.bugtracking.entity.TestEngineer;
import com.bugtracking.exception.BugTrackingException;
import com.bugtracking.repository.ITestEngineerRepository;

@Service
public class TestEngineerService implements ITestEngineerService {

	private static final Logger logger = LoggerFactory.getLogger(TestEngineerService.class);

	private final ITestEngineerRepository testEngineerRepo;
	private final ModelMapper modelMapper;
	private final PasswordEncoder passwordEncoder;

	public TestEngineerService(ITestEngineerRepository testEngineerRepo, ModelMapper modelMapper,
			PasswordEncoder passwordEncoder) {
		this.testEngineerRepo = testEngineerRepo;
		this.modelMapper = modelMapper;
		this.passwordEncoder = passwordEncoder;
	}

	// Converts TestEngineerRequestDto to TestEngineer entity
	private TestEngineer convertToEntity(TestEngineerRequestDto dto) {
		logger.debug("Mapping TestEngineerRequestDto to TestEngineer entity");
		return modelMapper.map(dto, TestEngineer.class);
	}

	// Converts TestEngineer entity to TestEngineerResponseDto
	private TestEngineerResponseDto convertToResponseDto(TestEngineer entity) {
		logger.debug("Mapping TestEngineer entity to TestEngineerResponseDto");
		return modelMapper.map(entity, TestEngineerResponseDto.class);
	}

	// Adds a new test engineer to the system
	@Override
	public TestEngineerResponseDto addTestEngineer(TestEngineerRequestDto req) throws BugTrackingException {
		logger.info("Adding new Test Engineer: {}", req.getUserName());

		if (testEngineerRepo.existsByTesterName(req.getUserName())) {
			logger.warn("Username already exists: {}", req.getUserName());
			throw new BugTrackingException("Username already exists");
		}

		if (testEngineerRepo.existsByUserEmail(req.getUserEmail())) {
			logger.warn("Email already exists: {}", req.getUserEmail());
			throw new BugTrackingException("Email already exists");
		}

		TestEngineer tester = convertToEntity(req);
		tester.setUserPassword(passwordEncoder.encode(req.getUserPassword()));
		tester.setUserRole("TEST_ENGINEER");

		TestEngineer saved = testEngineerRepo.save(tester);
		logger.debug("Test Engineer saved successfully: {}", saved.getUserId());

		return convertToResponseDto(saved);
	}

	// Updates an existing test engineer's details
	@Override
	public TestEngineerResponseDto updateTestEngineer(TestEngineerRequestDto testEngineerDTO)
			throws BugTrackingException {
		logger.info("Updating Test Engineer with ID: {}", testEngineerDTO.getUserId());

		TestEngineer existing = testEngineerRepo.findById(testEngineerDTO.getUserId()).orElseThrow(() -> {
			logger.error("Test Engineer not found with ID: {}", testEngineerDTO.getUserId());
			return new BugTrackingException("Test Engineer not found");
		});

		TestEngineer updated = convertToEntity(testEngineerDTO);
		updated.setUserId(existing.getUserId());

		TestEngineer saved = testEngineerRepo.save(updated);
		logger.debug("Test Engineer updated successfully: {}", saved.getUserId());

		return convertToResponseDto(saved);
	}

	// Retrieves a test engineer by their user ID
	@Override
	public TestEngineerResponseDto getTestEngineerById(Integer userId) throws BugTrackingException {
		logger.info("Fetching Test Engineer by ID: {}", userId);

		return testEngineerRepo.findById(userId).map(this::convertToResponseDto).orElseThrow(() -> {
			logger.error("Test Engineer not found with ID: {}", userId);
			return new BugTrackingException("Test Engineer not found");
		});
	}

	// Retrieves all test engineers in the system
	@Override
	public List<TestEngineerResponseDto> getAllTestEngineers() {
		logger.info("Fetching all Test Engineers");

		List<TestEngineer> testers = testEngineerRepo.findAll();
		logger.debug("Total Test Engineers found: {}", testers.size());

		return testers.stream().map(this::convertToResponseDto).collect(Collectors.toList());
	}

	// Retrieves all projects assigned to a specific test engineer
	@Override
	public List<ProjectResponseDto> getProjectsByTesterId(Integer userId) throws BugTrackingException {
		logger.info("Fetching projects for Test Engineer ID: {}", userId);

		TestEngineer tester = testEngineerRepo.findById(userId).orElseThrow(() -> {
			logger.error("Test Engineer not found with ID: {}", userId);
			return new BugTrackingException("Test Engineer not found");
		});

		List<ProjectResponseDto> projects = tester.getProjects().stream()
				.map(project -> modelMapper.map(project, ProjectResponseDto.class)).collect(Collectors.toList());

		logger.debug("Projects found for tester {}: {}", userId, projects.size());
		return projects;
	}
	@Override
	public List<TestEngineerResponseDto> findBySpecialization(String specialization) {
	    logger.info("Fetching Test Engineers with specialization: {}", specialization);
	    List<TestEngineer> engineers = testEngineerRepo.findBySpecialization(specialization);
	    return engineers.stream()
	                    .map(this::convertToResponseDto)
	                    .collect(Collectors.toList());
	}

}