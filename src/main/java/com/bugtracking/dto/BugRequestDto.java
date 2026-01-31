package com.bugtracking.dto;

import java.time.LocalDate;

import com.bugtracking.util.Severity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BugRequestDto {

	// Unique identifier for the bug
	private Integer bugId;

	// Title of the bug
	@NotBlank(message = "Title is mandatory")
	@Size(min = 3, max = 100, message = "Title must be between 3 and 100 characters")
	private String bugTitle;

	// Detailed description of the bug
	@NotBlank(message = "Description is mandatory")
	@Size(min = 10, max = 500, message = "Description must be between 10 and 500 characters")
	private String bugDescription;

	// Severity level of the bug
	@NotNull(message = "Severity must not be null")
	private Severity severity;

	// Current status of the bug
	@NotBlank(message = "Status is mandatory")
	private String status;

	// ID of the associated project
	@NotNull(message = "Project ID is mandatory")
	private Integer projectId;

	// ID of the test engineer who created the bug
	@NotNull(message = "cTest Engineer ID is mandatory")
	private Integer createdbyId;

	// ID of the developer assigned to fix the bug
	@NotNull(message = "aDev Engineer ID is mandatory")
	private Integer assignedtoId;

	// Date when the bug was created
	private LocalDate createdDate;

	// Date when the bug was resolved
	private LocalDate resolvedDate;
	
//	@NotNull(message = "UpdatedBy user ID is mandatory")
//	private Integer updatedByUserId;

}