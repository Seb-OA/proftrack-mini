package com.osornio.proftrack.service;

import com.osornio.proftrack.model.Challenge;
import com.osornio.proftrack.repository.ChallengeRepository;
import com.osornio.proftrack.repository.InMemoryChallengeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ChallengeService.
 */
@DisplayName("ChallengeService Tests")
class ChallengeServiceTest {

    private ChallengeService challengeService;
    private ChallengeRepository challengeRepository;

    @BeforeEach
    void setUp() {
        challengeRepository = new InMemoryChallengeRepository();
        challengeService = new ChallengeService(challengeRepository);
    }

    @Test
    @DisplayName("Create challenge with valid data")
    void createChallenge_validData_succeeds() {
        Challenge challenge = challengeService.createChallenge(
                "c1",
                "Intro to Arrays",
                "Implement a function that reverses an array.",
                LocalDate.now(),
                List.of("arrays", "beginner")
        );

        assertNotNull(challenge);
        assertEquals("c1", challenge.getId());
        assertEquals("Intro to Arrays", challenge.getTitle());
        assertEquals("Implement a function that reverses an array.", challenge.getStatement());
        assertTrue(challengeRepository.existsById("c1"));
    }

    @Test
    @DisplayName("Create challenge fails when title is blank")
    void createChallenge_blankTitle_throwsException() {
        assertThrows(IllegalArgumentException.class, () ->
                challengeService.createChallenge(
                        "c2",
                        "  ",
                        "Some statement",
                        LocalDate.now(),
                        List.of("tag")
                )
        );
    }

    @Test
    @DisplayName("Create challenge fails for duplicate id")
    void createChallenge_duplicateId_throwsException() {
        // first creation
        challengeService.createChallenge(
                "c1",
                "First title",
                "First statement",
                LocalDate.now(),
                List.of("tag1")
        );

        // second with same id should fail
        assertThrows(IllegalArgumentException.class, () ->
                challengeService.createChallenge(
                        "c1",
                        "Other title",
                        "Other statement",
                        LocalDate.now(),
                        List.of("tag2")
                )
        );
    }

    @Test
    @DisplayName("Get challenge by id returns existing challenge")
    void getChallengeById_existing_returnsChallenge() {
        challengeService.createChallenge(
                "c1",
                "Arrays 101",
                "Reverse an array.",
                LocalDate.now(),
                List.of("arrays")
        );

        Challenge found = challengeService.getChallengeById("c1");

        assertNotNull(found);
        assertEquals("c1", found.getId());
        assertEquals("Arrays 101", found.getTitle());
    }

    @Test
    @DisplayName("Get challenge by id throws when not found")
    void getChallengeById_missing_throwsChallengeNotFoundException() {
        assertThrows(ChallengeNotFoundException.class, () ->
                challengeService.getChallengeById("does-not-exist")
        );
    }

    @Test
    @DisplayName("Update challenge updates selected fields only")
    void updateChallenge_updatesFields() {
        challengeService.createChallenge(
                "c1",
                "Old title",
                "Old statement",
                LocalDate.of(2025, 1, 1),
                List.of("old")
        );

        Challenge updated = challengeService.updateChallenge(
                "c1",
                "New title",
                "New statement",
                LocalDate.of(2025, 2, 1),
                List.of("java", "oop")
        );

        assertEquals("New title", updated.getTitle());
        assertEquals("New statement", updated.getStatement());
        assertEquals(LocalDate.of(2025, 2, 1), updated.getDueDate());
        assertEquals(2, updated.getTags().size());
        assertTrue(updated.getTags().contains("java"));
        assertTrue(updated.getTags().contains("oop"));
    }

    @Test
    @DisplayName("Update challenge throws when id does not exist")
    void updateChallenge_missing_throwsChallengeNotFoundException() {
        assertThrows(ChallengeNotFoundException.class, () ->
                challengeService.updateChallenge(
                        "unknown",
                        "Title",
                        "Statement",
                        LocalDate.now(),
                        List.of("tag")
                )
        );
    }
}