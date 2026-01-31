package com.bugtracking.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.bugtracking.entity.TestEngineer;

public interface ITestEngineerRepository extends JpaRepository<TestEngineer, Integer> {

	// Check if a test engineer exists by name
	boolean existsByTesterName(String userName);

	// Check if a test engineer exists by email
	boolean existsByUserEmail(String userEmail);
	
	    List<TestEngineer> findBySpecialization(@Param("specialization") String specialization);
	
	
	
}