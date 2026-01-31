package com.bugtracking.service;

import java.util.List;

import org.springframework.http.ResponseEntity;

import com.bugtracking.dto.ProjectRequestDto;
import com.bugtracking.dto.ProjectResponseDto;
import com.bugtracking.exception.BugTrackingException;

public interface IProjectService {

	// Creates a new project
	ResponseEntity<String> createProject(ProjectRequestDto projectDto);

	// Retrieves a project by its ID
	ProjectResponseDto getProjectById(Integer projectId) throws BugTrackingException;

	// Retrieves all projects
	List<ProjectResponseDto> getAllProjects();

	// Updates an existing project by its ID
	ResponseEntity<String> updateProject(Integer projectId, ProjectRequestDto projectDto) throws BugTrackingException;

	// Deletes a project by its ID
	ResponseEntity<String> deleteProject(Integer projectId) throws BugTrackingException;

	// Retrieves projects filtered by status
	List<ProjectResponseDto> getProjectsByStatus(String status) throws BugTrackingException;
}