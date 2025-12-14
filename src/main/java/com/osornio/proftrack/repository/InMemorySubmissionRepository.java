package com.osornio.proftrack.repository;

import com.osornio.proftrack.model.Submission;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * In-memory implementation of SubmissionRepository.
 */
public class InMemorySubmissionRepository implements SubmissionRepository {

    private final Map<String, Submission> storage = new HashMap<>();

    @Override
    public Submission save(Submission submission) {
        if (submission == null || submission.getId() == null) {
            throw new IllegalArgumentException("Submission and submission id must not be null");
        }
        storage.put(submission.getId(), submission);
        return submission;
    }

    @Override
    public Submission findById(String id) {
        if (id == null) {
            return null;
        }
        return storage.get(id);
    }

    @Override
    public List<Submission> findByChallengeId(String challengeId) {
        List<Submission> result = new ArrayList<>();
        if (challengeId == null) {
            return result;
        }
        for (Submission submission : storage.values()) {
            if (challengeId.equals(submission.getChallengeId())) {
                result.add(submission);
            }
        }
        return result;
    }

    @Override
    public List<Submission> findByStudentId(String studentId) {
        List<Submission> result = new ArrayList<>();
        if (studentId == null) {
            return result;
        }
        for (Submission submission : storage.values()) {
            if (studentId.equals(submission.getStudentId())) {
                result.add(submission);
            }
        }
        return result;
    }

    @Override
    public List<Submission> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public boolean existsById(String id) {
        if (id == null) {
            return false;
        }
        return storage.containsKey(id);
    }
}