package com.bugtracking.dto;

import lombok.Data;

@Data
public class TestEngineerResponseDto {

	// Unique identifier for the test engineer
	private Integer userId;

	// Name of the test engineer
	private String testerName;

	// Area of specialization for the test engineer
	private String specialization;

	// Username associated with the test engineer's account
	private String userName;

	// Email address of the test engineer
	private String userEmail;
}