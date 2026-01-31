package com.bugtracking.entity;

import java.util.List;

import com.bugtracking.exception.BugTrackingException;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Project {

	// Primary key for the project entity
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer projectId;

	// Name of the project
	private String projectName;

	// Description of the project
	private String projectDescription;

	// Current status of the project
	private String status;

	// List of developers assigned to the project
	@ManyToMany
	@JoinTable(name = "project_developers", joinColumns = @JoinColumn(name = "project_id"), inverseJoinColumns = @JoinColumn(name = "user_id"))
	@JsonIgnore

	private List<User> developerList;

	// List of test engineers assigned to the project
	@ManyToMany
	@JoinTable(name = "project_test_engineers", joinColumns = @JoinColumn(name = "project_id"), inverseJoinColumns = @JoinColumn(name = "test_engineer_id"))
	@JsonIgnore

	private List<TestEngineer> testEngineerList;

	// List of users assigned to the project
	@ManyToMany
	@JoinTable(name = "project_users", joinColumns = @JoinColumn(name = "project_id"), inverseJoinColumns = @JoinColumn(name = "user_id"))
	@JsonIgnore

	private List<User> assignedUsers;

	// Admin user who created the project
	@ManyToOne
	@JoinColumn(name = "created_by")
	@JsonIgnore

	private User createdBy;

	// Setter method to assign the admin who created the project
	public void setCreatedBy(User admin) {
		if (!admin.getUserRole().equalsIgnoreCase("ADMIN")) {
	        throw new BugTrackingException("Only admins can create projects");
	    }
		this.createdBy = admin;
	}
}