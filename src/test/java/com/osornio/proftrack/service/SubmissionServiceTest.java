package com.osornio.proftrack.service;

import com.osornio.proftrack.model.Challenge;
import com.osornio.proftrack.model.Submission;
import com.osornio.proftrack.model.SubmissionStatus;
import com.osornio.proftrack.repository.ChallengeRepository;
import com.osornio.proftrack.repository.InMemoryChallengeRepository;
import com.osornio.proftrack.repository.InMemorySubmissionRepository;
import com.osornio.proftrack.repository.SubmissionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for SubmissionService.
 */
@DisplayName("SubmissionService Tests")
class SubmissionServiceTest {

    private SubmissionService submissionService;
    private SubmissionRepository submissionRepository;
    private ChallengeRepository challengeRepository;

    @BeforeEach
    void setUp() {
        submissionRepository = new InMemorySubmissionRepository();
        challengeRepository = new InMemoryChallengeRepository();

        // Seed one challenge so submissions can reference it
        Challenge challenge = new Challenge(
                "c1",
                "Arrays 101",
                "Reverse an array.",
                LocalDate.now()
        );
        challengeRepository.save(challenge);

        submissionService = new SubmissionService(submissionRepository, challengeRepository);
    }

    @Test
    @DisplayName("Register submission with valid data")
    void registerSubmission_validData_succeeds() {
        Submission submission = submissionService.registerSubmission(
                "s1",
                "c1",
                "student1",
                "https://github.com/student1/arrays"
        );

        assertNotNull(submission);
        assertEquals("s1", submission.getId());
        assertEquals("c1", submission.getChallengeId());
        assertEquals("student1", submission.getStudentId());
        assertEquals("https://github.com/student1/arrays", submission.getUrlOrText());
        assertNotNull(submission.getCreatedAt());
    }

    @Test
    @DisplayName("Register submission fails when challenge does not exist")
    void registerSubmission_missingChallenge_throwsChallengeNotFound() {
        assertThrows(ChallengeNotFoundException.class, () ->
                submissionService.registerSubmission(
                        "s2",
                        "unknown-challenge",
                        "student1",
                        "code"
                )
        );
    }

    @Test
    @DisplayName("Register submission fails for blank studentId")
    void registerSubmission_blankStudentId_throwsException() {
        assertThrows(IllegalArgumentException.class, () ->
                submissionService.registerSubmission(
                        "s3",
                        "c1",
                        "   ",
                        "code"
                )
        );
    }

    @Test
    @DisplayName("Register submission fails for duplicate submission id")
    void registerSubmission_duplicateId_throwsException() {
        submissionService.registerSubmission(
                "s1",
                "c1",
                "student1",
                "solution 1"
        );

        assertThrows(IllegalArgumentException.class, () ->
                submissionService.registerSubmission(
                        "s1",
                        "c1",
                        "student2",
                        "solution 2"
                )
        );
    }

    @Test
    @DisplayName("Review submission updates status, grade and comments")
    void reviewSubmission_updatesFields() {
        submissionService.registerSubmission(
                "s1",
                "c1",
                "student1",
                "solution code"
        );

        Submission reviewed = submissionService.reviewSubmission(
                "s1",
                SubmissionStatus.REVIEWED,
                95,
                "Good job, just missing some edge cases."
        );

        assertEquals(SubmissionStatus.REVIEWED, reviewed.getStatus());
        assertEquals(95, reviewed.getGrade());
        assertEquals("Good job, just missing some edge cases.", reviewed.getReviewerComments());
    }

    @Test
    @DisplayName("Review submission fails for grade out of range")
    void reviewSubmission_gradeOutOfRange_throwsException() {
        submissionService.registerSubmission(
                "s1",
                "c1",
                "student1",
                "solution code"
        );

        assertThrows(IllegalArgumentException.class, () ->
                submissionService.reviewSubmission(
                        "s1",
                        SubmissionStatus.REVIEWED,
                        120,
                        "Invalid grade"
                )
        );
    }

    @Test
    @DisplayName("Review submission fails when submission does not exist")
    void reviewSubmission_missingSubmission_throwsSubmissionNotFound() {
        assertThrows(SubmissionNotFoundException.class, () ->
                submissionService.reviewSubmission(
                        "no-such-id",
                        SubmissionStatus.REVIEWED,
                        80,
                        "Comment"
                )
        );
    }

    @Test
    @DisplayName("Get submissions by challenge returns only related submissions")
    void getSubmissionsByChallenge_filtersCorrectly() {
        submissionService.registerSubmission("s1", "c1", "student1", "sol 1");
        submissionService.registerSubmission("s2", "c1", "student2", "sol 2");

        // crear otro reto para asegurar filtro
        Challenge other = new Challenge(
                "c2",
                "Recursion",
                "Factorial recursive.",
                LocalDate.now()
        );
        challengeRepository.save(other);

        submissionService.registerSubmission("s3", "c2", "student1", "sol 3");

        List<Submission> forC1 = submissionService.getSubmissionsByChallenge("c1");
        assertEquals(2, forC1.size());
        assertTrue(forC1.stream().allMatch(s -> "c1".equals(s.getChallengeId())));
    }
}