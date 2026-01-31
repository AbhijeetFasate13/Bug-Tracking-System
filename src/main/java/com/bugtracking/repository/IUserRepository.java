package com.bugtracking.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bugtracking.dto.UserRequestDto;
import com.bugtracking.dto.UserResponseDto;
import com.bugtracking.entity.User;

@Repository
public interface IUserRepository extends JpaRepository<User, Integer> {

	// Checks if a user exists with the given username
	boolean existsByUserName(String userName);

	// Retrieves a user entity by username
	Optional<User> findByUserName(String userName);
}