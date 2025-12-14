package com.osornio.proftrack.repository;

import com.osornio.proftrack.model.Submission;

import java.util.List;

/**
 * Repository abstraction for storing and retrieving Submission objects.
 */
public interface SubmissionRepository {

    /**
     * Save or update a submission.
     * If a submission with the same id already exists, it will be replaced.
     */
    Submission save(Submission submission);

    /**
     * Find a submission by its id.
     * Returns null if not found.
     */
    Submission findById(String id);

    /**
     * Return all submissions for a given challenge.
     */
    List<Submission> findByChallengeId(String challengeId);

    /**
     * Return all submissions for a given student.
     */
    List<Submission> findByStudentId(String studentId);

    /**
     * Return all submissions.
     */
    List<Submission> findAll();

    /**
     * Check if a submission with the given id exists.
     */
    boolean existsById(String id);
}