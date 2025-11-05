package miniBlackboard.model;

import java.util.Objects;

public class Course {
    private final String id;
    private String code;
    private String title;
    private String description;
    private String teacherId;
    private int maxStudents;

    public Course(String id, String code, String title, String description, String teacherId, int maxStudents){
        this.id = Objects.requireNonNull(id, "Course id");
        setCode(code);
        setTitle(title);
        setDescription(description);
        setTeacherId(teacherId);
        setMaxStudents(maxStudents);
    }

    public Course(String id, String code, String title, String description, String teacherId, String maxStudentsStr){
        this(id, code, title, description, teacherId, Integer.parseInt(maxStudentsStr));
    }

    public String getId(){return id;}
    public String getCode(){return code;}
    public String getTitle(){return title;}
    public String getDescription(){return description;}
    public String getTeacherId(){return teacherId;}
    public int getMaxStudents(){return maxStudents;}

    public void setCode(String code){
        String c = requireNonBlank(code, "Course code");
        if (c.length()<2 || c.length() > 20) throw new IllegalArgumentException("Course code length 2-20");
        this.code = c.trim();
    }

    public void setTitle(String title){
        this.title = requireNonBlank(title, "Title").trim();
    }

    public void setDescription(String description){
        this.description = (description == null) ? "" : description.trim();
    }

    public void setTeacherId(String teacherId){
        this.teacherId = (teacherId == null || teacherId.isBlank()) ? null:teacherId.trim();
    }

    public void setMaxStudents(int maxStudents){
        if (maxStudents < 1) throw new IllegalArgumentException("MaxStudents must be more than 1");
        this.maxStudents = maxStudents;
    }

    private static String requireNonBlank(String s, String field){
        if (s==null || s.isBlank()) throw new IllegalArgumentException(field + " required");
        return s;
    }
}
