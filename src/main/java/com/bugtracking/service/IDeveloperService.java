package com.bugtracking.service;

import java.util.List;

import com.bugtracking.dto.*;

public interface IDeveloperService {

	// Adds a new developer to the system
	DeveloperResponseDto addDeveloper(DeveloperRequestDto developer);

	// Updates an existing developer's details
	DeveloperResponseDto updateDeveloper(DeveloperRequestDto developer);

	// Retrieves a developer by their ID
	DeveloperResponseDto getDeveloperById(Integer devId);

	// Retrieves all developers in the system
	List<DeveloperResponseDto> getAllDevelopers();

	// Retrieves all projects assigned to a specific developer
	List<ProjectResponseDto> getProjectByDevId(Integer devId);

	}