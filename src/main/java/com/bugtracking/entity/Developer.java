package com.bugtracking.entity;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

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
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Developer extends User {

	// Name of the developer
	private String devName;

	// Skill set or expertise of the developer
	private String devSkill;

	// Projects assigned to the developer
	@ManyToMany(mappedBy = "developerList", fetch = FetchType.LAZY)
	@JsonIgnore

	private List<Project> projects;

	// Bugs assigned to the developer
	@OneToMany(mappedBy = "assignTo", cascade = CascadeType.ALL, orphanRemoval = true)
	@JsonIgnore

	private List<Bug> assignedBugs;
}