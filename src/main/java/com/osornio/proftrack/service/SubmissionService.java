package com.osornio.proftrack.service;

import com.osornio.proftrack.model.Submission;
import com.osornio.proftrack.model.SubmissionStatus;
import com.osornio.proftrack.repository.ChallengeRepository;
import com.osornio.proftrack.repository.SubmissionRepository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Business logic for managing student submissions.
 */
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final ChallengeRepository challengeRepository;

    public SubmissionService(SubmissionRepository submissionRepository,
                             ChallengeRepository challengeRepository) {
        this.submissionRepository = submissionRepository;
        this.challengeRepository = challengeRepository;
    }

    /**
     * Registers a new submission for a challenge.
     *
     * Rules:
     * - id, challengeId, studentId, urlOrText must not be null or blank
     * - challengeId must exist
     * - submission id must be unique
     */
    public Submission registerSubmission(String id,
                                         String challengeId,
                                         String studentId,
                                         String urlOrText) {

        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Submission id must not be blank");
        }
        if (challengeId == null || challengeId.isBlank()) {
            throw new IllegalArgumentException("challengeId must not be blank");
        }
        if (studentId == null || studentId.isBlank()) {
            throw new IllegalArgumentException("studentId must not be blank");
        }
        if (urlOrText == null || urlOrText.isBlank()) {
            throw new IllegalArgumentException("Submission content (URL or text) must not be blank");
        }

        if (!challengeRepository.existsById(challengeId)) {
            throw new ChallengeNotFoundException("Challenge not found with id: " + challengeId);
        }

        if (submissionRepository.existsById(id)) {
            throw new IllegalArgumentException("A submission with id '" + id + "' already exists");
        }

        Submission submission = new Submission(
                id,
                challengeId,
                studentId,
                urlOrText,
                LocalDateTime.now()
        );

        return submissionRepository.save(submission);
    }

    /**
     * Updates the review status, grade, and comments of a submission.
     *
     * Rules:
     * - submission must exist
     * - status must not be null
     * - grade is optional, but if present must be between 0 and 100
     */
    public Submission reviewSubmission(String submissionId,
                                       SubmissionStatus newStatus,
                                       Integer grade,
                                       String reviewerComments) {

        Submission existing = submissionRepository.findById(submissionId);
        if (existing == null) {
            throw new SubmissionNotFoundException("Submission not found with id: " + submissionId);
        }

        if (newStatus == null) {
            throw new IllegalArgumentException("Submission status must not be null");
        }

        if (grade != null) {
            if (grade < 0 || grade > 100) {
                throw new IllegalArgumentException("Grade must be between 0 and 100");
            }
        }

        existing.setStatus(newStatus);
        existing.setGrade(grade);
        existing.setReviewerComments(reviewerComments);

        return submissionRepository.save(existing);
    }

    public Submission getSubmissionById(String id) {
        Submission submission = submissionRepository.findById(id);
        if (submission == null) {
            throw new SubmissionNotFoundException("Submission not found with id: " + id);
        }
        return submission;
    }

    public List<Submission> getSubmissionsByChallenge(String challengeId) {
        return submissionRepository.findByChallengeId(challengeId);
    }

    public List<Submission> getSubmissionsByStudent(String studentId) {
        return submissionRepository.findByStudentId(studentId);
    }

    public List<Submission> getAllSubmissions() {
        return submissionRepository.findAll();
    }
}