package com.bugtracking.service;

import java.time.LocalDate;
import java.util.List;

import com.bugtracking.dto.BugRequestDto;
import com.bugtracking.dto.BugResponseDto;

public interface IBugService {

	// Creates a new bug entry
	BugResponseDto createBug(BugRequestDto bugDTO);

	// Updates an existing bug entry
	BugResponseDto updateBug(BugRequestDto bugDTO);

	// Retrieves a bug by its ID
	BugResponseDto findBugById(Integer bugId);

	// Retrieves all bugs
	List<BugResponseDto> findAllBugs();

	// Retrieves all bugs for a specific project
	List<BugResponseDto> findAllBugsByProjectId(Integer projId);

	// Retrieves bugs assigned to a specific developer
	List<BugResponseDto> findBugsAssignedToDeveloper(Integer devId);

	// Retrieves bugs assigned to a developer filtered by status
	List<BugResponseDto> findBugsAssignedToDeveloperByStatus(Integer devId, String status);

	// Retrieves bugs filtered by status
	List<BugResponseDto> findBugsByStatus(String status);

	// Retrieves bugs filtered by severity
	List<BugResponseDto> findBugsBySeverity(String severity);

	// Retrieves bugs by their start date
	List<BugResponseDto> findBugsByDate(LocalDate date);

	// Retrieves bugs assigned to a developer within a date range
	List<BugResponseDto> findBugsByDevIdAndDate(Integer devId, LocalDate startDate, LocalDate endDate);

	// Retrieves bugs created by a specific test engineer
	List<BugResponseDto> findBugsCreatedByTestEngineer(Integer testEngId);

	// Retrieves bugs for a project assigned to a specific developer
	List<BugResponseDto> findBugsByProjectIdAndDevId(Integer projId, Integer devId);

	// Retrieves bugs for a project created by a specific test engineer
	List<BugResponseDto> findBugsByProjectIdAndTestEngId(Integer projId, Integer testEngId);

	// Updates the status of a bug
	BugResponseDto updateBugStatus(BugRequestDto bugDto);
}