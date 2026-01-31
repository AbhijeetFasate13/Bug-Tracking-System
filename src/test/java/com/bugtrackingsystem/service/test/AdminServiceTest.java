package com.bugtrackingsystem.service.test;



import com.bugtracking.dto.ProjectAssignmentRequestDto;
import com.bugtracking.dto.ProjectAssignmentResponseDto;
import com.bugtracking.entity.Project;
import com.bugtracking.entity.TestEngineer;
import com.bugtracking.entity.User;
import com.bugtracking.exception.BugTrackingException;
import com.bugtracking.repository.IBugRepository;
import com.bugtracking.repository.IProjectRepository;
import com.bugtracking.repository.ITestEngineerRepository;
import com.bugtracking.repository.IUserRepository;
import com.bugtracking.service.AdminService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @InjectMocks
    private AdminService adminService;

    @Mock
    private IUserRepository userRepository;

    @Mock
    private IProjectRepository projectRepository;

    @Mock
    private IBugRepository bugRepository;

    @Mock
    private ITestEngineerRepository testEngineerRepository;

    private User admin, developer, tester;
    private Project project;
    private ProjectAssignmentRequestDto requestDto;
    List<TestEngineer> testers = List.of(new TestEngineer());

    @BeforeEach
    void setup() {
        admin = new User();
        admin.setUserId(1);
        admin.setUserRole("Admin");

        developer = new User();
        developer.setUserId(2);
        developer.setUserRole("Developer");

        tester = new TestEngineer();
        tester.setUserId(3);
        tester.setUserRole("TestEngineer");

        project = new Project();
        project.setProjectId(100);
        project.setStatus("NEW");

        requestDto = new ProjectAssignmentRequestDto();
        requestDto.setAdminId(1);
        requestDto.setProjectId(100);
        requestDto.setDeveloperIds(List.of(2));
        requestDto.setTestEngineerIds(List.of(3));
    }

    @Test
    void testAssignProject_Success() throws BugTrackingException {
        when(userRepository.findById(1)).thenReturn(Optional.of(admin));
        when(projectRepository.findById(100)).thenReturn(Optional.of(project));
        when(userRepository.findAllById(List.of(2))).thenReturn(List.of(developer));
        when(testEngineerRepository.findAllById(List.of(3))).thenReturn(testers);
        when(projectRepository.save(any(Project.class))).thenReturn(project);

        ProjectAssignmentResponseDto response = adminService.assignProject(requestDto);

        assertNotNull(response);
        assertEquals(100, response.getProjectId());
        assertEquals("NEW", response.getStatus());
        assertEquals(1, response.getCreatedByAdminId());
    }

    @Test
    void testAssignProject_AdminNotFound() {
        when(userRepository.findById(1)).thenReturn(Optional.empty());

        BugTrackingException ex = assertThrows(BugTrackingException.class, () ->
                adminService.assignProject(requestDto));

        assertEquals("Admin not found", ex.getMessage());
    }

    @Test
    void testAssignProject_ProjectNotFound() {
        when(userRepository.findById(1)).thenReturn(Optional.of(admin));
        when(projectRepository.findById(100)).thenReturn(Optional.empty());

        BugTrackingException ex = assertThrows(BugTrackingException.class, () ->
                adminService.assignProject(requestDto));

        assertEquals("Project not found", ex.getMessage());
    }

    @Test
    void testAssignProject_NoDeveloperFound() {
        when(userRepository.findById(1)).thenReturn(Optional.of(admin));
        when(projectRepository.findById(100)).thenReturn(Optional.of(project));
        when(userRepository.findAllById(List.of(2))).thenReturn(List.of());

        BugTrackingException ex = assertThrows(BugTrackingException.class, () ->
                adminService.assignProject(requestDto));

        assertEquals("No valid developer found", ex.getMessage());
    }

   
    @Test
    void testAssignProject_NoTesterFound() {
        when(userRepository.findById(1)).thenReturn(Optional.of(admin));
        when(projectRepository.findById(100)).thenReturn(Optional.of(project));
        when(userRepository.findAllById(List.of(2))).thenReturn(List.of(developer));
        when(testEngineerRepository.findAllById(List.of(3))).thenReturn(List.of());

        BugTrackingException ex = assertThrows(BugTrackingException.class, () ->
                adminService.assignProject(requestDto));

        assertEquals("No valid test engineer found", ex.getMessage());
    }
    
    @Test
    void testGetDeveloperById_Success() throws BugTrackingException {
        when(userRepository.findById(2)).thenReturn(Optional.of(developer));

        User result = adminService.getDeveloperById(2);

        assertEquals("Developer", result.getUserRole());
    }

    @Test
    void testGetDeveloperById_WrongRole() {
        admin.setUserRole("Admin");
        when(userRepository.findById(1)).thenReturn(Optional.of(admin));

        BugTrackingException ex = assertThrows(BugTrackingException.class, () ->
                adminService.getDeveloperById(1));

        assertEquals("User is not a Developer", ex.getMessage());
    }

    @Test
    void testDeleteProject_Success() throws BugTrackingException {
        when(projectRepository.findById(100)).thenReturn(Optional.of(project));

        String result = adminService.deleteProject(100);

        assertEquals("Project deleted successfully", result);
        verify(projectRepository).delete(project);
    }

  
    @Test
    void testDeleteProject_NotFound() {
        when(projectRepository.findById(999)).thenReturn(Optional.empty());

        BugTrackingException ex = assertThrows(BugTrackingException.class, () ->
                adminService.deleteProject(999));

        assertEquals("Project not found", ex.getMessage());
    }
    
    @Test
    void testGetAllProjects_Success() {
        Project project1 = new Project();
        project1.setProjectId(1);
        project1.setProjectName("Bug Tracker");

        Project project2 = new Project();
        project2.setProjectId(2);
        project2.setProjectName("Task Manager");

        List<Project> mockProjects = List.of(project1, project2);

        when(projectRepository.findAll()).thenReturn(mockProjects);

        List<Project> result = adminService.getAllProjects();

        assertEquals(2, result.size());
        assertEquals("Bug Tracker", result.get(0).getProjectName());
        assertEquals("Task Manager", result.get(1).getProjectName());
    }
}