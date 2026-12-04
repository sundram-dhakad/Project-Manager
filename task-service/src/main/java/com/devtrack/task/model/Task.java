package com.devtrack.task.model;

import java.time.LocalDateTime;

public class Task {
    private Integer id;
    private Integer sprintId;
    private String title;
    private String description;
    private String status;
    private String priority;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;

    private Task() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getSprintId() {
        return sprintId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPriority() {
        return priority;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public static class Builder {
        private Integer sprintId;
        private String title;
        private String description;
        private String priority;

        public Builder sprintId(Integer sprintId) {
            this.sprintId = sprintId;
            return this;
        }

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder priority(String priority) {
            this.priority = priority;
            return this;
        }

        public Task build() {
            Task task = new Task();
            task.sprintId = this.sprintId;
            task.title = this.title;
            task.description = this.description;
            task.status = "TODO";
            task.priority = this.priority != null ? this.priority : "MEDIUM";
            return task;
        }
    }
}
