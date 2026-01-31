package com.bugtrackingsystem.service.test;


import com.bugtracking.dto.BugRequestDto;
import com.bugtracking.dto.BugResponseDto;
import com.bugtracking.entity.Bug;
import com.bugtracking.entity.Project;
import com.bugtracking.entity.User;
import com.bugtracking.repository.IBugRepository;
import com.bugtracking.repository.IProjectRepository;
import com.bugtracking.repository.IUserRepository;
import com.bugtracking.service.BugService;
import com.bugtracking.util.BugStatus;
import com.bugtracking.util.Severity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.modelmapper.ModelMapper;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BugServiceTest {

    @Mock private IBugRepository bugRepo;
    @Mock private IUserRepository userRepo;
    @Mock private IProjectRepository projectRepo;
    @Mock private ModelMapper modelMapper;

    @InjectMocks private BugService bugService;

    private BugRequestDto requestDto;
    private Bug bug;
    private BugResponseDto responseDto;
    private User createdBy;
    private User assignedTo;
    private Project project;

    @BeforeEach
    void setup() {
        requestDto = new BugRequestDto();
        requestDto.setBugId(1);
        requestDto.setBugTitle("Login Issue");
        requestDto.setBugDescription("Login fails with valid credentials");
        requestDto.setSeverity(Severity.HIGH);
        requestDto.setStatus("NEW");
        requestDto.setProjectId(101);
        requestDto.setCreatedbyId(201);
        requestDto.setAssignedtoId(202);

        createdBy = new User();
        createdBy.setUserId(201);
        assignedTo = new User();
        assignedTo.setUserId(202);
        project = new Project();
        project.setProjectId(101);
        project.setProjectName("BugTracker");

        bug = new Bug();
        bug.setBugId(1);
        bug.setBugTitle("Login Issue");
        bug.setBugDescription("Login fails with valid credentials");
        bug.setSeverity(Severity.HIGH);
        bug.setStatus(BugStatus.NEW);
        bug.setCreatedBy(createdBy);
        bug.setAssignedTo(assignedTo);
        bug.setProject(project);
        bug.setStartDate(LocalDate.now());
        bug.setLastUpdatedDate(LocalDate.now());

        responseDto = new BugResponseDto(1, "Login Issue", "NEW", "HIGH", "BugTracker", 202, 201);
    }

    @Test
    void testCreateBug_Success() {
        when(modelMapper.map(requestDto, Bug.class)).thenReturn(bug);
        when(userRepo.findById(201)).thenReturn(Optional.of(createdBy));
        when(userRepo.findById(202)).thenReturn(Optional.of(assignedTo));
        when(projectRepo.findById(101)).thenReturn(Optional.of(project));
        when(bugRepo.save(any(Bug.class))).thenReturn(bug);

        BugResponseDto result = bugService.createBug(requestDto);

        assertNotNull(result);
        assertEquals("Login Issue", result.getBugTitle());
        verify(bugRepo).save(any(Bug.class));
    }

    @Test
    void testUpdateBug_Success() {
        when(bugRepo.findById(1)).thenReturn(Optional.of(bug));
        when(modelMapper.map(requestDto, Bug.class)).thenReturn(bug);
        when(userRepo.findById(201)).thenReturn(Optional.of(createdBy));
        when(userRepo.findById(202)).thenReturn(Optional.of(assignedTo));
        when(projectRepo.findById(101)).thenReturn(Optional.of(project));
        when(bugRepo.save(any(Bug.class))).thenReturn(bug);

        BugResponseDto result = bugService.updateBug(requestDto);

        assertEquals("Login Issue", result.getBugTitle());
        verify(bugRepo).save(any(Bug.class));
    }

    @Test
    void testFindBugById_Success() {
        when(bugRepo.findById(1)).thenReturn(Optional.of(bug));

        BugResponseDto result = bugService.findBugById(1);

        assertEquals("Login Issue", result.getBugTitle());
        assertEquals("BugTracker", result.getProjectName());
    }

    @Test
    void testFindBugById_NotFound() {
        when(bugRepo.findById(99)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> bugService.findBugById(99));
    }

    @Test
    void testFindAllBugs() {
        when(bugRepo.findAll()).thenReturn(List.of(bug));

        List<BugResponseDto> result = bugService.findAllBugs();

        assertEquals(1, result.size());
        assertEquals("Login Issue", result.get(0).getBugTitle());
    }
}