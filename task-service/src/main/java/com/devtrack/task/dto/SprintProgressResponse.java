package com.devtrack.task.dto;

public class SprintProgressResponse {
    private int totalTasks;
    private int completedTasks;
    private double percentage;
    private String strategyUsed;

    public SprintProgressResponse(int totalTasks, int completedTasks, double percentage, String strategyUsed) {
        this.totalTasks = totalTasks;
        this.completedTasks = completedTasks;
        this.percentage = percentage;
        this.strategyUsed = strategyUsed;
    }

    public int getTotalTasks() { return totalTasks; }
    public int getCompletedTasks() { return completedTasks; }
    public double getPercentage() { return percentage; }
    public String getStrategyUsed() { return strategyUsed; }
}
