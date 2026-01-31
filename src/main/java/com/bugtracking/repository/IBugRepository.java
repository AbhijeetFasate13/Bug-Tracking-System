package com.bugtracking.repository;

import java.time.LocalDate;
import java.util.List;

import javax.print.attribute.standard.Severity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bugtracking.entity.Bug;
import com.bugtracking.util.BugStatus;

@Repository
public interface IBugRepository extends JpaRepository<Bug, Integer> {

	// Find bugs by their status
	List<Bug> findByStatus(BugStatus status);

	// Find bugs by their severity level
	List<Bug> findBySeverity(com.bugtracking.util.Severity severity);

	// Find bugs by associated project ID
	List<Bug> findByProject_ProjectId(Integer projectId);

	// Find bugs assigned to a specific user
	List<Bug> findByAssignedTo_UserId(Integer userId);

	// Find bugs assigned to a user with a specific status
	List<Bug> findByAssignedTo_UserIdAndStatus(Integer userId, BugStatus status);

	// Find bugs reported on a specific date
	List<Bug> findByStartDate(LocalDate date);

	// Find bugs assigned to a user within a date range
	List<Bug> findByAssignedTo_UserIdAndStartDateBetween(Integer userId, LocalDate start, LocalDate end);

	// Find bugs created by a specific test engineer
	List<Bug> findByCreatedBy_UserId(Integer testEngId);

	// Find bugs for a project assigned to a specific developer
	List<Bug> findByProject_ProjectIdAndAssignedTo_UserId(Integer projectId, Integer userId);

	// Find bugs for a project created by a specific test engineer
	List<Bug> findByProject_ProjectIdAndCreatedBy_UserId(Integer projectId, Integer testEngId);
}