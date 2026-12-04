package com.devtrack.task.service.progress;

import com.devtrack.task.model.Task;
import java.util.List;

public interface SprintProgressStrategy {
    double calculateProgress(List<Task> tasks);
    String getStrategyName();
}
