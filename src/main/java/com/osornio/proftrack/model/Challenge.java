package com.osornio.proftrack.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a programming challenge created by an instructor.
 */
public class Challenge {

    private final String id;
    private String title;
    private String statement;
    private LocalDate dueDate;
    private final List<String> tags = new ArrayList<>();

    public Challenge(String id, String title, String statement, LocalDate dueDate, List<String> tags) {
        this.id = id;
        this.title = title;
        this.statement = statement;
        this.dueDate = dueDate;
        if (tags != null) {
            this.tags.addAll(tags);
        }
    }

    // Constructor de conveniencia sin tags
    public Challenge(String id, String title, String statement, LocalDate dueDate) {
        this(id, title, statement, dueDate, null);
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getStatement() {
        return statement;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    /**
     * Tags are returned as an unmodifiable list to avoid external code
     * changing the internal list directly.
     */
    public List<String> getTags() {
        return Collections.unmodifiableList(tags);
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setStatement(String statement) {
        this.statement = statement;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public void addTag(String tag) {
        if (tag != null && !tag.isBlank()) {
            this.tags.add(tag.trim());
        }
    }

    public void setTags(List<String> newTags) {
        this.tags.clear();
        if (newTags != null) {
            for (String tag : newTags) {
                if (tag != null && !tag.isBlank()) {
                    this.tags.add(tag.trim());
                }
            }
        }
    }

    @Override
    public String toString() {
        return "Challenge{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", dueDate=" + dueDate +
                ", tags=" + tags +
                '}';
    }
}