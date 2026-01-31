package com.bugtrackingsystem.controller.test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bugtracking.controller.BugController;
import com.bugtracking.dto.BugRequestDto;
import com.bugtracking.dto.BugResponseDto;
import com.bugtracking.exception.BugTrackingException;
import com.bugtracking.service.IBugService;

@ExtendWith(MockitoExtension.class)
class BugControllerTest {

    @Mock
    private IBugService bugService;

    @InjectMocks
    private BugController bugController;
    

    @Test
    void testCreateBug_Failure() throws BugTrackingException {
        BugRequestDto bugDto = new BugRequestDto();
        when(bugService.createBug(bugDto)).thenThrow(new BugTrackingException("Bug creation failed"));

        assertThrows(BugTrackingException.class, () -> bugController.createBug(bugDto));
    }

    @Test
    void testUpdateBug_Failure() throws BugTrackingException {
        BugRequestDto bugDto = new BugRequestDto();
        int bugId = 1;
        bugDto.setBugId(bugId);
        when(bugService.updateBug(bugDto)).thenThrow(new BugTrackingException("Bug update failed"));

        assertThrows(BugTrackingException.class, () -> bugController.updateBug(bugId, bugDto));
    }

    @Test
    void testGetBugById_NotFound() throws BugTrackingException {
        int bugId = 404;
        when(bugService.findBugById(bugId)).thenThrow(new BugTrackingException("Bug not found"));

        assertThrows(BugTrackingException.class, () -> bugController.getBugById(bugId));
    }

    @Test
    void testGetAllBugs_Failure() throws BugTrackingException {
        when(bugService.findAllBugs()).thenThrow(new BugTrackingException("Fetch failed"));

        assertThrows(BugTrackingException.class, () -> bugController.getAllBugs());
    }

    @Test
    void testGetBugsByProject_Failure() throws BugTrackingException {
        int projId = 100;
        when(bugService.findAllBugsByProjectId(projId)).thenThrow(new BugTrackingException("Project not found"));

        assertThrows(BugTrackingException.class, () -> bugController.getBugsByProject(projId));
    }

    @Test
    void testGetBugsByDeveloper_Failure() throws BugTrackingException {
        int devId = 200;
        when(bugService.findBugsAssignedToDeveloper(devId)).thenThrow(new BugTrackingException("Developer not found"));

        assertThrows(BugTrackingException.class, () -> bugController.getBugsByDeveloper(devId));
    }

    @Test
    void testGetBugsByDeveloperAndStatus_Failure() throws BugTrackingException {
        int devId = 300;
        String status = "INVALID";
        when(bugService.findBugsAssignedToDeveloperByStatus(devId, status))
                .thenThrow(new BugTrackingException("Invalid status"));

        assertThrows(BugTrackingException.class, () -> bugController.getBugsByDeveloperAndStatus(devId, status));
    }

    @Test
    void testGetBugsByStatus_Failure() throws BugTrackingException {
        String status = "UNKNOWN";
        when(bugService.findBugsByStatus(status)).thenThrow(new BugTrackingException("Status not found"));

        assertThrows(BugTrackingException.class, () -> bugController.getBugsByStatus(status));
    }

    @Test
    void testGetBugsBySeverity_Failure() throws BugTrackingException {
        String severity = "CRITICAL";
        when(bugService.findBugsBySeverity(severity)).thenThrow(new BugTrackingException("Severity not found"));

        assertThrows(BugTrackingException.class, () -> bugController.getBugsBySeverity(severity));
    }

    @Test
    void testGetBugsByDate_Failure() throws BugTrackingException {
        String date = "2025-09-08";
        when(bugService.findBugsByDate(LocalDate.parse(date))).thenThrow(new BugTrackingException("Date error"));

        assertThrows(BugTrackingException.class, () -> bugController.getBugsByDate(date));
    }

    @Test
    void testGetBugsByDevAndDateRange_Failure() throws BugTrackingException {
        int devId = 500;
        String startDate = "2025-01-01";
        String endDate = "2025-12-31";
        when(bugService.findBugsByDevIdAndDate(devId, LocalDate.parse(startDate), LocalDate.parse(endDate)))
                .thenThrow(new BugTrackingException("Date range error"));

        assertThrows(BugTrackingException.class, () -> bugController.getBugsByDevAndDateRange(devId, startDate, endDate));
    }

    @Test
    void testGetBugsByTestEngineer_Failure() throws BugTrackingException {
        int testEngId = 600;
        when(bugService.findBugsCreatedByTestEngineer(testEngId)).thenThrow(new BugTrackingException("Test engineer not found"));

        assertThrows(BugTrackingException.class, () -> bugController.getBugsByTestEngineer(testEngId));
    }

    @Test
    void testGetBugsByProjectAndDeveloper_Failure() throws BugTrackingException {
        int projId = 700;
        int devId = 701;
        when(bugService.findBugsByProjectIdAndDevId(projId, devId)).thenThrow(new BugTrackingException("No bugs found"));

        assertThrows(BugTrackingException.class, () -> bugController.getBugsByProjectAndDeveloper(projId, devId));
    }

    @Test
    void testGetBugsByProjectAndTestEngineer_Failure() throws BugTrackingException {
        int projId = 800;
        int testEngId = 801;
        when(bugService.findBugsByProjectIdAndTestEngId(projId, testEngId)).thenThrow(new BugTrackingException("No bugs found"));

        assertThrows(BugTrackingException.class, () -> bugController.getBugsByProjectAndTestEngineer(projId, testEngId));
    }
}