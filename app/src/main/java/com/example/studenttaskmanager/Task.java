package com.example.studenttaskmanager;

public class Task {
    public static final String STATUS_PENDING = "Pending";
    public static final String STATUS_COMPLETED = "Completed";
    public static final String PRIORITY_HIGH = "High";
    public static final String PRIORITY_MEDIUM = "Medium";
    public static final String PRIORITY_LOW = "Low";

    private int id;
    private String title;
    private String subject;
    private String description;
    private String dueDate;
    private String status;
    private String priority;
    private int userId;

    public Task() {
    }

    public Task(String title, String subject, String description, String dueDate, String status, int userId) {
        this(title, subject, description, dueDate, status, PRIORITY_MEDIUM, userId);
    }

    public Task(String title, String subject, String description, String dueDate, String status, String priority, int userId) {
        this.title = title;
        this.subject = subject;
        this.description = description;
        this.dueDate = dueDate;
        this.status = status;
        this.priority = priority;
        this.userId = userId;
    }

    public Task(int id, String title, String subject, String description, String dueDate, String status, int userId) {
        this(id, title, subject, description, dueDate, status, PRIORITY_MEDIUM, userId);
    }

    public Task(int id, String title, String subject, String description, String dueDate, String status, String priority, int userId) {
        this.id = id;
        this.title = title;
        this.subject = subject;
        this.description = description;
        this.dueDate = dueDate;
        this.status = status;
        this.priority = priority;
        this.userId = userId;
    }

    public boolean isCompleted() {
        return STATUS_COMPLETED.equalsIgnoreCase(status);
    }

    public boolean isHighPriority() {
        return PRIORITY_HIGH.equalsIgnoreCase(priority);
    }

    public boolean isMediumPriority() {
        return PRIORITY_MEDIUM.equalsIgnoreCase(priority);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPriority() {
        return priority == null ? PRIORITY_MEDIUM : priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }
}
