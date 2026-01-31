package com.bugtracking.util;

public enum UserRole {
    USER("USER"),
    DEVELOPER("DEVELOPER"),
    TEST_ENGINEER("TEST_ENGINEER"),
    ADMIN("ADMIN");

    private final String value;

    UserRole(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
