package miniBlackboard.repo;

import miniBlackboard.model.Assignment;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class FileAssignmentRepo implements AssignmentRepo{
    private final File file;
    private final Map<String, Assignment> byId = new HashMap<>();
    public FileAssignmentRepo(File file){
        this.file = file;
        if(file.getParentFile() !=null) file.getParentFile().mkdirs();
        load();
    }
    @Override
    public synchronized Assignment findById(String id) {
        return byId.get(id);
    }

    @Override
    public List<Assignment> findByCourse(String courseId) {
        List<Assignment> out = new ArrayList<>();
        for(Assignment a : byId.values()) if (a.getCourseId().equals(courseId)) out.add(a);
        return out;
    }

    @Override
    public synchronized List<Assignment> findAll() {
        return new ArrayList<>(byId.values());
    }

    @Override
    public synchronized void save(Assignment a) {
        byId.put(a.getId(), a);
        flush();
    }

    @Override
    public synchronized boolean deleteById(String id) {
        boolean ok = byId.remove(id) != null;
        if (ok) flush();
        return ok;
    }
    private void load() {
        if (!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#")) continue;
                String[] p = line.split(",", -1);
                if (p.length != 6) throw new IllegalStateException("Bad assignment row: " + line);
                int maxPoints = Integer.parseInt(p[4].trim());
                Assignment a = new Assignment(p[0], p[1], p[2], p[3], maxPoints, p[5]);
                byId.put(a.getId(), a);
            }
        }catch (IOException | NumberFormatException e){
            throw new IllegalStateException("Failed to load assignments: "+ file, e);
        }
    }
    private void flush(){
        try(PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(file,false), StandardCharsets.UTF_8))){
            pw.println("# id, courseId, title, description, maxPoints, dueDate");
            for(Assignment a : byId.values()){
                pw.printf("%s, %s, %s, %s, %d, %s%n", esc(a.getId()), esc(a.getCourseId()), esc(a.getTitle()), esc(a.getDescription()), a.getMaxPoints(), esc(a.getDueDate()));
            }
        }catch (IOException e) {
            throw new IllegalStateException("Failed to save assignments: " + file, e);
        }
    }
    private static String esc(String s){return s==null?"":s.replace(",", "");}
}

