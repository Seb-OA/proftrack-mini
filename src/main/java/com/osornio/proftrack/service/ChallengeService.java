package com.osornio.proftrack.service;

import com.osornio.proftrack.model.Challenge;
import com.osornio.proftrack.repository.ChallengeRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Business logic for managing programming challenges.
 */
public class ChallengeService {

    private final ChallengeRepository challengeRepository;

    public ChallengeService(ChallengeRepository challengeRepository) {
        this.challengeRepository = challengeRepository;
    }

    /**
     * Creates a new challenge after validating the input.
     *
     * Rules:
     * - id, title and statement must not be null or blank
     * - id must be unique (no duplicates)
     */
    public Challenge createChallenge(String id,
                                     String title,
                                     String statement,
                                     LocalDate dueDate,
                                     List<String> tags) {

        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Challenge id must not be blank");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Challenge title must not be blank");
        }
        if (statement == null || statement.isBlank()) {
            throw new IllegalArgumentException("Challenge statement must not be blank");
        }

        if (challengeRepository.existsById(id)) {
            throw new IllegalArgumentException("A challenge with id '" + id + "' already exists");
        }

        Challenge challenge = new Challenge(id, title, statement, dueDate, tags);
        return challengeRepository.save(challenge);
    }

    /**
     * Updates basic fields of an existing challenge.
     *
     * If the challenge is not found, throws ChallengeNotFoundException.
     */
    public Challenge updateChallenge(String id,
                                     String newTitle,
                                     String newStatement,
                                     LocalDate newDueDate,
                                     List<String> newTags) {

        Challenge existing = challengeRepository.findById(id);
        if (existing == null) {
            throw new ChallengeNotFoundException("Challenge not found with id: " + id);
        }

        if (newTitle != null && !newTitle.isBlank()) {
            existing.setTitle(newTitle);
        }

        if (newStatement != null && !newStatement.isBlank()) {
            existing.setStatement(newStatement);
        }

        if (newDueDate != null) {
            existing.setDueDate(newDueDate);
        }

        if (newTags != null) {
            existing.setTags(newTags);
        }

        return challengeRepository.save(existing);
    }

    public Challenge getChallengeById(String id) {
        Challenge challenge = challengeRepository.findById(id);
        if (challenge == null) {
            throw new ChallengeNotFoundException("Challenge not found with id: " + id);
        }
        return challenge;
    }

    /**
     * Returns all challenges in the system.
     * This is used by the console app to list challenges.
     */
    public List<Challenge> getAllChallenges() {
        return challengeRepository.findAll();
    }

    /**
     * Convenience alias used by ProfTrackMiniApp.
     * Internally just delegates to getAllChallenges().
     */
    public List<Challenge> listChallenges() {
        return getAllChallenges();
    }
}