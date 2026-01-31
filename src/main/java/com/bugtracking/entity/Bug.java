package com.bugtracking.entity;

import java.time.LocalDate;

import com.bugtracking.util.BugStatus;
import com.bugtracking.util.Severity;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "bugs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Bug {

	// Primary key for the bug entity
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer bugId;

	// Title of the bug
	private String bugTitle;

	// Detailed description of the bug
	@Column(length = 1000)
	private String bugDescription;

	// Severity level of the bug (e.g., LOW, MEDIUM, HIGH)
	@Enumerated(EnumType.STRING)
	private Severity severity;

	// Current status of the bug (e.g., OPEN, CLOSED, IN_PROGRESS)
	@Enumerated(EnumType.STRING)
	private BugStatus status;

	// Date when the bug was reported
	private LocalDate startDate;

	// Date when the bug was last updated
	private LocalDate lastUpdatedDate;

	// User who created/reported the bug
	@ManyToOne(optional = false)
	@JoinColumn(name = "created_by")
	@JsonIgnore

	private User createdBy;

	// User assigned to resolve the bug
	@ManyToOne
	@JoinColumn(name = "assigned_to")
	@JsonIgnore

	private User assignedTo;

	// Project associated with the bug
	@ManyToOne(optional = false)
	@JoinColumn(name = "project_id", nullable = false)
	@JsonIgnore

	private Project project;
}