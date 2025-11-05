package miniBlackboard.model;

import java.util.Objects;

public class GradeEntry {
    private final String assignmentId;
    private final String studentId;
    private Integer score;

    public GradeEntry(String assignmentId, String studentId, Integer score) {
        this.assignmentId = assignmentId;
        this.studentId = studentId;
        setScore(score);
    }

    public String getAssignmentId() {
        return assignmentId;
    }

    public String getStudentId() {
        return studentId;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        if (score != null && score < 0)
            throw new IllegalArgumentException("Score must be greater than 0");
        this.score = score;
    }
}
