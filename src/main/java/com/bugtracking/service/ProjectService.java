package com.bugtracking.service;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.bugtracking.dto.ProjectRequestDto;
import com.bugtracking.dto.ProjectResponseDto;
import com.bugtracking.entity.Project;
import com.bugtracking.exception.BugTrackingException;
import com.bugtracking.repository.IProjectRepository;

@Service
public class ProjectService implements IProjectService {

	private static final Logger logger = LoggerFactory.getLogger(ProjectService.class);

	private final IProjectRepository projectRepo;
	private final ModelMapper modelMapper;

	public ProjectService(IProjectRepository projectRepo, ModelMapper modelMapper) {
		this.projectRepo = projectRepo;
		this.modelMapper = modelMapper;
	}

	// Converts ProjectRequestDto to Project entity
	private Project convertToEntity(ProjectRequestDto dto) {
		logger.debug("Converting ProjectRequestDto to Project entity");
		return modelMapper.map(dto, Project.class); 
	}

	// Converts Project entity to ProjectResponseDto
	private ProjectResponseDto convertToResponseDto(Project project) {
		logger.debug("Converting Project entity to ProjectResponseDto");
		return modelMapper.map(project, ProjectResponseDto.class);
	}

	// Creates a new project
	@Override
	public ResponseEntity<String> createProject(ProjectRequestDto projectDto) {
		logger.info("Creating new project: {}", projectDto.getProjName());
		Project project = convertToEntity(projectDto);
		projectRepo.save(project);
		logger.debug("Project saved: {}", project);
		return ResponseEntity.status(HttpStatus.CREATED).body("Project created successfully");
	}

	// Retrieves a project by its ID
	@Override
	public ProjectResponseDto getProjectById(Integer projectId) throws BugTrackingException {
		logger.info("Fetching project with ID: {}", projectId);
		Project project = projectRepo.findById(projectId).orElseThrow(() -> {
			logger.error("Project not found with ID: {}", projectId);
			return new BugTrackingException("Project not found with ID: " + projectId);
		});
		return convertToResponseDto(project);
	}

	// Retrieves all projects
	@Override
	public List<ProjectResponseDto> getAllProjects() {
		logger.info("Fetching all projects");
		List<Project> projects = projectRepo.findAll();
		logger.debug("Total projects found: {}", projects.size());
		return projects.stream().map(this::convertToResponseDto).collect(Collectors.toList());
	}

	// Updates an existing project by its ID
	@Override
	public ResponseEntity<String> updateProject(Integer projectId, ProjectRequestDto projectDto)
			throws BugTrackingException {
		logger.info("Updating project with ID: {}", projectId);
		Project existing = projectRepo.findById(projectId).orElseThrow(() -> {
			logger.error("Project not found for update: {}", projectId);
			return new BugTrackingException("Project not found with ID: " + projectId);
		});
		Project updated = convertToEntity(projectDto);
		updated.setProjectId(existing.getProjectId());
		projectRepo.save(updated);
		logger.debug("Project updated: {}", updated);
		return ResponseEntity.ok("Project updated successfully");
	}

	// Deletes a project by its ID
	@Override
	public ResponseEntity<String> deleteProject(Integer projectId) throws BugTrackingException {
		logger.info("Deleting project with ID: {}", projectId);
		Project project = projectRepo.findById(projectId).orElseThrow(() -> {
			logger.error("Project not found for deletion: {}", projectId);
			return new BugTrackingException("Project not found with ID: " + projectId);
		});
		projectRepo.delete(project);
		logger.debug("Project deleted: {}", projectId);
		return ResponseEntity.ok("Project deleted successfully");
	}

	// Retrieves projects filtered by status
	@Override
	public List<ProjectResponseDto> getProjectsByStatus(String status) throws BugTrackingException {
		logger.info("Fetching projects with status: {}", status);
		List<Project> projects = projectRepo.findAll().stream().filter(p -> p.getStatus().equalsIgnoreCase(status))
				.collect(Collectors.toList());

		if (projects.isEmpty()) {
			logger.warn("No projects found with status: {}", status);
			throw new BugTrackingException("No projects found with status: " + status);
		}

		logger.debug("Projects found with status '{}': {}", status, projects.size());
		return projects.stream().map(this::convertToResponseDto).collect(Collectors.toList());
	}
}