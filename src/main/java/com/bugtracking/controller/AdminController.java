package com.bugtracking.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.bugtracking.dto.ProjectAssignmentRequestDto;
import com.bugtracking.dto.ProjectAssignmentResponseDto;
import com.bugtracking.entity.Project;
import com.bugtracking.entity.User;
import com.bugtracking.exception.BugTrackingException;
import com.bugtracking.service.IAdminService;
import com.bugtracking.service.IDeveloperService;
import com.bugtracking.service.ITestEngineerService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@CrossOrigin(origins = "http://localhost:5174")

@RequestMapping("/api/admin")
@Tag(name = "Admin Controller", description = "APIs for administrative project and user management")
public class AdminController {

	private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

	private final IAdminService adminService;
	 private final IDeveloperService developerService;
	    private final ITestEngineerService testEngineerService;

	public AdminController(IAdminService adminService,IDeveloperService developerService,ITestEngineerService testEngineerService) {
		this.adminService = adminService;
		this.developerService=developerService;
		this.testEngineerService=testEngineerService;
	}

	// Assigns a project to developers and testers
	@PostMapping("/project/assign")
	@Operation(summary = "Assign Project", description = "Assign an existing project to developers and testers")
	public ResponseEntity<ProjectAssignmentResponseDto> assignProject(
			@Valid @RequestBody ProjectAssignmentRequestDto dto) throws BugTrackingException {
		logger.info("Assign Project API called");
		return ResponseEntity.ok(adminService.assignProject(dto));
	}

	// Retrieves all projects
	@GetMapping("/projects")
	@Operation(summary = "Get All Projects", description = "Fetch all projects")
	public ResponseEntity<List<Project>> getAllProjects() {
		logger.info("Get All Projects API called");
		return ResponseEntity.ok(adminService.getAllProjects());
	}

	// Retrieves a project by its ID
	@GetMapping("/project/{projectId}")
	@Operation(summary = "Get Project by ID", description = "Fetch project details by ID")
	public ResponseEntity<Project> getProjectById(@PathVariable Integer projectId) throws BugTrackingException {
		logger.info("Get Project by ID API called");
		return ResponseEntity.ok(adminService.getProjectById(projectId));
	}

	// Retrieves developer details by user ID
	@GetMapping("/developer/{userId}")
	@Operation(summary = "Get Developer by ID", description = "Fetch developer details by user ID")
	public ResponseEntity<User> getDeveloperById(@PathVariable Integer userId) throws BugTrackingException {
		logger.info("Get Developer by ID API called");
		return ResponseEntity.ok(adminService.getDeveloperById(userId));
	}

	// Retrieves tester details by user ID
	@GetMapping("/tester/{userId}")
	@Operation(summary = "Get Tester by ID", description = "Fetch tester details by user ID")
	public ResponseEntity<User> getTesterById(@PathVariable Integer userId) throws BugTrackingException {
		logger.info("Get Tester by ID API called");
		return ResponseEntity.ok(adminService.getTesterById(userId));
	}

	// Updates developer's name by user ID
	@PutMapping("/developer/update")
	@Operation(summary = "Update Developer", description = "Update developer's name by user ID")
	public ResponseEntity<String> updateDeveloper(@RequestParam Integer userId, @RequestParam String newName)
			throws BugTrackingException {
		logger.info("Update Developer API called");
		return ResponseEntity.ok(adminService.updateDeveloper(userId, newName));
	}

	// Updates tester's name by user ID
	@PutMapping("/tester/update")
	@Operation(summary = "Update Tester", description = "Update tester's name by user ID")
	public ResponseEntity<String> updateTester(@RequestParam Integer userId, @RequestParam String newName)
			throws BugTrackingException {
		logger.info("Update Tester API called");
		return ResponseEntity.ok(adminService.updateTester(userId, newName));
	}

	// Deletes a project by its ID
	@DeleteMapping("/project/{projectId}")
	@Operation(summary = "Delete Project", description = "Delete project by ID")
	public ResponseEntity<String> deleteProject(@PathVariable Integer projectId) throws BugTrackingException {
		logger.info("Delete Project API called");
		return ResponseEntity.ok(adminService.deleteProject(projectId));
	}
	@DeleteMapping("/developer/{id}")
    public ResponseEntity<String> deleteDeveloper(@PathVariable Integer id) {
        try {
            String result = adminService.deleteDeveloper(id);
            return ResponseEntity.ok(result);
        } catch (BugTrackingException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
 
    @DeleteMapping("/tester/{id}")
    public ResponseEntity<String> deleteTester(@PathVariable Integer id) {
        try {
            String result = adminService.deleteTester(id);
            return ResponseEntity.ok(result);
        } catch (BugTrackingException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
	
}