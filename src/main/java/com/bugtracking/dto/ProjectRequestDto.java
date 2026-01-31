package com.bugtracking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProjectRequestDto {

	// Unique identifier for the project (used for updates)
	private Integer projectId;

	// Name of the project
	@NotBlank
	@Size(min = 2, max = 100)
	private String projName;

	// Description of the project
	@NotBlank
	@Size(min = 2, max = 100)
	private String projectDescription;

	// Current status of the project
	@NotBlank
	@Size(min = 2, max = 100)
	private String projStatus;
	
	
	
}