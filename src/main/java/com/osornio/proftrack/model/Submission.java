package com.osornio.proftrack.model;

import java.time.LocalDateTime;

/**
 * Represents a student's submission for a given challenge.
 */
public class Submission {

    private final String id;
    private final String challengeId;
    private final String studentId;

    private String urlOrText;
    private SubmissionStatus status;
    private Integer grade; // null means "not graded yet"
    private String reviewerComments;
    private final LocalDateTime createdAt;

    public Submission(String id,
                      String challengeId,
                      String studentId,
                      String urlOrText,
                      LocalDateTime createdAt) {
        this.id = id;
        this.challengeId = challengeId;
        this.studentId = studentId;
        this.urlOrText = urlOrText;
        this.createdAt = createdAt;
        this.status = SubmissionStatus.SUBMITTED;
        this.grade = null;
        this.reviewerComments = null;
    }

    // Getters

    public String getId() {
        return id;
    }

    public String getChallengeId() {
        return challengeId;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getUrlOrText() {
        return urlOrText;
    }

    public SubmissionStatus getStatus() {
        return status;
    }

    public Integer getGrade() {
        return grade;
    }

    public String getReviewerComments() {
        return reviewerComments;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Setters para los campos que sí cambian

    public void setUrlOrText(String urlOrText) {
        this.urlOrText = urlOrText;
    }

    public void setStatus(SubmissionStatus status) {
        this.status = status;
    }

    public void setGrade(Integer grade) {
        this.grade = grade;
    }

    public void setReviewerComments(String reviewerComments) {
        this.reviewerComments = reviewerComments;
    }

    @Override
    public String toString() {
        return "Submission{" +
                "id='" + id + '\'' +
                ", challengeId='" + challengeId + '\'' +
                ", studentId='" + studentId + '\'' +
                ", status=" + status +
                ", grade=" + grade +
                ", createdAt=" + createdAt +
                '}';
    }
}