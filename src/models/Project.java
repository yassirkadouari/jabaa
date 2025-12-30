package models;

public class Project {
    private int id;
    private String title;
    private String description;
    private int studentId;
    private int supervisorId;
    private String filePath;
    private String status;
    private int progress;
    private String grade;
    private int subjectId;

    public Project(int id, String title, String description, int studentId, int supervisorId, String filePath,
            int subjectId) {
        this(id, title, description, studentId, supervisorId, filePath, "In Progress", 0, null, subjectId);
    }

    public Project(int id, String title, String description, int studentId, int supervisorId, String filePath,
            String status, int progress, String grade, int subjectId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.studentId = studentId;
        this.supervisorId = supervisorId;
        this.filePath = filePath;
        this.status = status;
        this.progress = progress;
        this.grade = grade;
        this.subjectId = subjectId;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public int getStudentId() {
        return studentId;
    }

    public int getSupervisorId() {
        return supervisorId;
    }

    public String getFilePath() {
        return filePath;
    }

    public String getStatus() {
        return status;
    }

    public int getProgress() {
        return progress;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setSupervisorId(int supervisorId) {
        this.supervisorId = supervisorId;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }
}
