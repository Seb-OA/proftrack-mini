package com.osornio.proftrack.service;

/**
 * Thrown when a requested Submission cannot be found in the repository.
 */
public class SubmissionNotFoundException extends RuntimeException {

    public SubmissionNotFoundException(String message) {
        super(message);
    }
}