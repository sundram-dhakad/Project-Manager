package com.devtrack.task.service.progress;

import com.devtrack.task.model.Task;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Primary
public class SimplePercentageStrategy implements SprintProgressStrategy {

    @Override
    public double calculateProgress(List<Task> tasks) {
        if (tasks == null || tasks.isEmpty()) {
            return 0.0;
        }
        long doneCount = tasks.stream()
                .filter(t -> "DONE".equalsIgnoreCase(t.getStatus()))
                .count();
        double percentage = ((double) doneCount / tasks.size()) * 100;
        return Math.round(percentage * 10.0) / 10.0;
    }

    @Override
    public String getStrategyName() {
        return "simple";
    }
}
