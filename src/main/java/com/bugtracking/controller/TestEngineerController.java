package com.bugtracking.controller;

import java.util.List;

import com.bugtracking.dto.BugRequestDto;
import com.bugtracking.dto.BugResponseDto;
import com.bugtracking.dto.ProjectResponseDto;
import com.bugtracking.dto.TestEngineerRequestDto;
import com.bugtracking.dto.TestEngineerResponseDto;
import com.bugtracking.exception.BugTrackingException;
import com.bugtracking.service.IBugService;
import com.bugtracking.service.ITestEngineerService;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@CrossOrigin(origins = "http://localhost:5174")

@RequestMapping("/api/testers")
@Tag(name = "Test Engineer Controller", description = "APIs for managing test engineers and bugs")
public class TestEngineerController {

	private static final Logger logger = LoggerFactory.getLogger(TestEngineerController.class);

	private final IBugService bugService;
	private final ITestEngineerService testEngineerService;

	public TestEngineerController(IBugService bugService, ITestEngineerService testEngineerService) {
		this.bugService = bugService;
		this.testEngineerService = testEngineerService;
	}

	// Creates a new test engineer account
	@PostMapping
	@Operation(summary = "Add Test Engineer", description = "Create a new test engineer account")
	public ResponseEntity<TestEngineerResponseDto> addTestEngineer(@Valid @RequestBody TestEngineerRequestDto req)
			throws BugTrackingException {
		logger.info("Add Test Engineer API called");
		return ResponseEntity.ok(testEngineerService.addTestEngineer(req));
	}

	// Updates test engineer details by ID
	@PutMapping("/{id}")
	@Operation(summary = "Update Test Engineer", description = "Update test engineer details by ID")
	public ResponseEntity<TestEngineerResponseDto> updateTestEngineer(@PathVariable Integer id,
			@Valid @RequestBody TestEngineerRequestDto req) throws BugTrackingException {
		logger.info("Update Test Engineer API called");
		req.setUserId(id);
		return ResponseEntity.ok(testEngineerService.updateTestEngineer(req));
	}

	// Retrieves test engineer details by ID
	@GetMapping("/{id}")
	@Operation(summary = "Get Test Engineer by ID", description = "Fetch test engineer details by ID")
	public ResponseEntity<TestEngineerResponseDto> getTestEngineerById(@PathVariable Integer id)
			throws BugTrackingException {
		logger.info("Get Test Engineer by ID API called");
		return ResponseEntity.ok(testEngineerService.getTestEngineerById(id));
	}

	// Retrieves all registered test engineers
	@GetMapping
	@Operation(summary = "Get All Test Engineers", description = "Fetch all registered test engineers")
	public ResponseEntity<List<TestEngineerResponseDto>> getAllTestEngineers() throws BugTrackingException {
		logger.info("Get All Test Engineers API called");
		return ResponseEntity.ok(testEngineerService.getAllTestEngineers());
	}

	// Creates a new bug reported by a test engineer
	@PostMapping("/bugs")
	@Operation(summary = "Create Bug", description = "Report a new bug by a test engineer")
	public ResponseEntity<BugResponseDto> createBug(@Valid @RequestBody BugRequestDto bugDto)
			throws BugTrackingException {
		logger.info("Create Bug API called");
		return ResponseEntity.ok(bugService.createBug(bugDto));
	}

	// Updates bug details reported by a test engineer
	@PutMapping("/bugs/{bugId}")
	@Operation(summary = "Update Bug", description = "Update bug details reported by a test engineer")
	public ResponseEntity<BugResponseDto> updateBug(@PathVariable Integer bugId,
			@Valid @RequestBody BugRequestDto bugDto) throws BugTrackingException {
		logger.info("Update Bug API called");
		bugDto.setBugId(bugId);
		return ResponseEntity.ok(bugService.updateBug(bugDto));
	}

	// Changes the status of a bug
	@PatchMapping("/bugs/{bugId}/status")
	@Operation(summary = "Change Bug Status", description = "Update the status of a bug")
	public ResponseEntity<BugResponseDto> changeBugStatus(@PathVariable Integer bugId, @RequestParam String status) {
		logger.info("Change Bug Status API called");
		BugRequestDto bugDto = new BugRequestDto();
		bugDto.setBugId(bugId);
		bugDto.setStatus(status);
		return ResponseEntity.ok(bugService.updateBugStatus(bugDto));
	}

	// Retrieves bug details by ID
	@GetMapping("/bugs/{bugId}")
	@Operation(summary = "Get Bug by ID", description = "Fetch bug details by ID")
	public ResponseEntity<BugResponseDto> getBugById(@PathVariable Integer bugId) throws BugTrackingException {
		logger.info("Get Bug by ID API called");
		return ResponseEntity.ok(bugService.findBugById(bugId));
	}
	
    @GetMapping("/{userId}/projects")
    public List<ProjectResponseDto> getProjectsByTestEngineerId(@PathVariable Integer userId) throws BugTrackingException {
        logger.info("Received request to fetch projects for Test Engineer ID: {}", userId);
        return testEngineerService.getProjectsByTesterId(userId);
    }
    @GetMapping("/specialization")
    public List<TestEngineerResponseDto> findBySpecialization(@RequestParam String specialization) {
        logger.info("Received request to fetch engineers by specialization: {}", specialization);
        return testEngineerService.findBySpecialization(specialization);
    }



}