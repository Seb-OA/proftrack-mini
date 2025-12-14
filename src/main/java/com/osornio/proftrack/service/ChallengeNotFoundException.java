package com.osornio.proftrack.service;

/**
 * Thrown when a requested Challenge cannot be found in the repository.
 */
public class ChallengeNotFoundException extends RuntimeException {

    public ChallengeNotFoundException(String message) {
        super(message);
    }
}