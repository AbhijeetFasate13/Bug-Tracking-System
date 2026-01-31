package com.bugtrackingsystem.controller.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import com.bugtracking.controller.AdminController;
import com.bugtracking.dto.ProjectAssignmentRequestDto;
import com.bugtracking.dto.ProjectAssignmentResponseDto;
import com.bugtracking.entity.Project;
import com.bugtracking.entity.User;
import com.bugtracking.exception.BugTrackingException;
import com.bugtracking.service.IAdminService;

@ExtendWith(MockitoExtension.class)
class AdminControllerTest {

    @Mock
    private IAdminService adminService;

    @InjectMocks
    private AdminController adminController;

    @Test
    void testAssignProject_Success() throws BugTrackingException {
        ProjectAssignmentRequestDto req = new ProjectAssignmentRequestDto();
        ProjectAssignmentResponseDto res = new ProjectAssignmentResponseDto();
        when(adminService.assignProject(req)).thenReturn(res);

        ResponseEntity<ProjectAssignmentResponseDto> result = adminController.assignProject(req);

        assertEquals(res, result.getBody());
        verify(adminService).assignProject(req);
    }

    @Test
    void testAssignProject_Failure() throws BugTrackingException {
        ProjectAssignmentRequestDto req = new ProjectAssignmentRequestDto();
        when(adminService.assignProject(req)).thenThrow(new BugTrackingException("Assignment failed"));

        assertThrows(BugTrackingException.class, () -> adminController.assignProject(req));
    }

    @Test
    void testGetAllProjects_Success() {
        List<Project> projects = Collections.singletonList(new Project());
        when(adminService.getAllProjects()).thenReturn(projects);

        ResponseEntity<List<Project>> result = adminController.getAllProjects();

        assertEquals(1, result.getBody().size());
        verify(adminService).getAllProjects();
    }

    @Test
    void testGetProjectById_NotFound() throws BugTrackingException {
        int projectId = 999;
        when(adminService.getProjectById(projectId)).thenThrow(new BugTrackingException("Project not found"));

        assertThrows(BugTrackingException.class, () -> adminController.getProjectById(projectId));
    }

    @Test
    void testGetDeveloperById_NotFound() throws BugTrackingException {
        int userId = 404;
        when(adminService.getDeveloperById(userId)).thenThrow(new BugTrackingException("Developer not found"));

        assertThrows(BugTrackingException.class, () -> adminController.getDeveloperById(userId));
    }

    @Test
    void testUpdateDeveloper_Failure() throws BugTrackingException {
        int userId = 1;
        String newName = "New Dev Name";
        when(adminService.updateDeveloper(userId, newName)).thenThrow(new BugTrackingException("Update failed"));

        assertThrows(BugTrackingException.class, () -> adminController.updateDeveloper(userId, newName));
    }

    @Test
    void testDeleteProject_Failure() throws BugTrackingException {
        int projectId = 123;
        when(adminService.deleteProject(projectId)).thenThrow(new BugTrackingException("Delete failed"));

        assertThrows(BugTrackingException.class, () -> adminController.deleteProject(projectId));
    }
}