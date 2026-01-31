package com.bugtracking.service;

import java.util.List;

import com.bugtracking.dto.ProjectResponseDto;
import com.bugtracking.dto.TestEngineerRequestDto;
import com.bugtracking.dto.TestEngineerResponseDto;

public interface ITestEngineerService {

	// Adds a new test engineer to the system
	TestEngineerResponseDto addTestEngineer(TestEngineerRequestDto testEngineerDTO);

	// Updates an existing test engineer's details
	TestEngineerResponseDto updateTestEngineer(TestEngineerRequestDto testEngineerDTO);

	// Retrieves a test engineer by their user ID
	TestEngineerResponseDto getTestEngineerById(Integer userId);

	// Retrieves all test engineers in the system
	List<TestEngineerResponseDto> getAllTestEngineers();

	// Retrieves all projects assigned to a specific test engineer
	List<ProjectResponseDto> getProjectsByTesterId(Integer userId);
	
	List<TestEngineerResponseDto> findBySpecialization(String specialization);
	

}