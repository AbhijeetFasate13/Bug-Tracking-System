package com.bugtrackingsystem.service.test;



import com.bugtracking.dto.ProjectResponseDto;
import com.bugtracking.dto.TestEngineerRequestDto;
import com.bugtracking.dto.TestEngineerResponseDto;
import com.bugtracking.entity.Project;
import com.bugtracking.entity.TestEngineer;
import com.bugtracking.exception.BugTrackingException;
import com.bugtracking.repository.ITestEngineerRepository;
import com.bugtracking.service.TestEngineerService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.modelmapper.ModelMapper;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TestEngineerServiceTest {

    @InjectMocks
    private TestEngineerService testEngineerService;

    @Mock
    private ITestEngineerRepository testEngineerRepo;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    private TestEngineerRequestDto requestDto;
    private TestEngineerResponseDto responseDto;
    private TestEngineer testEngineer;

    @BeforeEach
    void setup() {
        requestDto = new TestEngineerRequestDto();
        requestDto.setUserId(1);
        requestDto.setUserName("kiru");
        requestDto.setUserEmail("kiru@example.com");
        requestDto.setUserPassword("pass123");
        requestDto.setSpecialization("UI Testing");

        testEngineer = new TestEngineer();
        testEngineer.setUserId(1);
        testEngineer.setTesterName("kiru");
        testEngineer.setUserEmail("kiru@example.com");
        testEngineer.setUserPassword("encodedPass");
        testEngineer.setUserRole("TEST_ENGINEER");

        responseDto = new TestEngineerResponseDto();
        responseDto.setUserId(1);
        responseDto.setTesterName("kiru");
        responseDto.setSpecialization("UI Testing");
    }

    @Test
    void testAddTestEngineer_Success() throws BugTrackingException {
        when(testEngineerRepo.existsByTesterName("kiru")).thenReturn(false);
        when(testEngineerRepo.existsByUserEmail("kiru@example.com")).thenReturn(false);
        when(modelMapper.map(requestDto, TestEngineer.class)).thenReturn(testEngineer);
        when(passwordEncoder.encode("pass123")).thenReturn("encodedPass");
        when(testEngineerRepo.save(testEngineer)).thenReturn(testEngineer);
        when(modelMapper.map(testEngineer, TestEngineerResponseDto.class)).thenReturn(responseDto);

        TestEngineerResponseDto result = testEngineerService.addTestEngineer(requestDto);

        assertEquals("kiru", result.getTesterName());
        verify(testEngineerRepo).save(testEngineer);
    }

    @Test
    void testAddTestEngineer_UsernameExists() {
        when(testEngineerRepo.existsByTesterName("kiru")).thenReturn(true);

        BugTrackingException ex = assertThrows(BugTrackingException.class, () ->
                testEngineerService.addTestEngineer(requestDto));

        assertEquals("Username already exists", ex.getMessage());
    }

    @Test
    void testAddTestEngineer_EmailExists() {
        when(testEngineerRepo.existsByTesterName("kiru")).thenReturn(false);
        when(testEngineerRepo.existsByUserEmail("kiru@example.com")).thenReturn(true);

        BugTrackingException ex = assertThrows(BugTrackingException.class, () ->
                testEngineerService.addTestEngineer(requestDto));

        assertEquals("Email already exists", ex.getMessage());
    }

    @Test
    void testUpdateTestEngineer_Success() throws BugTrackingException {
        when(testEngineerRepo.findById(1)).thenReturn(Optional.of(testEngineer));
        when(modelMapper.map(requestDto, TestEngineer.class)).thenReturn(testEngineer);
        when(testEngineerRepo.save(testEngineer)).thenReturn(testEngineer);
        when(modelMapper.map(testEngineer, TestEngineerResponseDto.class)).thenReturn(responseDto);

        TestEngineerResponseDto result = testEngineerService.updateTestEngineer(requestDto);

        assertEquals("kiru", result.getTesterName());
    }

    @Test
    void testUpdateTestEngineer_NotFound() {
        when(testEngineerRepo.findById(1)).thenReturn(Optional.empty());

        BugTrackingException ex = assertThrows(BugTrackingException.class, () ->
                testEngineerService.updateTestEngineer(requestDto));

        assertEquals("Test Engineer not found", ex.getMessage());
    }

    @Test
    void testGetTestEngineerById_Success() throws BugTrackingException {
        when(testEngineerRepo.findById(1)).thenReturn(Optional.of(testEngineer));
        when(modelMapper.map(testEngineer, TestEngineerResponseDto.class)).thenReturn(responseDto);

        TestEngineerResponseDto result = testEngineerService.getTestEngineerById(1);

        assertEquals("UI Testing", result.getSpecialization());
    }

    @Test
    void testGetTestEngineerById_NotFound() {
        when(testEngineerRepo.findById(1)).thenReturn(Optional.empty());

        BugTrackingException ex = assertThrows(BugTrackingException.class, () ->
                testEngineerService.getTestEngineerById(1));

        assertEquals("Test Engineer not found", ex.getMessage());
    }

    @Test
    void testGetAllTestEngineers() {
        when(testEngineerRepo.findAll()).thenReturn(List.of(testEngineer));
        when(modelMapper.map(testEngineer, TestEngineerResponseDto.class)).thenReturn(responseDto);

        List<TestEngineerResponseDto> result = testEngineerService.getAllTestEngineers();

        assertEquals(1, result.size());
        assertEquals("kiru", result.get(0).getTesterName());
    }

    @Test
    void testGetProjectsByTesterId_Success() throws BugTrackingException {
        Project project = new Project();
        project.setProjectName("BugTracker");
        testEngineer.setProjects(List.of(project));

        ProjectResponseDto projectDto = new ProjectResponseDto();
        projectDto.setProjectName("BugTracker");

        when(testEngineerRepo.findById(1)).thenReturn(Optional.of(testEngineer));
        when(modelMapper.map(project, ProjectResponseDto.class)).thenReturn(projectDto);

        List<ProjectResponseDto> result = testEngineerService.getProjectsByTesterId(1);

        assertEquals(1, result.size());
        assertEquals("BugTracker", result.get(0).getProjectName());
    }

    @Test
    void testGetProjectsByTesterId_NotFound() {
        when(testEngineerRepo.findById(1)).thenReturn(Optional.empty());

        BugTrackingException ex = assertThrows(BugTrackingException.class, () ->
                testEngineerService.getProjectsByTesterId(1));

        assertEquals("Test Engineer not found", ex.getMessage());
    }
}