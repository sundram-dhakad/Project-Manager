package com.devtrack.task.service.progress;

import com.devtrack.task.model.Task;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PriorityWeightedStrategy implements SprintProgressStrategy {

    @Override
    public double calculateProgress(List<Task> tasks) {
        if (tasks == null || tasks.isEmpty()) {
            return 0.0;
        }

        double totalWeight = 0;
        double completedWeight = 0;

        for (Task task : tasks) {
            double weight = getWeight(task.getPriority());
            totalWeight += weight;
            if ("DONE".equalsIgnoreCase(task.getStatus())) {
                completedWeight += weight;
            }
        }

        if (totalWeight == 0) return 0.0;

        double percentage = (completedWeight / totalWeight) * 100;
        return Math.round(percentage * 10.0) / 10.0;
    }

    private double getWeight(String priority) {
        if (priority == null) return 1.0;
        return switch (priority.toUpperCase()) {
            case "HIGH" -> 3.0;
            case "MEDIUM" -> 2.0;
            case "LOW" -> 1.0;
            default -> 1.0;
        };
    }

    @Override
    public String getStrategyName() {
        return "weighted";
    }
}
