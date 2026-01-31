package com.bugtracking.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.bugtracking.dto.ProjectRequestDto;
import com.bugtracking.dto.ProjectResponseDto;
import com.bugtracking.exception.BugTrackingException;
import com.bugtracking.service.IProjectService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@CrossOrigin(origins = "http://localhost:5174")

@RequestMapping("/api/project")
@Tag(name = "Project Controller", description = "APIs for managing Project entities")
public class ProjectController {

	private static final Logger logger = LoggerFactory.getLogger(ProjectController.class);

	private final IProjectService projectService;

	public ProjectController(IProjectService projectService) throws BugTrackingException {
		this.projectService = projectService;
	}

	// Creates a new project
	@PostMapping("/add")
	@Operation(summary = "Create Project", description = "Add a new project")
	public ResponseEntity<String> createProject(@Valid @RequestBody ProjectRequestDto projectDto)
			throws BugTrackingException {
		logger.info("Create Project API called");
		return projectService.createProject(projectDto);
	}

	// Retrieves project details by ID
	@GetMapping("/{id}")
	@Operation(summary = "Get Project by ID", description = "Fetch project details by ID")
	public ProjectResponseDto getProjectById(@PathVariable Integer id) throws BugTrackingException {
		logger.info("Get Project by ID API called");
		return projectService.getProjectById(id);
	}

	// Retrieves all projects
	@GetMapping
	@Operation(summary = "Get All Projects", description = "Fetch all projects")
	public List<ProjectResponseDto> getAllProjects() throws BugTrackingException {
		logger.info("Get All Projects API called");
		return projectService.getAllProjects();
	}

	// Updates project details by ID
	@PutMapping("/update/{id}")
	@Operation(summary = "Update Project", description = "Update project details by ID")
	public ResponseEntity<String> updateProject(@PathVariable Integer id,
			@Valid @RequestBody ProjectRequestDto projectDto) throws BugTrackingException {
		logger.info("Update Project API called");
		return projectService.updateProject(id, projectDto);
	}

	// Deletes a project by ID
	@DeleteMapping("/delete/{id}")
	@Operation(summary = "Delete Project", description = "Delete project by ID")
	public ResponseEntity<String> deleteProject(@PathVariable Integer id) throws BugTrackingException {
		logger.info("Delete Project API called");
		return projectService.deleteProject(id);
	}

	// Retrieves projects filtered by status
	@GetMapping("/status/{status}")
	@Operation(summary = "Get Projects by Status", description = "Fetch projects by status")
	public List<ProjectResponseDto> getProjectsByStatus(@PathVariable String status) throws BugTrackingException {
		logger.info("Get Projects by Status API called");
		return projectService.getProjectsByStatus(status);
	}
}