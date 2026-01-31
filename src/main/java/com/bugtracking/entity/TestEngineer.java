package com.bugtracking.entity;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor

@CrossOrigin(origins = "http://localhost:5174")

@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class TestEngineer extends User {

	// Name of the test engineer
	private String testerName;

	// Area of specialization for the test engineer
	private String specialization;

	// List of bugs created/reported by the test engineer
	@OneToMany(mappedBy = "createdBy", cascade = CascadeType.ALL, orphanRemoval = true)
	@JsonIgnore

	private List<Bug> createdBugs;

	// List of projects assigned to the test engineer
	@ManyToMany(mappedBy = "testEngineerList", fetch = FetchType.LAZY)
	@JsonIgnore

	private List<Project> projects;
}