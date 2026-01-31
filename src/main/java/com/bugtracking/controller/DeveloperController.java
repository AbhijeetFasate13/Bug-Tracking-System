package com.bugtracking.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.bugtracking.dto.BugRequestDto;
import com.bugtracking.dto.BugResponseDto;
import com.bugtracking.dto.DeveloperRequestDto;
import com.bugtracking.dto.DeveloperResponseDto;
import com.bugtracking.dto.ProjectResponseDto;
import com.bugtracking.exception.BugTrackingException;
import com.bugtracking.service.IBugService;
import com.bugtracking.service.IDeveloperService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@CrossOrigin(origins = "http://localhost:5174")

@RequestMapping("/api/developers")
@Tag(name = "Developer Controller", description = "APIs for managing developers and their assigned bugs/projects")
public class DeveloperController {

	private static final Logger logger = LoggerFactory.getLogger(DeveloperController.class);

	private final IDeveloperService developerService;
	private final IBugService bugService;

	public DeveloperController(IDeveloperService developerService, IBugService bugService) {
		this.developerService = developerService;
		this.bugService = bugService;
	}

	// Creates a new developer account
	@PostMapping
	@Operation(summary = "Add Developer", description = "Create a new developer account")
	public ResponseEntity<DeveloperResponseDto> addDeveloper(@Valid @RequestBody DeveloperRequestDto req)
			throws BugTrackingException {
		logger.info("Add Developer API called");
		return ResponseEntity.ok(developerService.addDeveloper(req));
	}

	// Updates developer details by ID
	@PutMapping("/{id}")
	@Operation(summary = "Update Developer", description = "Update developer details by ID")
	public ResponseEntity<DeveloperResponseDto> updateDeveloper(@PathVariable Integer id,
			@Valid @RequestBody DeveloperRequestDto req) throws BugTrackingException {
		logger.info("Update Developer API called");
		req.setUserId(id);
		return ResponseEntity.ok(developerService.updateDeveloper(req));
	}

	// Retrieves developer details by ID
	@GetMapping("/{id}")
	@Operation(summary = "Get Developer by ID", description = "Fetch developer details by ID")
	public ResponseEntity<DeveloperResponseDto> getDeveloperById(@PathVariable Integer id) throws BugTrackingException {
		logger.info("Get Developer by ID API called");
		return ResponseEntity.ok(developerService.getDeveloperById(id));
	}

	// Retrieves all registered developers
	@GetMapping
	@Operation(summary = "Get All Developers", description = "Fetch all registered developers")
	public ResponseEntity<List<DeveloperResponseDto>> getAllDevelopers() throws BugTrackingException {
		logger.info("Get All Developers API called");
		return ResponseEntity.ok(developerService.getAllDevelopers());
	}

	// Retrieves all projects assigned to a developer
	@GetMapping("/{id}/projects")
	@Operation(summary = "Get Projects by Developer", description = "Fetch all projects assigned to a developer")
	public ResponseEntity<List<ProjectResponseDto>> getProjectsByDeveloper(@PathVariable Integer id)
			throws BugTrackingException {
		logger.info("Get Projects by Developer API called");
		return ResponseEntity.ok(developerService.getProjectByDevId(id));
	}

	// Updates bug details assigned to a developer
	@PutMapping("/bugs/{bugId}")
	@Operation(summary = "Update Bug", description = "Update bug details assigned to a developer")
	public ResponseEntity<BugResponseDto> updateBug(@PathVariable Integer bugId,
			@Valid @RequestBody BugRequestDto bugDto) throws BugTrackingException {
		logger.info("Update Bug API called");
		bugDto.setBugId(bugId);
		return ResponseEntity.ok(bugService.updateBug(bugDto));
	}

	// Updates the status of a bug assigned to a developer
	@PatchMapping("/bugs/{bugId}/status")
	@Operation(summary = "Change Bug Status", description = "Update the status of a bug assigned to a developer")
	public ResponseEntity<BugResponseDto> changeBugStatus(@PathVariable Integer bugId, @RequestParam String status) {
		logger.info("Change Bug Status API called");
		BugRequestDto bugDto = new BugRequestDto();
		bugDto.setBugId(bugId);
		bugDto.setStatus(status);
		return ResponseEntity.ok(bugService.updateBugStatus(bugDto));
	}

}