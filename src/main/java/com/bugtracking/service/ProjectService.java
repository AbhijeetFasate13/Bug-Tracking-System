package com.bugtracking.service;

import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.bugtracking.dto.ProjectRequestDto;
import com.bugtracking.dto.ProjectResponseDto;
import com.bugtracking.entity.Project;
import com.bugtracking.exception.BugTrackingException;
import com.bugtracking.mapper.EntityMapper;
import com.bugtracking.repository.IProjectRepository;

@Service
public class ProjectService implements IProjectService {

    private static final Logger logger = LoggerFactory.getLogger(ProjectService.class);

    private final IProjectRepository projectRepository;
    private final EntityMapper entityMapper;

    public ProjectService(IProjectRepository projectRepository, EntityMapper entityMapper) {
        this.projectRepository = projectRepository;
        this.entityMapper = entityMapper;
    }

    @Override
    public ResponseEntity<String> createProject(ProjectRequestDto projectDto) {
        logger.info("Creating new project: {}", projectDto.getProjName());
        Project project = entityMapper.map(projectDto, Project.class);
        projectRepository.save(project);
        logger.debug("Project saved: {}", project);
        return ResponseEntity.status(HttpStatus.CREATED).body("Project created successfully");
    }

    @Override
    public ProjectResponseDto getProjectById(Integer projectId) throws BugTrackingException {
        logger.info("Fetching project with ID: {}", projectId);
        Project project = projectRepository.findById(projectId).orElseThrow(() -> {
            logger.error("Project not found with ID: {}", projectId);
            return new BugTrackingException("Project not found with ID: " + projectId);
        });
        return entityMapper.map(project, ProjectResponseDto.class);
    }

    @Override
    public List<ProjectResponseDto> getAllProjects() {
        logger.info("Fetching all projects");
        List<Project> projects = projectRepository.findAll();
        logger.debug("Total projects found: {}", projects.size());
        return projects.stream()
                .map(project -> entityMapper.map(project, ProjectResponseDto.class))
                .collect(Collectors.toList());
    }

    @Override
    public ResponseEntity<String> updateProject(Integer projectId, ProjectRequestDto projectDto)
            throws BugTrackingException {
        logger.info("Updating project with ID: {}", projectId);
        Project existing = projectRepository.findById(projectId).orElseThrow(() -> {
            logger.error("Project not found for update: {}", projectId);
            return new BugTrackingException("Project not found with ID: " + projectId);
        });
        Project updated = entityMapper.map(projectDto, Project.class);
        updated.setProjectId(existing.getProjectId());
        projectRepository.save(updated);
        logger.debug("Project updated: {}", updated);
        return ResponseEntity.ok("Project updated successfully");
    }

    @Override
    public ResponseEntity<String> deleteProject(Integer projectId) throws BugTrackingException {
        logger.info("Deleting project with ID: {}", projectId);
        Project project = projectRepository.findById(projectId).orElseThrow(() -> {
            logger.error("Project not found for deletion: {}", projectId);
            return new BugTrackingException("Project not found with ID: " + projectId);
        });
        projectRepository.delete(project);
        logger.debug("Project deleted: {}", projectId);
        return ResponseEntity.ok("Project deleted successfully");
    }

    @Override
    public List<ProjectResponseDto> getProjectsByStatus(String status) throws BugTrackingException {
        logger.info("Fetching projects with status: {}", status);
        List<Project> projects = projectRepository.findAll().stream()
                .filter(p -> p.getStatus().equalsIgnoreCase(status))
                .collect(Collectors.toList());

        if (projects.isEmpty()) {
            logger.warn("No projects found with status: {}", status);
            throw new BugTrackingException("No projects found with status: " + status);
        }

        logger.debug("Projects found with status '{}': {}", status, projects.size());
        return projects.stream()
                .map(project -> entityMapper.map(project, ProjectResponseDto.class))
                .collect(Collectors.toList());
    }
}