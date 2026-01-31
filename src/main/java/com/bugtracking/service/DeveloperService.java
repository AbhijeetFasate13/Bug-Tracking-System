package com.bugtracking.service;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.bugtracking.dto.*;
import com.bugtracking.entity.Developer;
import com.bugtracking.exception.BugTrackingException;
import com.bugtracking.repository.IBugRepository;
import com.bugtracking.repository.IDeveloperRepository;

@Service
public class DeveloperService implements IDeveloperService {

	private static final Logger logger = LoggerFactory.getLogger(DeveloperService.class);

	private final IDeveloperRepository developerRepo;
	private final IBugRepository bugRepo;
	private final ModelMapper mm;
	private final PasswordEncoder passwordEncoder;

	public DeveloperService(IDeveloperRepository developerRepo, IBugRepository bugRepo, ModelMapper mm,
			PasswordEncoder passwordEncoder) {
		this.developerRepo = developerRepo;
		this.bugRepo = bugRepo;
		this.mm = mm;
		this.passwordEncoder = passwordEncoder;
	}

	// Adds a new developer to the system
	@Override
	public DeveloperResponseDto addDeveloper(DeveloperRequestDto req) throws BugTrackingException {
		logger.info("Adding new developer: {}", req.getUserName());

		if (developerRepo.existsByDevName(req.getUserName())) {
			logger.warn("Username already exists: {}", req.getUserName());
			throw new BugTrackingException("Username already exists");
		}

		if (developerRepo.existsByUserEmail(req.getUserEmail())) {
			logger.warn("Email already exists: {}", req.getUserEmail());
			throw new BugTrackingException("Email already exists");
		}

		Developer dev = mm.map(req, Developer.class);
		dev.setUserPassword(passwordEncoder.encode(req.getUserPassword()));
		dev.setUserRole("DEVELOPER");

		Developer saved = developerRepo.save(dev);
		logger.debug("Developer saved successfully: {}", saved.getUserId());

		return mm.map(saved, DeveloperResponseDto.class);
	}

	// Updates an existing developer's details
    @Override
	public DeveloperResponseDto updateDeveloper(DeveloperRequestDto req) throws BugTrackingException {
		logger.info("Updating developer with ID: {}", req.getUserId());

		Developer existing = developerRepo.findById(req.getUserId()).orElseThrow(() -> {
			logger.error("Developer not found with ID: {}", req.getUserId());
			return new BugTrackingException("Developer not found");
		});

		if (!existing.getUserName().equals(req.getUserName()) && developerRepo.existsByDevName(req.getUserName())) {
			logger.warn("Username already exists: {}", req.getUserName());
			throw new BugTrackingException("Username already exists");
		}

		if (!existing.getUserEmail().equals(req.getUserEmail())
				&& developerRepo.existsByUserEmail(req.getUserEmail())) {
			logger.warn("Email already exists: {}", req.getUserEmail());
			throw new BugTrackingException("Email already exists");
		}

		mm.map(req, existing);
		existing.setUserPassword(passwordEncoder.encode(existing.getUserPassword()));
		existing.setUserRole(existing.getUserRole());

		Developer saved = developerRepo.save(existing);

		logger.debug("Developer updated successfully: {}", saved.getUserId());

		return mm.map(saved, DeveloperResponseDto.class);
	}

	// Retrieves a developer by their ID
	@Override
	public DeveloperResponseDto getDeveloperById(Integer devId) throws BugTrackingException {
		logger.info("Fetching developer by ID: {}", devId);

		Developer dev = developerRepo.findById(devId).orElseThrow(() -> {
			logger.error("Developer not found with ID: {}", devId);
			return new BugTrackingException("Developer not found");
		});

		return mm.map(dev, DeveloperResponseDto.class);
	}

	// Retrieves all developers in the system
	@Override
	public List<DeveloperResponseDto> getAllDevelopers() {
		logger.info("Fetching all developers");

		List<Developer> developers = developerRepo.findAll();
		logger.debug("Total developers found: {}", developers.size());

		return developers.stream().map(dev -> mm.map(dev, DeveloperResponseDto.class)).collect(Collectors.toList());
	}

	// Retrieves all projects assigned to a specific developer
	@Override
	public List<ProjectResponseDto> getProjectByDevId(Integer devId) throws BugTrackingException {
		logger.info("Fetching projects for developer ID: {}", devId);

		Developer dev = developerRepo.findById(devId).orElseThrow(() -> {
			logger.error("Developer not found with ID: {}", devId);
			return new BugTrackingException("Developer not found");
		});

		List<ProjectResponseDto> projects = dev.getProjects().stream()
				.map(project -> mm.map(project, ProjectResponseDto.class)).collect(Collectors.toList());

		logger.debug("Projects found for developer {}: {}", devId, projects.size());
		return projects;
	}


}