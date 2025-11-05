package miniBlackboard.model;

import java.util.Objects;

public class Assignment {
    private final String id;
    private final String courseId;
    private String title;
    private String description;
    private int maxPoints;
    private String dueDate;

    public Assignment(String id, String courseId, String title, String description, int maxPoints, String dueDate){
        this.id = Objects.requireNonNull(id, "id");
        this.courseId = Objects.requireNonNull(courseId, "courseId");
        setTitle(title);
        setDescription(description);
        setMaxPoints(maxPoints);
        setDueDate(dueDate);
    }

    public String getId() {return id;};
    public String getCourseId() {return courseId;};
    public String getTitle(){return title;};
    public String getDescription() {return description;};
    public int getMaxPoints() {return maxPoints;};
    public String getDueDate(){return dueDate;}

    public void setTitle(String title){
        String t = requireNonBlank(title, "title");
        if(t.length()<2 || t.length()>80)
            throw new IllegalArgumentException("title length 2-80");
        this.title = t.trim();
    };
    public void setDescription(String description){
        this.description = (description == null) ? "" : description.trim();
    }
    public void setMaxPoints(int maxPoints){
        if(maxPoints<1) throw new IllegalArgumentException("maxPoints must be greater than 1");
        this.maxPoints = maxPoints;
    }
    public void setDueDate(String dueDate) {
        this.dueDate = (dueDate == null) ? "" : dueDate.trim();
    }
    private static String requireNonBlank(String s, String field) {
        if (s == null || s.isBlank()) throw new IllegalArgumentException(field + " required");
        return s;
    }
}

