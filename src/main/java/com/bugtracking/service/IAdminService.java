package com.bugtracking.service;

import com.bugtracking.dto.ProjectAssignmentRequestDto;
import com.bugtracking.dto.ProjectAssignmentResponseDto;
import com.bugtracking.entity.Bug;
import com.bugtracking.entity.Project;
import com.bugtracking.entity.User;

import java.util.List;

public interface IAdminService {

	// Retrieves all projects
	List<Project> getAllProjects();

	// Retrieves all bugs (currently commented out)
	// List<Bug> viewAllBugs();

	// Retrieves a project by its ID
	Project getProjectById(Integer projectId);

	// Retrieves a developer by user ID
	User getDeveloperById(Integer userId);

	// Retrieves a tester by user ID
	User getTesterById(Integer userId);

	// Updates the name of a developer
	String updateDeveloper(Integer userId, String newName);

	// Updates the name of a tester
	String updateTester(Integer userId, String newName);

	// Deletes a project by its ID
	String deleteProject(Integer projectId);

	// Assigns developers and testers to a project
	ProjectAssignmentResponseDto assignProject(ProjectAssignmentRequestDto dto);
	
	
	String deleteTester(Integer testerId);
	 
	String deleteDeveloper(Integer developerId);
 

}