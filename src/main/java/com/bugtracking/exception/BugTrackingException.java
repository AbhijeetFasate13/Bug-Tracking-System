package com.bugtracking.exception;

// Custom exception for handling bug tracking-related errors
public class BugTrackingException extends RuntimeException {

	// Constructor to pass custom error message to the exception
	public BugTrackingException(String message) {
		super(message);
	}
}