package com.osornio.proftrack;

import com.osornio.proftrack.model.Challenge;
import com.osornio.proftrack.model.Submission;
import com.osornio.proftrack.model.SubmissionStatus;
import com.osornio.proftrack.repository.ChallengeRepository;
import com.osornio.proftrack.repository.InMemoryChallengeRepository;
import com.osornio.proftrack.repository.InMemorySubmissionRepository;
import com.osornio.proftrack.repository.SubmissionRepository;
import com.osornio.proftrack.service.ChallengeService;
import com.osornio.proftrack.service.CsvExporter;
import com.osornio.proftrack.service.SubmissionService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class ProfTrackMiniApp {

    private final ChallengeRepository challengeRepository =
            new InMemoryChallengeRepository();
    private final SubmissionRepository submissionRepository =
            new InMemorySubmissionRepository();

    private final ChallengeService challengeService =
            new ChallengeService(challengeRepository);
    private final SubmissionService submissionService =
            new SubmissionService(submissionRepository, challengeRepository);

    private final CsvExporter csvExporter = new CsvExporter();

    private final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        new ProfTrackMiniApp().run();
    }

    private void run() {
        System.out.println("====================================");
        System.out.println(" ProfTrack Mini - Console Prototype ");
        System.out.println("====================================");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> createChallengeInteractive();
                    case "2" -> listChallenges();
                    case "3" -> registerSubmissionInteractive();
                    case "4" -> reviewSubmissionInteractive();
                    case "5" -> listSubmissionsByChallenge();
                    case "6" -> listSubmissionsByStudent();
                    case "7" -> exportSubmissionsToCsv();
                    case "0" -> {
                        running = false;
                        System.out.println("Goodbye!");
                    }
                    default -> System.out.println("Unknown option. Please try again.");
                }
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
            System.out.println();
        }
    }

    private void printMenu() {
        System.out.println("--------- Main Menu ---------");
        System.out.println("1) Create challenge");
        System.out.println("2) List challenges");
        System.out.println("3) Register submission");
        System.out.println("4) Review submission");
        System.out.println("5) List submissions by challenge");
        System.out.println("6) List submissions by student");
        System.out.println("7) Export submissions to CSV");
        System.out.println("0) Exit");
        System.out.print("Select an option: ");
    }

    // ---------- 1) Create challenge ----------
    private void createChallengeInteractive() {
        System.out.println("== Create Challenge ==");

        System.out.print("Challenge ID: ");
        String id = scanner.nextLine().trim();

        System.out.print("Title: ");
        String title = scanner.nextLine().trim();

        System.out.print("Statement: ");
        String statement = scanner.nextLine().trim();

        System.out.print("Tags (comma-separated, e.g. arrays, loops): ");
        String tagsRaw = scanner.nextLine().trim();
        List<String> tags = tagsRaw.isEmpty()
                ? List.of()
                : List.of(tagsRaw.split("\\s*,\\s*"));

        System.out.print("Due date (YYYY-MM-DD): ");
        String dueRaw = scanner.nextLine().trim();
        LocalDate dueDate;
        try {
            dueDate = LocalDate.parse(dueRaw);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format. Use YYYY-MM-DD.");
        }

        // ⚠️ IMPORTANTE: usa el mismo orden de parámetros que tu ChallengeService
        // Si tu método es (id, title, statement, dueDate, tags), deja esto así:
        challengeService.createChallenge(id, title, statement, dueDate, tags);

        System.out.println("✅ Challenge created successfully.");
    }

    // ---------- 2) List challenges ----------
    private void listChallenges() {
        System.out.println("== Challenges ==");
        List<Challenge> challenges = challengeService.listChallenges();
        if (challenges.isEmpty()) {
            System.out.println("(no challenges yet)");
            return;
        }
        for (Challenge ch : challenges) {
            System.out.printf("- [%s] %s (due %s)%n",
                    ch.getId(), ch.getTitle(), ch.getDueDate());
        }
    }

    // ---------- 3) Register submission ----------
    private void registerSubmissionInteractive() {
        System.out.println("== Register Submission ==");

        System.out.print("Submission ID: ");
        String id = scanner.nextLine().trim();

        System.out.print("Challenge ID: ");
        String challengeId = scanner.nextLine().trim();

        System.out.print("Student ID: ");
        String studentId = scanner.nextLine().trim();

        System.out.print("URL or text (solution): ");
        String urlOrText = scanner.nextLine().trim();

        submissionService.registerSubmission(id, challengeId, studentId, urlOrText);

        System.out.println("✅ Submission registered with status SUBMITTED.");
    }

    // ---------- 4) Review submission ----------
    private void reviewSubmissionInteractive() {
        System.out.println("== Review Submission ==");

        System.out.print("Submission ID: ");
        String submissionId = scanner.nextLine().trim();

        System.out.print("Status (SUBMITTED/REVIEWED): ");
        String statusRaw = scanner.nextLine().trim().toUpperCase();
        SubmissionStatus status;
        try {
            status = SubmissionStatus.valueOf(statusRaw);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Status must be SUBMITTED or REVIEWED.");
        }

        System.out.print("Numeric grade (0-100 or blank to skip): ");
        String gradeRaw = scanner.nextLine().trim();
        Integer grade = null;
        if (!gradeRaw.isEmpty()) {
            try {
                grade = Integer.parseInt(gradeRaw);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Grade must be an integer from 0 to 100.");
            }
        }

        System.out.print("Comments (optional): ");
        String comments = scanner.nextLine().trim();
        if (comments.isEmpty()) {
            comments = null;
        }

        submissionService.reviewSubmission(submissionId, status, grade, comments);

        System.out.println("✅ Submission reviewed/updated.");
    }

    // ---------- 5) List submissions by challenge ----------
    private void listSubmissionsByChallenge() {
        System.out.println("== Submissions by Challenge ==");
        System.out.print("Challenge ID: ");
        String challengeId = scanner.nextLine().trim();

        List<Submission> subs = submissionService.getSubmissionsByChallenge(challengeId);
        if (subs.isEmpty()) {
            System.out.println("(no submissions for this challenge)");
            return;
        }
        for (Submission s : subs) {
            System.out.printf("- [%s] student=%s status=%s grade=%s%n",
                    s.getId(), s.getStudentId(), s.getStatus(),
                    s.getGrade() == null ? "-" : s.getGrade());
        }
    }

    // ---------- 6) List submissions by student ----------
    private void listSubmissionsByStudent() {
        System.out.println("== Submissions by Student ==");
        System.out.print("Student ID: ");
        String studentId = scanner.nextLine().trim();

        List<Submission> subs = submissionService.getSubmissionsByStudent(studentId);
        if (subs.isEmpty()) {
            System.out.println("(no submissions for this student)");
            return;
        }
        for (Submission s : subs) {
            System.out.printf("- [%s] challenge=%s status=%s grade=%s%n",
                    s.getId(), s.getChallengeId(), s.getStatus(),
                    s.getGrade() == null ? "-" : s.getGrade());
        }
    }

    // ---------- 7) Export CSV ----------
    private void exportSubmissionsToCsv() {
        System.out.println("== Export Submissions to CSV ==");

        List<Submission> allSubs = submissionService.getAllSubmissions();
        if (allSubs.isEmpty()) {
            System.out.println("No submissions to export.");
            return;
        }

        String csv = csvExporter.export(allSubs);

        try {
            Path out = Path.of("submissions_summary.csv");
            Files.writeString(out, csv);
            System.out.println("✅ Exported to " + out.toAbsolutePath());
        } catch (Exception e) {
            System.out.println("Failed to write CSV file: " + e.getMessage());
        }
    }
}