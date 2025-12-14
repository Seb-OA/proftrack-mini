package com.osornio.proftrack.repository;

import com.osornio.proftrack.model.Challenge;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Simple in-memory implementation of ChallengeRepository
 * using a HashMap keyed by challenge id.
 */
public class InMemoryChallengeRepository implements ChallengeRepository {

    private final Map<String, Challenge> storage = new HashMap<>();

    @Override
    public Challenge save(Challenge challenge) {
        if (challenge == null || challenge.getId() == null) {
            throw new IllegalArgumentException("Challenge and challenge id must not be null");
        }
        storage.put(challenge.getId(), challenge);
        return challenge;
    }

    @Override
    public Challenge findById(String id) {
        if (id == null) {
            return null;
        }
        return storage.get(id);
    }

    @Override
    public List<Challenge> findAll() {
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