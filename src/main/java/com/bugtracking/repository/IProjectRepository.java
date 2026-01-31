package com.bugtracking.repository;

import com.bugtracking.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IProjectRepository extends JpaRepository<Project, Integer> {

	// Repository interface for Project entity with built-in CRUD operations

	// Example: Optional<Project> findByProjectName(String projectName);
}