package miniBlackboard.repo;

import miniBlackboard.model.Course;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class FileCourseRepo implements CourseRepo {
    private final File file;
    private final Map<String, Course> byId = new HashMap<>();
    private final Map<String, String> codeToId = new HashMap<>();

    public FileCourseRepo(File file) {
        this.file = file;
        if (file.getParentFile() != null) file.getParentFile().mkdirs();
        load();
    }

    public synchronized Course findById(String id) {
        return byId.get(id);
    }

    public synchronized Course findByCode(String code) {
        if (code == null) return null;
        String k = key(code);
        String id = codeToId.get(k);
        return id == null ? null : byId.get(id);
    }

    public synchronized List<Course> findAll() {
        return new ArrayList<>(byId.values());
    }

    public synchronized void save(Course c) {
        Objects.requireNonNull(c, "Course");
        String key = key(c.getCode());
        String existing = codeToId.get(key);
        if (existing != null && !existing.equals(c.getId())) {
            throw new IllegalArgumentException("Course code already in use: " + c.getCode());
        }
        byId.put(c.getId(), c);
        codeToId.put(key, c.getId());
        flush();
    }

    public synchronized boolean deleteById(String id) {
        Course removed = byId.remove(id);
        if (removed != null) {
            codeToId.remove(key(removed.getCode()));
            flush();
            return true;
        }
        return false;
    }

    private void load() {
        if (!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#")) continue;
                String[] p = line.split(",", -1);
                if (p.length != 6) throw new IllegalStateException("Bad course row: " + line);
                Course c = new Course(p[0], p[1], p[2], p[3], emptyToNull(p[4]), p[5]);
                byId.put(c.getId(), c);
                codeToId.put(key(c.getCode()), c.getId());
            }
        }
            catch(IOException e){
                throw new IllegalStateException("Failed to load courses " + file, e);
            }
        }
        private void flush() {
            try (PrintWriter pw = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(file, false), StandardCharsets.UTF_8))) {

            pw.println("# id,code,title,description,teacherId,maxSeats");
            for (Course c : byId.values()) {
                pw.printf("%s,%s,%s,%s,%s,%d%n",
                        esc(c.getId()),
                        esc(c.getCode()),
                        esc(c.getTitle()),
                        esc(c.getDescription()),
                        esc(nullToEmpty(c.getTeacherId())),
                        c.getMaxStudents()       // make sure your Course has this getter
                );
            }
            } catch (IOException e) {
                throw new IllegalStateException("Failed to save courses: " + file, e);
            }
        }

    private static String key(String code) {
        return code.trim().toUpperCase(Locale.ROOT);
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace(",", " ");
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    private static String emptyToNull(String s) {
        return (s == null || s.isBlank()) ? null : s; }
}


