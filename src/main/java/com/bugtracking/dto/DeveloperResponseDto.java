package com.bugtracking.dto;

import lombok.Data;

@Data
public class DeveloperResponseDto {

	// Unique identifier for the developer (primary key)
	private Integer userId; // same as Developer PK

	// Name of the developer
	private String devName;

	// Skill set or expertise of the developer
	private String devSkill;

	// Username associated with the developer's account
	private String userName;

	// Email address of the developer
	private String userEmail;
}