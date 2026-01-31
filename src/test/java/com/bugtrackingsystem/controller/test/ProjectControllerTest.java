package com.bugtrackingsystem.controller.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import com.bugtracking.controller.ProjectController;
import com.bugtracking.dto.ProjectRequestDto;
import com.bugtracking.dto.ProjectResponseDto;
import com.bugtracking.exception.BugTrackingException;
import com.bugtracking.service.IProjectService;

@ExtendWith(MockitoExtension.class)
class ProjectControllerTest {

    @Mock
    private IProjectService projectService;

    @InjectMocks
    private ProjectController projectController;

    @Test
    void testCreateProject_Success() throws BugTrackingException {
        ProjectRequestDto dto = new ProjectRequestDto();
        dto.setProjName("Bug Tracker");

        ResponseEntity<String> expectedResponse = ResponseEntity.ok("Project created successfully");

        when(projectService.createProject(dto)).thenReturn(expectedResponse);

        ResponseEntity<String> result = projectController.createProject(dto);

        assertEquals("Project created successfully", result.getBody());
    }

    @Test
    void testGetProjectById_Success() throws BugTrackingException {
        int projectId = 101;
        ProjectResponseDto responseDto = new ProjectResponseDto();
        responseDto.setProjectId(projectId);
        responseDto.setProjectName("Bug Tracker");

        when(projectService.getProjectById(projectId)).thenReturn(responseDto);

        ProjectResponseDto result = projectController.getProjectById(projectId);

        assertEquals(101, result.getProjectId());
        assertEquals("Bug Tracker", result.getProjectName());
    }

    @Test
    void testGetAllProjects_Success() throws BugTrackingException {
        ProjectResponseDto project1 = new ProjectResponseDto();
        project1.setProjectId(1);
        project1.setProjectName("Bug Tracker");

        ProjectResponseDto project2 = new ProjectResponseDto();
        project2.setProjectId(2);
        project2.setProjectName("Task Manager");

        List<ProjectResponseDto> expectedList = Arrays.asList(project1, project2);

        when(projectService.getAllProjects()).thenReturn(expectedList);

        List<ProjectResponseDto> result = projectController.getAllProjects();

        assertEquals(2, result.size());
        assertEquals("Bug Tracker", result.get(0).getProjectName());
        assertEquals("Task Manager", result.get(1).getProjectName());
    }

    @Test
    void testCreateProject_Failure() throws BugTrackingException {
        ProjectRequestDto dto = new ProjectRequestDto();
        when(projectService.createProject(dto)).thenThrow(new BugTrackingException("Creation failed"));

        assertThrows(BugTrackingException.class, () -> projectController.createProject(dto));
    }

    @Test
    void testGetProjectById_NotFound() throws BugTrackingException {
        int projectId = 404;
        when(projectService.getProjectById(projectId)).thenThrow(new BugTrackingException("Project not found"));

        assertThrows(BugTrackingException.class, () -> projectController.getProjectById(projectId));
    }

    @Test
    void testGetAllProjects_Failure() throws BugTrackingException {
        when(projectService.getAllProjects()).thenThrow(new BugTrackingException("Fetch failed"));

        assertThrows(BugTrackingException.class, () -> projectController.getAllProjects());
    }

    @Test
    void testUpdateProject_Failure() throws BugTrackingException {
        int projectId = 1;
        ProjectRequestDto dto = new ProjectRequestDto();
        when(projectService.updateProject(projectId, dto)).thenThrow(new BugTrackingException("Update failed"));

        assertThrows(BugTrackingException.class, () -> projectController.updateProject(projectId, dto));
    }

    @Test
    void testDeleteProject_Failure() throws BugTrackingException {
        int projectId = 2;
        when(projectService.deleteProject(projectId)).thenThrow(new BugTrackingException("Delete failed"));

        assertThrows(BugTrackingException.class, () -> projectController.deleteProject(projectId));
    }

    @Test
    void testGetProjectsByStatus_Failure() throws BugTrackingException {
        String status = "INVALID";
        when(projectService.getProjectsByStatus(status)).thenThrow(new BugTrackingException("Status not found"));

        assertThrows(BugTrackingException.class, () -> projectController.getProjectsByStatus(status));
    }
}