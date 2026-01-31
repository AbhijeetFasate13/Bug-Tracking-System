package com.bugtracking.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRequestDto {

	// Username for the account (letters and spaces only)
	@NotBlank(message = "Username is required")
	@Size(min = 2, max = 50, message = "Username must be between 2 and 50 characters")
	@Pattern(regexp = "^[A-Za-z ]+$", message = "Username must contain only letters and spaces")
	private String userName;

	// Password for the account
	@NotBlank(message = "Password is required")
	@Size(min = 6, max = 100, message = "Password must be between 6 and 100 characters")
	private String userPassword;

	// Email address of the user
	@NotBlank(message = "Email is required")
	@Email(message = "Email should be valid")
	private String userEmail;

	// Contact number (must be exactly 10 digits)
	@NotBlank(message = "Contact number is required")
	@Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid phone number. Must be a 10-digit Indian mobile number starting with 6-9")
	private String userContact;

	// Role assigned to the user (Admin, Developer, or TestEngineer)
	@NotBlank(message = "Role is required")
	@Pattern(regexp = "^(Admin|Developer|TestEngineer)$", message = "Role must be Admin, Developer, or TestEngineer")
	private String userRole;
}