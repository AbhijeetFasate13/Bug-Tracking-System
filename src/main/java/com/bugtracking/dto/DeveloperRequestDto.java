package com.bugtracking.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class DeveloperRequestDto {

	// Unique identifier for the developer (used for updates)
	private Integer userId; // existing userId (if updating)

	// Name of the developer
	@NotBlank
	@Size(min = 2, max = 100)
	private String devName;

	// Developer's skill set or expertise
	@NotBlank
	@Size(min = 2, max = 100)
	private String devSkill;

	// Password for the developer's user account
	private String userPassword;

	// Contact information for the developer
	@Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid phone number. Must be a 10-digit Indian mobile number starting with 6-9")
	private String userContact;

	// Username for login (must be unique)
	@NotBlank
	@Size(min = 3, max = 100)
	private String userName;

	// Email address of the developer (must be valid and unique)
	@NotBlank
	@Email
	@Size(max = 150)
	private String userEmail;
}