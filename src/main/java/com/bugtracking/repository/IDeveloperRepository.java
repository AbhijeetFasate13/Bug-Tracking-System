package com.bugtracking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bugtracking.entity.Developer;

@Repository
public interface IDeveloperRepository extends JpaRepository<Developer, Integer> {

	// Check if a developer exists by name
	boolean existsByDevName(String userName);

	// Check if a developer exists by email
	boolean existsByUserEmail(String userEmail);
}