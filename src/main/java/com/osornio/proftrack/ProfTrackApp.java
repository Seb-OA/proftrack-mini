package com.osornio.proftrack;

import com.osornio.proftrack.model.Challenge;
import com.osornio.proftrack.model.Submission;
import com.osornio.proftrack.repository.InMemoryChallengeRepository;
import com.osornio.proftrack.repository.InMemorySubmissionRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ProfTrackApp {

    public static void main(String[] args) {
        System.out.println("ProfTrack Mini - Academic Challenges Manager");
        System.out.println("This is just a placeholder. The real menu will come later.");

        InMemoryChallengeRepository challengeRepo = new InMemoryChallengeRepository();
        InMemorySubmissionRepository submissionRepo = new InMemorySubmissionRepository();

        Challenge challenge = new Challenge(
                "c1",
                "Arrays 101",
                "Write a function that reverses an array.",
                LocalDate.now()
        );

        challengeRepo.save(challenge);

        Submission submission = new Submission(
                "s1",
                "c1",
                "student1",
                "https://example.com/my-solution",
                LocalDateTime.now()
        );

        submissionRepo.save(submission);

        System.out.println("Challenges in repo: " + challengeRepo.findAll().size());
        System.out.println("Submissions for c1: " + submissionRepo.findByChallengeId("c1").size());
    }
}