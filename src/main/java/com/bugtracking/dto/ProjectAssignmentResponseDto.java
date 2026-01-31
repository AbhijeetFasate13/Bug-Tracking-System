package com.bugtracking.dto;

import java.util.List;
import lombok.Data;

@Data
public class ProjectAssignmentResponseDto {

	// ID of the assigned project
	private Integer projectId;

	// Status of the assignment operation
	private String status;

	// ID of the admin who performed the assignment
	private Integer createdByAdminId;

	// List of developer IDs assigned to the project
	private List<Integer> developerIds;

	// List of test engineer IDs assigned to the project
	private List<Integer> testEngineerIds;
}