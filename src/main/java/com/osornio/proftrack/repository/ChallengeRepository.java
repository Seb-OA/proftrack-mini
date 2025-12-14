package com.osornio.proftrack.repository;

import com.osornio.proftrack.model.Challenge;

import java.util.List;

/**
 * Repository abstraction for storing and retrieving Challenge objects.
 *
 * For this project we will have an in-memory implementation,
 * but the interface helps to keep business logic decoupled.
 */
public interface ChallengeRepository {

    /**
     * Save or update a challenge.
     * If a challenge with the same id already exists, it will be replaced.
     */
    Challenge save(Challenge challenge);

    /**
     * Find a challenge by its id.
     * Returns null if there is no challenge with that id.
     */
    Challenge findById(String id);

    /**
     * Returns all challenges.
     */
    List<Challenge> findAll();

    /**
     * Check if a challenge with the given id exists.
     */
    boolean existsById(String id);
}