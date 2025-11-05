package miniBlackboard.repo;

import miniBlackboard.model.GradeEntry;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class FileGradeRepo implements GradeRepo{
    private final File file;
    private final Map<String, GradeEntry> byPair = new HashMap<>();
    private final Map<String, String> assignmentToCourse = new HashMap<>();
    public FileGradeRepo(File file){
        this.file = file;
        if (file.getParentFile() != null) file.getParentFile().mkdirs();
        load();
    }
    private static String k(String a, String s){
        return a+"|"+s;
    }
    @Override
    public synchronized void save(GradeEntry g) {
        byPair.put(k(g.getAssignmentId(), g.getStudentId()), g);
        flush();
    }
    @Override
    public synchronized boolean delete(String assignmentId, String studentId) {
        boolean ok = byPair.remove(k(assignmentId, studentId)) != null;
        if (ok) flush();
        return ok;
    }
    @Override
    public synchronized GradeEntry find(String assignmentId, String studentId) {
        return byPair.get(k(assignmentId, studentId));
    }
    @Override
    public synchronized List<GradeEntry> findByAssignment(String assignmentId){
        List<GradeEntry> out = new ArrayList<>();
        for (GradeEntry g: byPair.values()) if (g.getAssignmentId().equals(assignmentId)) out.add(g);
        return out;
    }
    @Override
    public synchronized  List<GradeEntry> findByStudentInCourse(String studentId, String courseId){
        List<GradeEntry> out = new ArrayList<>();
        for(GradeEntry g: byPair.values()) {
            String aId = g.getAssignmentId();
            String cId = assignmentToCourse.get(aId);
            if (cId != null && cId.equals(courseId) && g.getStudentId().equals(studentId)) out.add(g);
        }
        return out;
    }
    @Override
    public synchronized List<GradeEntry> findAll() {
        return new ArrayList<>(byPair.values());
    }
    public synchronized void setAssignmentCourse(String assignmentId, String courseId){
        assignmentToCourse.put(assignmentId, courseId);
    }
    private void load() {
        if(!file.exists()) return;
        try( BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))){
            String line;
            while ((line = br.readLine()) != null) {
                if(line.isBlank() || line.startsWith("#")) continue;
                String[] p = line.split(",", -1);
                if (p.length != 3) throw new IllegalStateException("Bad grade row: " + line);
                Integer score = p[2].isBlank() ? null : Integer.valueOf(p[2].trim());
                GradeEntry g = new GradeEntry(p[0], p[1], score);
                byPair.put(k(g.getAssignmentId(), g.getStudentId()), g);
            }
        } catch (IOException | NumberFormatException e){
            throw new IllegalStateException("Failed to load grades: " + file, e);
        }
    }
    private void flush(){
        try(PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(file, false), StandardCharsets.UTF_8))){
            pw.println("# assignmentId, studentId, score");
            for (GradeEntry g: byPair.values()){
                pw.printf("%s, %s, $s%n", esc(g.getAssignmentId()), esc(g.getStudentId()), g.getScore()==null ? "" : g.getScore().toString());
            }
        }catch (IOException e){
            throw new IllegalStateException("Failed to save grades: "+file, e);
        }
    }
    private static String esc(String s){ return s==null? "": s.replace(",", " ");
}
}

