package com.wipro.studentgrade.util;

/**
 * Custom exception thrown when marks are not in 0-100 range
 */
public class InvalidMarkException extends Exception {

    public InvalidMarkException(String message) {
        super(message);
    }

    @Override
    public String toString() {
        return "InvalidMarkException: " + getMessage();
    }
}