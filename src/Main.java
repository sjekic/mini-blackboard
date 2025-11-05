// src/Main.java  (no package OR use your root package if you prefer)
import miniBlackboard.model.*;
import miniBlackboard.persist.Counters;
import miniBlackboard.repo.*;
import miniBlackboard.service.*;

import java.io.File;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        File dataDir = new File("data");
        dataDir.mkdirs();
        File usersCsv = new File(dataDir, "users.csv");
        File coursesCsv = new File(dataDir, "courses.csv");
        File enrollCsv = new File(dataDir, "enrollments.csv");
        File countersCsv = new File(dataDir, "counters.csv");
        File assignmentsCsv = new File(dataDir, "assignments.csv");
        File gradesCsv = new File(dataDir, "grades.csv");

        UserRepo userRepo = new FileUserRepo(usersCsv);
        CourseRepo courseRepo = new FileCourseRepo(coursesCsv);
        EnrollmentRepo enrRepo = new FileEnrollmentRepo(enrollCsv);
        AssignmentRepo assignmentRepo = new FileAssignmentRepo(assignmentsCsv);
        GradeRepo gradeRepo = new FileGradeRepo(gradesCsv);

        Counters counters = Counters.load(countersCsv);
        UserFactory userFactory = new UserFactory(counters);
        CourseFactory courseFactory = new CourseFactory(counters);
        AssignmentFactory assignmentFactory = new AssignmentFactory(counters);

        AdminService adminSvc = new AdminService(userRepo, userFactory);
        AuthService authSvc = new AuthService(userRepo);
        CourseService courseSvc = new CourseService(courseRepo, enrRepo, courseFactory, userRepo);
        EnrollmentService enrSvc = new EnrollmentService(courseRepo, enrRepo);
        AssignmentService assignmentSvc = new AssignmentService(assignmentRepo, courseRepo, assignmentFactory);
        GradingService gradingSvc = new GradingService(assignmentRepo, enrRepo, gradeRepo);
        ReportService reportSvc = new ReportService(courseRepo, enrRepo, userRepo, gradingSvc);
        File reportsDir = new File(dataDir, "reports");


        // Seed one admin the first time
        if (userRepo.findAll().isEmpty()) {
            adminSvc.createAdmin("Admin User", "admin@uni.edu", "admin123".toCharArray());
            counters.save(countersCsv);
            System.out.println("Seeded admin: admin@uni.edu / admin123");
        }

        try (Scanner sc = new Scanner(System.in)) {
            while (true) {
                System.out.print("\nEmail: ");
                String email = sc.nextLine().trim();
                System.out.print("Password: ");
                char[] pw = sc.nextLine().toCharArray();

                User me = authSvc.login(email, pw);
                if (me == null) {
                    System.out.println("Invalid credentials");
                    continue;
                }

                if (me instanceof Admin) {
                    System.out.println("Welcome, Admin " + me.getId());
                    adminMenu(sc, (Admin) me, adminSvc, courseSvc, enrSvc, userRepo, gradingSvc, reportSvc, counters, countersCsv, reportsDir);
                    continue; // after logout, go back to login prompt

                } else if (me instanceof Teacher) {
                    System.out.println("Welcome, Teacher " + me.getId());
                    teacherMenu(sc, (Teacher) me, courseSvc, enrSvc, assignmentSvc, gradingSvc, gradeRepo, counters, countersCsv);
                    continue;
                } else {
                    System.out.println("Welcome, Student " + me.getId());
                    studentMenu(sc, (Student) me, courseSvc, enrSvc, assignmentSvc, gradingSvc, gradeRepo);
                    continue;
                }
            }
        }
    }

    private static void adminMenu(
            Scanner sc,
            Admin me,
            AdminService adminSvc,
            CourseService courseSvc,
            EnrollmentService enrSvc,
            UserRepo userRepo,
            GradingService gradingSvc,
            ReportService reportSvc,
            miniBlackboard.persist.Counters counters,
            File countersCsv,
            File reportsDir
    ) {
        while (true) {
            System.out.println("""
                    \n[Admin Menu]
                    1) Create Student
                    2) Create Teacher
                    3) Create Course
                    4) Assign Teacher to Course
                    5) Enroll Student in Course
                    6) List Users
                    7) List Courses
                    8) View Course Roster
                    0) Logout
                    """);
            System.out.print("Choice: ");
            String ch = sc.nextLine().trim();

            try {
                switch (ch) {
                    case "1" -> {
                        System.out.print("Name: ");
                        String n = sc.nextLine();
                        System.out.print("Email: ");
                        String e = sc.nextLine();
                        System.out.print("Temp password: ");
                        char[] p = sc.nextLine().toCharArray();
                        var s = adminSvc.createStudent(n, e, p);
                        counters.save(countersCsv);
                        System.out.println("Created student " + s.getId());
                    }
                    case "2" -> {
                        System.out.print("Name: ");
                        String n = sc.nextLine();
                        System.out.print("Email: ");
                        String e = sc.nextLine();
                        System.out.print("Temp password: ");
                        char[] p = sc.nextLine().toCharArray();
                        var t = adminSvc.createTeacher(n, e, p);
                        counters.save(countersCsv);
                        System.out.println("Created teacher " + t.getId());
                    }
                    case "3" -> {
                        System.out.print("Code: ");
                        String code = sc.nextLine();
                        System.out.print("Title: ");
                        String title = sc.nextLine();
                        System.out.print("Desc: ");
                        String desc = sc.nextLine();
                        System.out.print("Max seats: ");
                        int cap = Integer.parseInt(sc.nextLine());
                        var c = courseSvc.createCourse(code, title, desc, null, cap);
                        counters.save(countersCsv);
                        System.out.println("Created course " + c.getId());
                    }
                    case "4" -> {
                        System.out.print("Course ID: ");
                        String cid = sc.nextLine();
                        System.out.print("Teacher ID: ");
                        String tid = sc.nextLine();
                        courseSvc.assignTeacher(cid, tid);
                        System.out.println("Assigned.");
                    }
                    case "5" -> {
                        System.out.print("Course ID: ");
                        String cid = sc.nextLine();
                        System.out.print("Student ID: ");
                        String sid = sc.nextLine();
                        enrSvc.enroll(cid, sid);
                        System.out.println("Enrolled.");
                    }
                    case "6" -> {
                        for (User u : userRepo.findAll())
                            System.out.println(u.getId() + "  " + u.getClass().getSimpleName() + "  " + u.getEmail());
                    }
                    case "7" -> {
                        for (var c : courseSvc.listAll())
                            System.out.println(c.getId() + "  " + c.getCode() + "  " + c.getTitle() + "  teacher=" + c.getTeacherId() + "  cap=" + c.getMaxStudents());
                    }
                    case "8" -> {
                        System.out.println("Course ID: ");
                        String cid = sc.nextLine().trim();
                        var course = courseSvc.findById(cid);
                        if (course == null) {
                            System.out.println("No such course.");
                            break;
                        }
                        var roster = enrSvc.roster(cid);
                        if (roster.isEmpty()) {
                            System.out.println("No students enrolled");
                            break;
                        }
                        System.out.println("Roster for " + course.getCode() + " - " + course.getTitle());
                        for (var e : roster) {
                            var u = userRepo.findById(e.getStudentId());
                            String name = (u == null) ? "(unknown)" : u.getName();
                            String email = (u == null) ? "" : u.getEmail();
                            double pct = 0.0;
                            try {
                                pct = gradingSvc.finalPercentage(cid, e.getStudentId());
                            } catch (Exception ignore) {
                            }
                            System.out.printf("%s %-24s %-28s final=%.2f%%%n", e.getStudentId(), name, email, pct);
                        }
                    }
                    case "9" -> { // Update user (student/teacher)
                        System.out.print("User ID: "); String uid = sc.nextLine().trim();
                        System.out.print("New name (blank=skip): "); String n = sc.nextLine(); if (n.isBlank()) n = null;
                        System.out.print("New email (blank=skip): "); String e = sc.nextLine(); if (e.isBlank()) e = null;
                        System.out.print("Reset password? (blank=no): "); String p = sc.nextLine();
                        char[] pw = p.isBlank() ? null : p.toCharArray();

                        var u = userRepo.findById(uid);
                        if (u == null) { System.out.println("No such user."); break; }
                        if (u instanceof Student) adminSvc.updateStudent(uid, n, e, pw);
                        else if (u instanceof Teacher) adminSvc.updateTeacher(uid, n, e, pw);
                        else System.out.println("Admins aren't updatable here.");
                        System.out.println("Updated.");
                    }

                    case "10" -> { // Delete user
                        System.out.print("User ID: "); String uid = sc.nextLine().trim();
                        boolean ok = adminSvc.deleteUser(uid);
                        System.out.println(ok ? "Deleted." : "No such user.");
                    }

                    case "11" -> { // Update course
                        System.out.print("Course ID: "); String cid = sc.nextLine().trim();
                        System.out.print("New code (blank=skip): "); String code = sc.nextLine(); if (code.isBlank()) code = null;
                        System.out.print("New title (blank=skip): "); String title = sc.nextLine(); if (title.isBlank()) title = null;
                        System.out.print("New desc (blank=skip): "); String desc = sc.nextLine(); if (desc.isBlank()) desc = null;
                        System.out.print("New max seats (blank=skip): "); String cap = sc.nextLine(); Integer capI = cap.isBlank()? null : Integer.parseInt(cap);
                        courseSvc.updateCourse(cid, code, title, desc, capI);
                        System.out.println("Updated.");
                    }

                    case "12" -> { // Delete course
                        System.out.print("Course ID: "); String cid = sc.nextLine().trim();
                        boolean ok = courseSvc.deleteCourse(cid);
                        System.out.println(ok ? "Deleted." : "No such course.");
                    }

                    case "13" -> { // Export roster report
                        System.out.print("Course ID: "); String cid = sc.nextLine().trim();
                        try {
                            File f = reportSvc.exportCourseRoster(cid, reportsDir);
                            System.out.println("Saved: " + f.getAbsolutePath());
                        } catch (Exception ex) {
                            System.out.println("Error: " + ex.getMessage());
                        }
                    }

                    case "14" -> { // Export student transcript
                        System.out.print("Student ID: "); String sid = sc.nextLine().trim();
                        try {
                            File f = reportSvc.exportStudentTranscript(sid, reportsDir);
                            System.out.println("Saved: " + f.getAbsolutePath());
                        } catch (Exception ex) {
                            System.out.println("Error: " + ex.getMessage());
                        }
                    }
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Unknown choice.");
                }
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private static void teacherMenu(
            Scanner sc,
            Teacher me,
            CourseService courseSvc,
            EnrollmentService enrSvc,
            AssignmentService assignmentSvc,
            GradingService gradingSvc,
            GradeRepo gradeRepo,
            Counters counters,
            File countersCsv
    ) {
        while (true) {
            System.out.println("""
                    \n[Teacher Menu]
                    1) My courses
                    2) Create assignment
                    3) List assignments for a course
                    4) View roster for a course
                    5) Set/clear a student score
                    0) Logout
                    """);
            System.out.println("Choice: ");
            String ch = sc.nextLine().trim();
            try {
                switch (ch) {
                    case "1" -> {
                        boolean any = false;
                        for (var c : courseSvc.listAll()) {
                            if (me.getId().equals(c.getTeacherId())) {
                                System.out.println(c.getId() + " " + c.getCode() + " " + c.getTitle());
                                any = true;
                            }
                        }
                        if (!any) System.out.println("No assigned courses");
                    }
                    case "2" -> {
                        System.out.println("Course ID: ");
                        String cid = sc.nextLine().trim();
                        var course = courseSvc.findById(cid);
                        if (course == null) {
                            System.out.println("No such course");
                            break;
                        }
                        if (!me.getId().equals(course.getTeacherId())) {
                            System.out.println("You are not assigned to this course");
                            break;
                        }
                        System.out.println("Title ");
                        String title = sc.nextLine();
                        System.out.println("Description ");
                        String desc = sc.nextLine();
                        System.out.println("Max points: ");
                        int mp = Integer.parseInt(sc.nextLine().trim());
                        System.out.println("Due date (YYYY-MM-DD or blank: ");
                        String due = sc.nextLine();

                        var a = assignmentSvc.create(cid, title, desc, mp, due);
                        try {
                            counters.save(countersCsv);
                        } catch (Exception ignore) {
                        }
                        System.out.println("Created assignment: " + a.getId() + " " + a.getTitle());
                    }
                    case "3" -> {
                        System.out.println("Course ID: ");
                        String cid = sc.nextLine().trim();
                        var course = courseSvc.findById(cid);
                        if (course == null) {
                            System.out.println("No such course");
                            break;
                        }
                        if (!me.getId().equals(course.getTeacherId())) {
                            System.out.println("You are not assigned to this course");
                            break;
                        }
                        var list = assignmentSvc.listByCourse(cid);
                        if (list.isEmpty()) {
                            System.out.println("No assignments yet");
                        } else {
                            for (var a : list) {
                                System.out.println(a.getId() + " " + a.getTitle() + " max=" + a.getMaxPoints() + " due=" + a.getDueDate());
                            }
                        }
                    }
                    case "4" -> {
                        System.out.println("Course ID: ");
                        String cid = sc.nextLine().trim();
                        var course = courseSvc.findById(cid);
                        if (course == null) {
                            System.out.println("No such course");
                            break;
                        }
                        if (!me.getId().equals(course.getTeacherId())) {
                            System.out.println("You are not assigned to this course.");
                            break;
                        }
                        var roster = enrSvc.roster(cid);
                        if (roster.isEmpty()) System.out.println("No students enrolled");
                        for (var e : roster) System.out.println(e.getStudentId());
                    }
                    case "5" -> {
                        System.out.println("Assignment ID: ");
                        String aid = sc.nextLine().trim();
                        var a = assignmentSvc.findById(aid);
                        if (a == null) {
                            System.out.println("No such assignment");
                            break;
                        }
                        var course = courseSvc.findById(a.getCourseId());
                        if (course == null) {
                            System.out.println("No such course");
                            break;
                        }
                        if (!me.getId().equals(course.getTeacherId())) {
                            System.out.println("You are not assigned to this course ");
                            break;
                        }
                        System.out.println("Students enrolled: ");
                        for (var e : enrSvc.roster(course.getId()))
                            System.out.println(" - " + e.getStudentId());
                        System.out.println("Student ID: ");
                        String sid = sc.nextLine().trim();
                        System.out.println("Score (blank to clear): ");
                        String s = sc.nextLine().trim();
                        Integer score = s.isEmpty() ? null : Integer.parseInt(s);
                        gradingSvc.setScore(aid, sid, score);
                        System.out.println("Saved.");
                    }
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Unknown choice.");
                }
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private static void studentMenu(
            Scanner sc,
            Student me,
            CourseService courseSvc,
            EnrollmentService enrSvc,
            AssignmentService assignmentSvc,
            GradingService gradingSvc,
            GradeRepo gradeRepo
    ) {
        while (true) {
            System.out.println("""
                    \n[Student Menu]
                    1) My Courses
                    2) View Assignments & My Scores
                    3) View Final Percentage for a course
                    0) Logout
                    """);
            System.out.println("Choice: ");
            String ch = sc.nextLine().trim();
            try {
                switch (ch) {
                    case "1" -> {
                        var my = enrSvc.myEnrollments(me.getId());
                        if (my.isEmpty()) {
                            System.out.println("You are not enrolled in any course");
                            break;
                        }
                        for (var e : my) {
                            var c = courseSvc.findById(e.getCourseId());
                            if (c != null) System.out.println(c.getId() + " " + c.getCode() + " " + c.getTitle());
                            else System.out.println(e.getCourseId());
                        }
                    }
                    case "2" -> {
                        System.out.println("Course ID: ");
                        String cid = sc.nextLine().trim();
                        boolean enrolled = enrSvc.myEnrollments(me.getId()).stream().anyMatch(e -> e.getCourseId().equals(cid));
                        if (!enrolled) {
                            System.out.println("You are not enrolled in this course.");
                            break;
                        }
                        var list = assignmentSvc.listByCourse(cid);
                        if (list.isEmpty()) {
                            System.out.println("No assignments yet");
                            break;
                        }
                        for (var a : list) {
                            var g = gradeRepo.find(a.getId(), me.getId());
                            String scoreStr = (g == null || g.getScore() == null) ? "-" : String.valueOf(g.getScore());
                            System.out.println(a.getId() + " " + a.getTitle() + " score=" + scoreStr + "/" + a.getMaxPoints() + " due=" + a.getDueDate());
                        }
                    }
                    case "3" -> {
                        System.out.println("Course ID: ");
                        String cid = sc.nextLine().trim();
                        boolean enrolled = enrSvc.myEnrollments(me.getId()).stream().anyMatch(e -> e.getCourseId().equals(cid));
                        if (!enrolled) {
                            System.out.println("You are not enrolled in this course.");
                            break;
                        }
                        double pct = gradingSvc.finalPercentage(cid, me.getId());
                        System.out.printf("Final: %.2f%%%n", pct);
                    }
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Unknown choice.");
                }
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }
}
