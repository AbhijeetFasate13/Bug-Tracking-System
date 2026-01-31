package com.bugtracking.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BugResponseDto {

	// Unique identifier for the bug
	private Integer bugId;

	// Title of the bug
	private String bugTitle;

	// Current status of the bug
	private String status;

	// Severity level of the bug
	private String severity;

	// Name of the associated project
	private String projectName;

	// ID of the developer assigned to fix the bug
	private Integer assignedTo;

	// ID of the test engineer who reported the bug
	private Integer createdBy;
}