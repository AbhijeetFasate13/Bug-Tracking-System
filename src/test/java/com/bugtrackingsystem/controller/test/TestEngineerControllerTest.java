package com.bugtrackingsystem.controller.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import com.bugtracking.controller.TestEngineerController;
import com.bugtracking.dto.BugRequestDto;
import com.bugtracking.dto.BugResponseDto;
import com.bugtracking.dto.TestEngineerRequestDto;
import com.bugtracking.dto.TestEngineerResponseDto;
import com.bugtracking.exception.BugTrackingException;
import com.bugtracking.service.IBugService;
import com.bugtracking.service.ITestEngineerService;

@ExtendWith(MockitoExtension.class)
class TestEngineerControllerTest {

    @Mock
    private IBugService bugService;

    @Mock
    private ITestEngineerService testEngineerService;

    @InjectMocks
    private TestEngineerController testEngineerController;

    @Test
    void testAddTestEngineer_Failure() throws BugTrackingException {
        TestEngineerRequestDto req = new TestEngineerRequestDto();
        when(testEngineerService.addTestEngineer(req)).thenThrow(new BugTrackingException("Add failed"));

        assertThrows(BugTrackingException.class, () -> testEngineerController.addTestEngineer(req));
    }

    @Test
    void testUpdateTestEngineer_Failure() throws BugTrackingException {
        TestEngineerRequestDto req = new TestEngineerRequestDto();
        int id = 1;
        req.setUserId(id);
        when(testEngineerService.updateTestEngineer(req)).thenThrow(new BugTrackingException("Update failed"));

        assertThrows(BugTrackingException.class, () -> testEngineerController.updateTestEngineer(id, req));
    }

    @Test
    void testGetTestEngineerById_NotFound() throws BugTrackingException {
        int id = 404;
        when(testEngineerService.getTestEngineerById(id)).thenThrow(new BugTrackingException("Not found"));

        assertThrows(BugTrackingException.class, () -> testEngineerController.getTestEngineerById(id));
    }

    @Test
    void testGetAllTestEngineers_Failure() throws BugTrackingException {
        when(testEngineerService.getAllTestEngineers()).thenThrow(new BugTrackingException("Fetch failed"));

        assertThrows(BugTrackingException.class, () -> testEngineerController.getAllTestEngineers());
    }

    @Test
    void testCreateBug_Failure() throws BugTrackingException {
        BugRequestDto bugDto = new BugRequestDto();
        when(bugService.createBug(bugDto)).thenThrow(new BugTrackingException("Bug creation failed"));

        assertThrows(BugTrackingException.class, () -> testEngineerController.createBug(bugDto));
    }

    @Test
    void testUpdateBug_Failure() throws BugTrackingException {
        BugRequestDto bugDto = new BugRequestDto();
        int bugId = 101;
        bugDto.setBugId(bugId);
        when(bugService.updateBug(bugDto)).thenThrow(new BugTrackingException("Bug update failed"));

        assertThrows(BugTrackingException.class, () -> testEngineerController.updateBug(bugId, bugDto));
    }

    @Test
    void testChangeBugStatus_Failure() {
        int bugId = 202;
        String status = "INVALID";
        BugRequestDto bugDto = new BugRequestDto();
        bugDto.setBugId(bugId);
        bugDto.setStatus(status);

        when(bugService.updateBugStatus(bugDto)).thenThrow(new RuntimeException("Invalid status"));

        assertThrows(RuntimeException.class, () -> testEngineerController.changeBugStatus(bugId, status));
    }

    @Test
    void testGetBugById_NotFound() throws BugTrackingException {
        int bugId = 303;
        when(bugService.findBugById(bugId)).thenThrow(new BugTrackingException("Bug not found"));

        assertThrows(BugTrackingException.class, () -> testEngineerController.getBugById(bugId));
    }
    @Test
    void testAddTestEngineer_Success() throws BugTrackingException {
        TestEngineerRequestDto req = new TestEngineerRequestDto();
        TestEngineerResponseDto res = new TestEngineerResponseDto();
        when(testEngineerService.addTestEngineer(req)).thenReturn(res);
 
        ResponseEntity<TestEngineerResponseDto> response = testEngineerController.addTestEngineer(req);
 
        assertEquals(res, response.getBody());
        assertEquals(200, response.getStatusCodeValue());
    }
    @Test
    void testUpdateTestEngineer_Success() throws BugTrackingException {
        int id = 1;
        TestEngineerRequestDto req = new TestEngineerRequestDto();
        req.setUserId(id);
        TestEngineerResponseDto res = new TestEngineerResponseDto();
        when(testEngineerService.updateTestEngineer(req)).thenReturn(res);
 
        ResponseEntity<TestEngineerResponseDto> response = testEngineerController.updateTestEngineer(id, req);
 
        assertEquals(res, response.getBody());
        assertEquals(200, response.getStatusCodeValue());
    }
    @Test
    void testGetTestEngineerById_Success() throws BugTrackingException {
        int id = 1;
        TestEngineerResponseDto res = new TestEngineerResponseDto();
        when(testEngineerService.getTestEngineerById(id)).thenReturn(res);
 
        ResponseEntity<TestEngineerResponseDto> response = testEngineerController.getTestEngineerById(id);
 
        assertEquals(res, response.getBody());
        assertEquals(200, response.getStatusCodeValue());
    }
 
}