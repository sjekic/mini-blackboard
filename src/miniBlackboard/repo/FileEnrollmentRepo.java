package miniBlackboard.repo;

import miniBlackboard.model.Enrollment;
import java.io.*;
import java.nio.Buffer;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class FileEnrollmentRepo implements EnrollmentRepo{
    private final File file;
    private final Map<String, Enrollment> byPair = new HashMap<>();
    public FileEnrollmentRepo(File file){
        this.file = file;
        if(file.getParentFile()!=null) file.getParentFile().mkdirs();
        load();
    }
    @Override
    public synchronized void save(Enrollment e){
        byPair.put(key(e.getCourseId(), e.getStudentId()), e);
        flush();
    }
    @Override
    public synchronized boolean delete(String courseId, String studentId){
        Enrollment removed = byPair.remove(key(courseId, studentId));
        if(removed != null){flush(); return true;}
        return false;
    }
    @Override
    public synchronized Enrollment find(String courseId, String studentId){
        return byPair.get(key(courseId, studentId));
    }
    @Override
    public synchronized List<Enrollment> findByStudent(String studentId){
        List<Enrollment> out = new ArrayList<>();
        for (Enrollment e : byPair.values()) if (e.getStudentId().equals(studentId)) out.add(e);
        return out;
    }
    @Override
    public synchronized List<Enrollment> findByCourse(String courseID){
        List<Enrollment> out = new ArrayList();
        for (Enrollment e: byPair.values()) if(e.getCourseId().equals(courseID)) out.add(e);
        return out;
    }
    @Override
    public synchronized List<Enrollment> findAll(){
        return new ArrayList<>(byPair.values());
    }
    private void load(){
        if(!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))){
            String line;
            while((line = br.readLine()) != null){
                if((line.isBlank() || line.startsWith("#"))) continue;
                String[] p = line.split(",", -1);
                if(p.length!=3) throw new IllegalStateException("Bad enrollment row: "+line);
                Enrollment e = new Enrollment(p[0], p[1], emptyToNull(p[2]));
                byPair.put(key(e.getCourseId(), e.getStudentId()), e);
            }
        }
        catch (IOException e) {
            throw new IllegalStateException("Failed to load enrollments: " + file, e);
        }
    }
    private void flush(){
        try(PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(file, false), StandardCharsets.UTF_8))){
            pw.println("# courseId, studentId, grade");
            for(Enrollment e : byPair.values()) {
                pw.printf("%s, %s, %s\n", esc(e.getCourseId()), esc(e.getStudentId()), esc(nullToEmpty(e.getGrade())));
            }
        }
        catch (IOException e) {
            throw new IllegalStateException("Failed to save enrollments: " + file, e);
        }
    }
    private static String key(String c, String s){return c+'|'+s;}
    private static String esc(String s) {return s==null ? "" : s.replace(",", " ");}
    private static String nullToEmpty(String s) {return s == null ? "" : s;}
    private static String emptyToNull(String s) {return(s == null || s.isBlank()) ? null : s;}
}
