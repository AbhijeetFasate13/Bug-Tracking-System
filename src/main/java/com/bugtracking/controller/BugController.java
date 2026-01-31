package com.bugtracking.controller;

import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.bugtracking.dto.BugRequestDto;
import com.bugtracking.dto.BugResponseDto;
import com.bugtracking.exception.BugTrackingException;
import com.bugtracking.service.IBugService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@CrossOrigin(origins = "http://localhost:5174")

@RequestMapping("/api/bugs")
@Tag(name = "Bug Controller", description = "APIs for managing bugs and tracking issues")
public class BugController {

	private static final Logger logger = LoggerFactory.getLogger(BugController.class);

	private final IBugService bugService;

	public BugController(IBugService bugService) {
		this.bugService = bugService;
	}

	// Creates a new bug report
	@PostMapping
	@Operation(summary = "Create Bug", description = "Report a new bug")
	public ResponseEntity<BugResponseDto> createBug(@Valid @RequestBody BugRequestDto bugDto)
			throws BugTrackingException {
		logger.info("Create Bug API called");
		return ResponseEntity.ok(bugService.createBug(bugDto));
	}

	// Updates an existing bug by ID
	@PutMapping("/{id}")
	@Operation(summary = "Update Bug", description = "Update bug details by ID")
	public ResponseEntity<BugResponseDto> updateBug(@PathVariable Integer id, @Valid @RequestBody BugRequestDto bugDto)
			throws BugTrackingException {
		logger.info("Update Bug API called");
		bugDto.setBugId(id);
		return ResponseEntity.ok(bugService.updateBug(bugDto));
	}

	// Retrieves a bug by its ID
	@GetMapping("/{id}")
	@Operation(summary = "Get Bug by ID", description = "Fetch bug details by ID")
	public ResponseEntity<BugResponseDto> getBugById(@PathVariable Integer id) throws BugTrackingException {
		logger.info("Get Bug by ID API called");
		return ResponseEntity.ok(bugService.findBugById(id));
	}

	// Retrieves all reported bugs
	@GetMapping
	@Operation(summary = "Get All Bugs", description = "Fetch all reported bugs")
	public ResponseEntity<List<BugResponseDto>> getAllBugs() throws BugTrackingException {
		logger.info("Get All Bugs API called");
		return ResponseEntity.ok(bugService.findAllBugs());
	}

	// Retrieves bugs reported under a specific project
	@GetMapping("/project/{projId}")
	@Operation(summary = "Get Bugs by Project", description = "Fetch bugs reported under a specific project")
	public ResponseEntity<List<BugResponseDto>> getBugsByProject(@PathVariable Integer projId)
			throws BugTrackingException {
		logger.info("Get Bugs by Project API called");
		return ResponseEntity.ok(bugService.findAllBugsByProjectId(projId));
	}

	// Retrieves bugs assigned to a specific developer
	@GetMapping("/developer/{devId}")
	@Operation(summary = "Get Bugs by Developer", description = "Fetch bugs assigned to a specific developer")
	public ResponseEntity<List<BugResponseDto>> getBugsByDeveloper(@PathVariable Integer devId)
			throws BugTrackingException {
		logger.info("Get Bugs by Developer API called");
		return ResponseEntity.ok(bugService.findBugsAssignedToDeveloper(devId));
	}

	// Retrieves bugs assigned to a developer filtered by status
	@GetMapping("/developer/{devId}/status/{status}")
	@Operation(summary = "Get Bugs by Developer and Status", description = "Fetch bugs assigned to a developer filtered by status")
	public ResponseEntity<List<BugResponseDto>> getBugsByDeveloperAndStatus(@PathVariable Integer devId,
			@PathVariable String status) throws BugTrackingException {
		logger.info("Get Bugs by Developer and Status API called");
		return ResponseEntity.ok(bugService.findBugsAssignedToDeveloperByStatus(devId, status));
	}

	// Retrieves bugs filtered by status
	@GetMapping("/status/{status}")
	@Operation(summary = "Get Bugs by Status", description = "Fetch bugs filtered by status")
	public ResponseEntity<List<BugResponseDto>> getBugsByStatus(@PathVariable String status)
			throws BugTrackingException {
		logger.info("Get Bugs by Status API called");
		return ResponseEntity.ok(bugService.findBugsByStatus(status));
	}

	// Retrieves bugs filtered by severity level
	@GetMapping("/severity/{severity}")
	@Operation(summary = "Get Bugs by Severity", description = "Fetch bugs filtered by severity level")
	public ResponseEntity<List<BugResponseDto>> getBugsBySeverity(@PathVariable String severity)
			throws BugTrackingException {
		logger.info("Get Bugs by Severity API called");
		return ResponseEntity.ok(bugService.findBugsBySeverity(severity));
	}

	// Retrieves bugs reported on a specific date
	@GetMapping("/date/{date}")
	@Operation(summary = "Get Bugs by Date", description = "Fetch bugs reported on a specific date")
	public ResponseEntity<List<BugResponseDto>> getBugsByDate(@PathVariable String date) throws BugTrackingException {
		logger.info("Get Bugs by Date API called");
		return ResponseEntity.ok(bugService.findBugsByDate(LocalDate.parse(date)));
	}

	// Retrieves bugs assigned to a developer within a date range
	@GetMapping("/developer/{devId}/date")
	@Operation(summary = "Get Bugs by Developer and Date Range", description = "Fetch bugs assigned to a developer within a date range")
	public ResponseEntity<List<BugResponseDto>> getBugsByDevAndDateRange(@PathVariable Integer devId,
			@RequestParam String startDate, @RequestParam String endDate) throws BugTrackingException {
		logger.info("Get Bugs by Developer and Date Range API called");
		return ResponseEntity
				.ok(bugService.findBugsByDevIdAndDate(devId, LocalDate.parse(startDate), LocalDate.parse(endDate)));
	}

	// Retrieves bugs created by a specific test engineer
	@GetMapping("/testengineer/{testEngId}")
	@Operation(summary = "Get Bugs by Test Engineer", description = "Fetch bugs created by a specific test engineer")
	public ResponseEntity<List<BugResponseDto>> getBugsByTestEngineer(@PathVariable Integer testEngId)
			throws BugTrackingException {
		logger.info("Get Bugs by Test Engineer API called");
		return ResponseEntity.ok(bugService.findBugsCreatedByTestEngineer(testEngId));
	}

	// Retrieves bugs for a project assigned to a specific developer
	@GetMapping("/project/{projId}/developer/{devId}")
	@Operation(summary = "Get Bugs by Project and Developer", description = "Fetch bugs for a project assigned to a specific developer")
	public ResponseEntity<List<BugResponseDto>> getBugsByProjectAndDeveloper(@PathVariable Integer projId,
			@PathVariable Integer devId) throws BugTrackingException {
		logger.info("Get Bugs by Project and Developer API called");
		return ResponseEntity.ok(bugService.findBugsByProjectIdAndDevId(projId, devId));
	}

	// Retrieves bugs for a project created by a specific test engineer
	@GetMapping("/project/{projId}/testengineer/{testEngId}")
	@Operation(summary = "Get Bugs by Project and Test Engineer", description = "Fetch bugs for a project created by a specific test engineer")
	public ResponseEntity<List<BugResponseDto>> getBugsByProjectAndTestEngineer(@PathVariable Integer projId,
			@PathVariable Integer testEngId) throws BugTrackingException {
		logger.info("Get Bugs by Project and Test Engineer API called");
		return ResponseEntity.ok(bugService.findBugsByProjectIdAndTestEngId(projId, testEngId));
	}
}