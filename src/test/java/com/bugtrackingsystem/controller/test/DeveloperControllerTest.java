package com.bugtrackingsystem.controller.test;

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

import com.bugtracking.controller.DeveloperController;
import com.bugtracking.dto.BugRequestDto;
import com.bugtracking.dto.BugResponseDto;
import com.bugtracking.dto.DeveloperRequestDto;
import com.bugtracking.dto.DeveloperResponseDto;
import com.bugtracking.dto.ProjectResponseDto;
import com.bugtracking.exception.BugTrackingException;
import com.bugtracking.service.IBugService;
import com.bugtracking.service.IDeveloperService;

@ExtendWith(MockitoExtension.class)
class DeveloperControllerTest {

    @Mock
    private IDeveloperService developerService;

    @Mock
    private IBugService bugService;

    @InjectMocks
    private DeveloperController developerController;

    @Test
    void testAddDeveloper_Failure() throws BugTrackingException {
        DeveloperRequestDto req = new DeveloperRequestDto();
        when(developerService.addDeveloper(req)).thenThrow(new BugTrackingException("Add failed"));

        assertThrows(BugTrackingException.class, () -> developerController.addDeveloper(req));
    }

    @Test
    void testUpdateDeveloper_Failure() throws BugTrackingException {
        DeveloperRequestDto req = new DeveloperRequestDto();
        int devId = 1;
        req.setUserId(devId);
        when(developerService.updateDeveloper(req)).thenThrow(new BugTrackingException("Update failed"));

        assertThrows(BugTrackingException.class, () -> developerController.updateDeveloper(devId, req));
    }

    @Test
    void testGetDeveloperById_NotFound() throws BugTrackingException {
        int devId = 404;
        when(developerService.getDeveloperById(devId)).thenThrow(new BugTrackingException("Developer not found"));

        assertThrows(BugTrackingException.class, () -> developerController.getDeveloperById(devId));
    }

    @Test
    void testGetAllDevelopers_Failure() throws BugTrackingException {
        when(developerService.getAllDevelopers()).thenThrow(new BugTrackingException("Fetch failed"));

        assertThrows(BugTrackingException.class, () -> developerController.getAllDevelopers());
    }

    @Test
    void testGetProjectsByDeveloper_Failure() throws BugTrackingException {
        int devId = 2;
        when(developerService.getProjectByDevId(devId)).thenThrow(new BugTrackingException("Projects not found"));

        assertThrows(BugTrackingException.class, () -> developerController.getProjectsByDeveloper(devId));
    }

    @Test
    void testUpdateBug_Failure() throws BugTrackingException {
        BugRequestDto bugDto = new BugRequestDto();
        int bugId = 101;
        bugDto.setBugId(bugId);
        when(bugService.updateBug(bugDto)).thenThrow(new BugTrackingException("Bug update failed"));

        assertThrows(BugTrackingException.class, () -> developerController.updateBug(bugId, bugDto));
    }

    @Test
    void testChangeBugStatus_Failure() {
        int bugId = 202;
        String status = "INVALID";
        BugRequestDto bugDto = new BugRequestDto();
        bugDto.setBugId(bugId);
        bugDto.setStatus(status);

        when(bugService.updateBugStatus(bugDto)).thenThrow(new RuntimeException("Invalid status"));

        assertThrows(RuntimeException.class, () -> developerController.changeBugStatus(bugId, status));
    }


}