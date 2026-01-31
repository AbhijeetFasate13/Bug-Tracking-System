package com.bugtracking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TestEngineerRequestDto {

	// Unique identifier for the test engineer (used for updates)
	private Integer userId;

	// Name of the test engineer
	@NotBlank
	@Size(min = 2, max = 100)
	private String testerName;

	// Area of specialization for the test engineer
	@NotBlank
	@Size(min = 2, max = 100)
	private String specialization;

	// Password for the test engineer's user account
	private String userPassword;

	// Contact information for the test engineer
	@Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid phone number. Must be a 10-digit Indian mobile number starting with 6-9")
	private String userContact;

	// Username for login
	private String userName;

	// Email address of the test engineer
	private String userEmail;
}