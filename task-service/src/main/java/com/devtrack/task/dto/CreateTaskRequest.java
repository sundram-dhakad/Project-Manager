package com.devtrack.task.dto;

public class CreateTaskRequest {
    private Integer sprintId;
    private String title;
    private String description;
    private String priority;

    public Integer getSprintId() {
        return sprintId;
    }
    public void setSprintId(Integer sprintId) {
        this.sprintId = sprintId;
    }
    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public String getPriority() {
        return priority;
    }
    public void setPriority(String priority) {
        this.priority = priority;
    }
}
