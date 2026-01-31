package com.bugtracking.dto;

import java.util.List;

import lombok.Data;

@Data
public class ProjectAssignmentRequestDto {

	// ID of the project to be assigned
	private Integer ProjectId;

	// ID of the admin performing the assignment
	private Integer adminId;

	// List of developer IDs to assign to the project
	private List<Integer> developerIds;

	// List of test engineer IDs to assign to the project
	private List<Integer> testEngineerIds;

}