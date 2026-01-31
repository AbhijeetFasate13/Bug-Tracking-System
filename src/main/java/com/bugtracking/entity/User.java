package com.bugtracking.entity;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "user")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Inheritance(strategy = InheritanceType.JOINED)
public class User {

	// Primary key for the user entity
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "user_id")
	private Integer userId;

	// Username of the user
	private String userName;

	// Password for the user's account
	private String userPassword;

	// Email address of the user
	private String userEmail;

	// Contact number of the user
	private String userContact;

	// Role assigned to the user (Admin, Developer, Tester)
	private String userRole;

	// Projects where the user is listed as a developer
	@ManyToMany(mappedBy = "developerList")
	@JsonIgnore

	private List<Project> developerProjects;

	// Bugs created/reported by the user
	@OneToMany(mappedBy = "createdBy")
	@JsonIgnore

	private List<Bug> createdBugs;

	// Bugs assigned to the user for resolution
	@OneToMany(mappedBy = "assignedTo")
	@JsonIgnore

	private List<Bug> assignedBugs;

	// Projects assigned to the user
	@ManyToMany(mappedBy = "assignedUsers")
	@JsonIgnore

	private List<Project> assignedProjects;
}