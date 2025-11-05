package miniBlackboard.service;

import miniBlackboard.model.Course;
import miniBlackboard.model.Enrollment;
import miniBlackboard.model.User;
import miniBlackboard.repo.CourseRepo;
import miniBlackboard.repo.EnrollmentRepo;
import miniBlackboard.repo.UserRepo;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class ReportService {
    private final CourseRepo courses;
    private final EnrollmentRepo enrollments;
    private final UserRepo users;
    private final GradingService grading;

    public ReportService(CourseRepo courses, EnrollmentRepo enrollments, UserRepo users, GradingService grading) {
        this.courses = courses;
        this.enrollments = enrollments;
        this.users = users;
        this.grading = grading;
    }

    // Export class roster with current final % per student
    public File exportCourseRoster(String courseId, File outDir) throws IOException {
        Course c = courses.findById(courseId);
        if (c == null) throw new IllegalArgumentException("No such course: " + courseId);
        if (outDir != null) outDir.mkdirs();
        File f = new File(outDir, c.getCode() + "-roster.txt");

        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8))) {
            pw.printf("Roster for %s - %s%n", c.getCode(), c.getTitle());
            pw.println("ID\tName\tEmail\tFinal%");
            List<Enrollment> ros = enrollments.findByCourse(courseId);
            for (Enrollment e : ros) {
                User u = users.findById(e.getStudentId());
                double pct = grading.finalPercentage(courseId, e.getStudentId());
                pw.printf("%s\t%s\t%s\t%.2f%%%n",
                        e.getStudentId(),
                        u == null ? "(unknown)" : u.getName(),
                        u == null ? "" : u.getEmail(),
                        pct);
            }
        }
        return f;
    }

    // Export student transcript (all courses with final %)
    public File exportStudentTranscript(String studentId, File outDir) throws IOException {
        if (outDir != null) outDir.mkdirs();
        File f = new File(outDir, studentId + "-transcript.txt");

        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8))) {
            pw.printf("Transcript for %s%n", studentId);
            pw.println("Course\tTitle\tFinal%");
            for (Enrollment e : enrollments.findByStudent(studentId)) {
                Course c = courses.findById(e.getCourseId());
                if (c == null) continue;
                double pct = grading.finalPercentage(c.getId(), studentId);
                pw.printf("%s\t%s\t%.2f%%%n", c.getCode(), c.getTitle(), pct);
            }
        }
        return f;
    }
}
