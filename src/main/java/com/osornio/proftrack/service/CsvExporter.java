package com.osornio.proftrack.service;

import com.osornio.proftrack.model.Submission;

import java.util.List;
import java.util.stream.Collectors;

public class CsvExporter {

    /**
     * Export submissions as a simple CSV string.
     * Header: submissionId,challengeId,studentId,status,grade
     */
    public String export(List<Submission> submissions) {
        String header = "submissionId,challengeId,studentId,status,grade";

        String body = submissions.stream()
                .map(this::toCsvRow)
                .collect(Collectors.joining("\n"));

        // If there are no submissions, just return header
        if (body.isEmpty()) {
            return header + "\n";
        }

        return header + "\n" + body + "\n";
    }

    private String toCsvRow(Submission s) {
        // 🔴 IMPORTANTE:
        // Si tu Submission es un "record", quizá usas s.id(), s.challengeId(), etc.
        // Si es una clase normal, usas s.getId(), s.getChallengeId(), etc.
        // Te dejo las dos versiones comentadas abajo.

        // 👉 Usa ESTA versión si Submission tiene getters:
        String id = safe(s.getId());
        String challengeId = safe(s.getChallengeId());
        String studentId = safe(s.getStudentId());
        String status = s.getStatus() == null ? "" : s.getStatus().name();
        String grade = s.getGrade() == null ? "" : s.getGrade().toString();

        // 👉 Usa ESTA versión EN CAMBIO si Submission es un record:
        // String id = safe(s.id());
        // String challengeId = safe(s.challengeId());
        // String studentId = safe(s.studentId());
        // String status = s.status() == null ? "" : s.status().name();
        // String grade = s.grade() == null ? "" : s.grade().toString();

        return String.join(",",
                id,
                challengeId,
                studentId,
                status,
                grade
        );
    }

    private String safe(String value) {
        if (value == null) return "";
        // avoid breaking CSV with commas in text
        return value.replace(",", " ");
    }
}