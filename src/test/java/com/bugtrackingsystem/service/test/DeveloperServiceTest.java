package com.bugtrackingsystem.service.test;


import com.bugtracking.service.DeveloperService;
import com.bugtracking.dto.*;
import com.bugtracking.entity.Developer;
import com.bugtracking.entity.Project;
import com.bugtracking.exception.BugTrackingException;
import com.bugtracking.repository.IBugRepository;
import com.bugtracking.repository.IDeveloperRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.modelmapper.ModelMapper;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.bugtracking.mapper.EntityMapper;
import com.bugtracking.util.PasswordManager;
import com.bugtracking.validation.UserValidator;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeveloperServiceTest {

    @InjectMocks
    private DeveloperService developerService;

    @Mock
    private IDeveloperRepository developerRepo;

    @Mock
    private IBugRepository bugRepo;

    @Mock
    private ModelMapper mm;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private EntityMapper entityMapper;

    @Mock
    private PasswordManager passwordManager;

    @Mock
    private UserValidator userValidator;

    private DeveloperRequestDto requestDto;
    private DeveloperResponseDto responseDto;
    private Developer developer;

    @BeforeEach
    void setup() {
        requestDto = new DeveloperRequestDto();
        requestDto.setUserId(1);
        requestDto.setUserName("devuser");
        requestDto.setUserEmail("dev@example.com");
        requestDto.setUserPassword("password");

        developer = new Developer();
        developer.setUserId(1);
        developer.setUserName("devuser");
        developer.setUserEmail("dev@example.com");
        developer.setUserPassword("encodedPassword");
        developer.setUserRole("DEVELOPER");

        responseDto = new DeveloperResponseDto();
        responseDto.setUserId(1);
        responseDto.setUserName("devuser");
    }

    @Test
    void testAddDeveloper_Success() throws BugTrackingException {
        when(entityMapper.map(requestDto, Developer.class)).thenReturn(developer);
        when(passwordManager.encode("password")).thenReturn("encodedPassword");
        when(developerRepo.save(developer)).thenReturn(developer);
        when(entityMapper.map(developer, DeveloperResponseDto.class)).thenReturn(responseDto);

        DeveloperResponseDto result = developerService.addDeveloper(requestDto);

        assertEquals("devuser", result.getUserName());
        verify(developerRepo).save(developer);
    }

    @Test
    void testAddDeveloper_UsernameExists() throws Exception {
        doThrow(new BugTrackingException("Username already exists"))
            .when(userValidator).validateDeveloperUsernameUnique("devuser");

        BugTrackingException ex = assertThrows(BugTrackingException.class, () ->
                developerService.addDeveloper(requestDto));

        assertEquals("Username already exists", ex.getMessage());
    }

    @Test
    void testAddDeveloper_EmailExists() throws Exception {
        doThrow(new BugTrackingException("Email already exists"))
            .when(userValidator).validateDeveloperEmailUnique("dev@example.com");

        BugTrackingException ex = assertThrows(BugTrackingException.class, () ->
                developerService.addDeveloper(requestDto));

        assertEquals("Email already exists", ex.getMessage());
    }

    @Test
    void testUpdateDeveloper_NotFound() {
        when(developerRepo.findById(1)).thenReturn(Optional.empty());

        BugTrackingException ex = assertThrows(BugTrackingException.class, () ->
                developerService.updateDeveloper(requestDto));

        assertEquals("Developer not found", ex.getMessage());
    }

    @Test
    void testGetDeveloperById_Success() throws BugTrackingException {
        when(developerRepo.findById(1)).thenReturn(Optional.of(developer));
        when(entityMapper.map(developer, DeveloperResponseDto.class)).thenReturn(responseDto);

        DeveloperResponseDto result = developerService.getDeveloperById(1);

        assertEquals("devuser", result.getUserName());
    }

    @Test
    void testGetDeveloperById_NotFound() {
        when(developerRepo.findById(1)).thenReturn(Optional.empty());

        BugTrackingException ex = assertThrows(BugTrackingException.class, () ->
                developerService.getDeveloperById(1));

        assertEquals("Developer not found", ex.getMessage());
    }

    @Test
    void testGetAllDevelopers() {
        when(developerRepo.findAll()).thenReturn(List.of(developer));
        when(entityMapper.map(developer, DeveloperResponseDto.class)).thenReturn(responseDto);

        List<DeveloperResponseDto> result = developerService.getAllDevelopers();

        assertEquals(1, result.size());
        assertEquals("devuser", result.get(0).getUserName());
    }

    @Test
    void testGetProjectByDevId_Success() throws BugTrackingException {
        Project project = new Project();
        project.setProjectName("BugTracker");
        developer.setProjects(List.of(project));

        ProjectResponseDto projectDto = new ProjectResponseDto();
        projectDto.setProjectName("BugTracker");

        when(developerRepo.findById(1)).thenReturn(Optional.of(developer));
        when(entityMapper.map(project, ProjectResponseDto.class)).thenReturn(projectDto);

        List<ProjectResponseDto> result = developerService.getProjectByDevId(1);

        assertEquals(1, result.size());
        assertEquals("BugTracker", result.get(0).getProjectName());
    }

    @Test
    void testGetProjectByDevId_NotFound() {
        when(developerRepo.findById(1)).thenReturn(Optional.empty());

        BugTrackingException ex = assertThrows(BugTrackingException.class, () ->
                developerService.getProjectByDevId(1));

        assertEquals("Developer not found", ex.getMessage());
    }

    
}