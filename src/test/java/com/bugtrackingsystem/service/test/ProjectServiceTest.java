package com.bugtrackingsystem.service.test;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;

import com.bugtracking.dto.ProjectRequestDto;
import com.bugtracking.dto.ProjectResponseDto;
import com.bugtracking.entity.Project;
import com.bugtracking.exception.BugTrackingException;

import com.bugtracking.repository.IProjectRepository;
import com.bugtracking.service.ProjectService;

@ExtendWith(MockitoExtension.class)
public class ProjectServiceTest {

    @Mock
    private IProjectRepository projectRepo;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private ProjectService projectService;

    private Project project;
    private ProjectRequestDto requestDto;
    private ProjectResponseDto responseDto;

    @BeforeEach
    void setup() {
        project = new Project();
        project.setProjectId(1);
        project.setProjectName("BugTracker");
        project.setProjectDescription("Track bugs efficiently");
        project.setStatus("Active");

        requestDto = new ProjectRequestDto(1, "BugTracker", "Track bugs efficiently", "Active");

        responseDto = new ProjectResponseDto();
        responseDto.setProjectId(1);
        responseDto.setProjectName("BugTracker");
        responseDto.setProjectDescription("Track bugs efficiently");
        responseDto.setProjectStatus("Active");
    }

    @Test
    void testCreateProject() {
        when(modelMapper.map(requestDto, Project.class)).thenReturn(project);
        when(projectRepo.save(project)).thenReturn(project);

        ResponseEntity<String> result = projectService.createProject(requestDto);

        assertEquals(201, result.getStatusCodeValue());
        assertEquals("Project created successfully", result.getBody());
        verify(projectRepo).save(project);
    }

    @Test
    void testGetProjectById_Success() throws BugTrackingException {
        when(projectRepo.findById(1)).thenReturn(Optional.of(project));
        when(modelMapper.map(project, ProjectResponseDto.class)).thenReturn(responseDto);

        ProjectResponseDto result = projectService.getProjectById(1);

        assertEquals("BugTracker", result.getProjectName());
    }

    @Test
    void testGetProjectById_NotFound() {
        when(projectRepo.findById(1)).thenReturn(Optional.empty());

        assertThrows(BugTrackingException.class, () -> projectService.getProjectById(1));
    }

    @Test
    void testGetAllProjects() {
        List<Project> projects = List.of(project);
        when(projectRepo.findAll()).thenReturn(projects);
        when(modelMapper.map(project, ProjectResponseDto.class)).thenReturn(responseDto);

        List<ProjectResponseDto> result = projectService.getAllProjects();

        assertEquals(1, result.size());
        assertEquals("BugTracker", result.get(0).getProjectName());
    }

    @Test
    void testUpdateProject_Success() throws BugTrackingException {
        when(projectRepo.findById(1)).thenReturn(Optional.of(project));
        when(modelMapper.map(requestDto, Project.class)).thenReturn(project);
        when(projectRepo.save(project)).thenReturn(project);

        ResponseEntity<String> result = projectService.updateProject(1, requestDto);

        assertEquals("Project updated successfully", result.getBody());
        verify(projectRepo).save(project);
    }

    @Test
    void testUpdateProject_NotFound() {
        when(projectRepo.findById(1)).thenReturn(Optional.empty());

        assertThrows(BugTrackingException.class, () -> projectService.updateProject(1, requestDto));
    }

    @Test
    void testDeleteProject_Success() throws BugTrackingException {
        when(projectRepo.findById(1)).thenReturn(Optional.of(project));

        ResponseEntity<String> result = projectService.deleteProject(1);

        assertEquals("Project deleted successfully", result.getBody());
        verify(projectRepo).delete(project);
    }

    @Test
    void testDeleteProject_NotFound() {
        when(projectRepo.findById(1)).thenReturn(Optional.empty());

        assertThrows(BugTrackingException.class, () -> projectService.deleteProject(1));
    }

    @Test
    void testGetProjectsByStatus_Success() throws BugTrackingException {
        List<Project> projects = List.of(project);
        when(projectRepo.findAll()).thenReturn(projects);
        when(modelMapper.map(project, ProjectResponseDto.class)).thenReturn(responseDto);

        List<ProjectResponseDto> result = projectService.getProjectsByStatus("Active");

        assertEquals(1, result.size());
        assertEquals("BugTracker", result.get(0).getProjectName());
    }

    @Test
    void testGetProjectsByStatus_NotFound() {
        when(projectRepo.findAll()).thenReturn(Collections.emptyList());

        assertThrows(BugTrackingException.class, () -> projectService.getProjectsByStatus("Inactive"));
    }
}