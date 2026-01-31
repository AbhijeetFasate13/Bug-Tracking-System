package com.bugtracking.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDto {

	// Unique identifier for the user
	private Long id;

	// Username of the user
	private String userName;

	// Email address of the user
	private String userEmail;

	// Role assigned to the user (e.g., Admin, Developer, TestEngineer)
	private String userRole;
}