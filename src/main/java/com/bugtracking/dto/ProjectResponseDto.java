package com.bugtracking.dto;

import lombok.Data;

@Data
public class ProjectResponseDto {

	// Unique identifier for the project
	private Integer projectId;

	// Name of the project
	private String projectName;

	// Description of the project
	private String projectDescription;

	// Current status of the project
	private String projectStatus;
}