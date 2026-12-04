package com.devtrack.task.service;

import com.devtrack.task.dto.CreateSprintRequest;
import com.devtrack.task.dto.SprintProgressResponse;
import com.devtrack.task.model.Sprint;
import com.devtrack.task.model.Task;
import com.devtrack.task.repository.SprintRepository;
import com.devtrack.task.repository.TaskRepository;
import com.devtrack.task.service.progress.SprintProgressStrategy;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SprintService {

    private final SprintRepository sprintRepository;
    private final TaskRepository taskRepository;
    private final Map<String, SprintProgressStrategy> strategies;

    public SprintService(SprintRepository sprintRepository, TaskRepository taskRepository, List<SprintProgressStrategy> strategyList) {
        this.sprintRepository = sprintRepository;
        this.taskRepository = taskRepository;
        this.strategies = strategyList.stream()
                .collect(Collectors.toMap(SprintProgressStrategy::getStrategyName, Function.identity()));
    }

    public List<Sprint> findAll() {
        return sprintRepository.findAll();
    }

    public Sprint findById(Integer id) {
        return sprintRepository.findById(id);
    }

    public Sprint create(CreateSprintRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }
        String name = request.getName() == null ? "" : request.getName().trim();
        if (name.isEmpty() || name.length() > 255) {
            throw new IllegalArgumentException("Sprint name must contain 1 to 255 characters");
        }
        if (request.getStartDate() != null && request.getEndDate() != null
                && request.getEndDate().isBefore(request.getStartDate())) {
            throw new IllegalArgumentException("Sprint end date cannot be before its start date");
        }

        Sprint sprint = new Sprint();
        sprint.setName(name);
        sprint.setStartDate(request.getStartDate());
        sprint.setEndDate(request.getEndDate());
        return sprintRepository.save(sprint);
    }

    public SprintProgressResponse getProgress(Integer sprintId, String strategyName) {
        if (sprintRepository.findById(sprintId) == null) {
            throw new NoSuchElementException("Sprint not found");
        }
        List<Task> tasks = taskRepository.findBySprintId(sprintId);
        String normalizedStrategy = strategyName == null ? "simple" : strategyName.trim().toLowerCase(Locale.ROOT);
        SprintProgressStrategy strategy = strategies.get(normalizedStrategy);
        if (strategy == null) {
            throw new IllegalArgumentException("Strategy must be simple or weighted");
        }
        
        double progress = strategy.calculateProgress(tasks);
        int totalTasks = tasks.size();
        int completedTasks = (int) tasks.stream().filter(t -> "DONE".equalsIgnoreCase(t.getStatus())).count();
        return new SprintProgressResponse(totalTasks, completedTasks, progress, strategy.getStrategyName());
    }
}
